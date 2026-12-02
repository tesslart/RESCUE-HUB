package rescuehub.service;

import rescuehub.model.Match;
import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.model.ScoreBreakdown;
import rescuehub.repository.MatchRepository;
import rescuehub.repository.ReportRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Поиск совпадений, их подтверждение и отклонение. Все изменения — в транзакциях. */
public class MatchService {

    static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Порядок кандидатов: по убыванию баллов, при равенстве — по id найденного объявления. */
    public static final Comparator<MatchDetails> CANDIDATE_ORDER =
            Comparator.comparingInt(MatchDetails::score).reversed()
                    .thenComparingLong(d -> d.found().id())
                    .thenComparingLong(d -> d.lost().id());

    private final TransactionManager tx;
    private final ReportRepository reports;
    private final MatchRepository matches;
    private final MatchScorer scorer;
    private final Clock clock;

    public MatchService(TransactionManager tx, ReportRepository reports, MatchRepository matches,
                        MatchScorer scorer, Clock clock) {
        this.tx = tx;
        this.reports = reports;
        this.matches = matches;
        this.scorer = scorer;
        this.clock = clock;
    }

    /**
     * «Найти совпадения» для объявления: создаёт новые PENDING, обновляет баллы существующих PENDING,
     * убирает PENDING ниже порога. REJECTED и CONFIRMED не открываются повторно и в список не попадают.
     */
    public List<MatchDetails> findMatches(long reportId) {
        return tx.inTransaction(c -> {
            Report report = requireReport(c, reportId);
            if (!report.isOpen()) {
                throw new ServiceException("Поиск совпадений доступен только для активных объявлений.");
            }
            return findMatchesFor(c, report);
        });
    }

    /** Поиск совпадений для всех активных потерянных объявлений. Возвращает число ожидающих пар. */
    public int findMatchesForAllOpen() {
        return tx.inTransaction(c -> {
            for (long lostId : reports.findOpenIds(c, ReportKind.LOST)) {
                Optional<Report> lost = reports.findById(c, lostId);
                if (lost.isPresent()) {
                    findMatchesFor(c, lost.get());
                }
            }
            return matches.count(c, MatchStatus.PENDING);
        });
    }

    private List<MatchDetails> findMatchesFor(Connection c, Report report) throws SQLException {
        // Сначала приводим в порядок уже существующие PENDING-пары (например, после правки признаков).
        recalculatePending(c, report.id());

        String now = now();
        List<MatchDetails> result = new ArrayList<>();
        for (Report other : reports.findOpen(c, report.kind().opposite(), report.species())) {
            Report lost = report.kind() == ReportKind.LOST ? report : other;
            Report found = report.kind() == ReportKind.LOST ? other : report;
            if (!scorer.isEligible(lost, found)) {
                continue;                                   // пара исключается до подсчёта
            }
            ScoreBreakdown breakdown = scorer.score(lost, found);
            int score = breakdown.total();
            Optional<Match> existing = matches.findByPair(c, lost.id(), found.id());
            if (!scorer.meetsThreshold(score)) {
                if (existing.isPresent() && existing.get().isPending()) {
                    matches.deletePending(c, existing.get().id());
                }
                continue;                                   // ниже порога — не показываем
            }
            Match match;
            if (existing.isEmpty()) {
                long id = matches.insertPending(c, lost.id(), found.id(), score, now);
                match = new Match(id, lost.id(), found.id(), score, MatchStatus.PENDING, now, null);
            } else if (existing.get().isPending()) {
                matches.updatePendingScore(c, existing.get().id(), score);
                Match old = existing.get();
                match = new Match(old.id(), old.lostId(), old.foundId(), score, old.status(), old.createdAt(), null);
            } else {
                continue;                                   // REJECTED / CONFIRMED повторно не открываются
            }
            result.add(new MatchDetails(match, lost, found, breakdown));
        }
        result.sort(CANDIDATE_ORDER);
        return result;
    }

    /**
     * Пересчёт PENDING-пар объявления (вызывается в транзакции редактирования).
     * Если пара больше не допустима или ниже порога — удаляется только эта не рассмотренная запись.
     */
    void recalculatePending(Connection c, long reportId) throws SQLException {
        for (Match m : matches.findPendingFor(c, reportId)) {
            Report lost = requireReport(c, m.lostId());
            Report found = requireReport(c, m.foundId());
            if (scorer.isCandidate(lost, found)) {
                matches.updatePendingScore(c, m.id(), scorer.score(lost, found).total());
            } else {
                matches.deletePending(c, m.id());
            }
        }
    }

    /**
     * Подтверждение пары одной транзакцией: совпадение → CONFIRMED, оба объявления → RESOLVED,
     * остальные PENDING-пары обоих объявлений → REJECTED. При ошибке на любом шаге — rollback.
     */
    public MatchDetails confirm(long matchId) {
        return tx.inTransaction(c -> {
            Match match = requirePending(c, matchId);
            // Повторно читаем оба объявления: их могли изменить или закрыть после показа экрана.
            Report lost = requireReport(c, match.lostId());
            Report found = requireReport(c, match.foundId());
            if (!lost.isOpen() || !found.isOpen()) {
                throw new ServiceException("Одно из объявлений уже не активно — подтверждение невозможно.");
            }
            if (!scorer.isEligible(lost, found)) {
                throw new ServiceException("Пара больше не удовлетворяет условиям допуска.");
            }
            ScoreBreakdown breakdown = scorer.score(lost, found);
            if (!scorer.meetsThreshold(breakdown.total())) {
                throw new ServiceException("Текущая оценка пары (" + breakdown.total()
                        + ") ниже порога " + MatchScorer.THRESHOLD + ".");
            }
            String now = now();
            matches.updatePendingScore(c, matchId, breakdown.total());
            if (matches.decide(c, matchId, MatchStatus.CONFIRMED, now) != 1) {
                throw new ServiceException("Решение по этой паре уже принято.");
            }
            checkpoint("match-confirmed");
            changeStatus(c, lost.id(), ReportStatus.RESOLVED);
            checkpoint("lost-resolved");
            changeStatus(c, found.id(), ReportStatus.RESOLVED);
            checkpoint("found-resolved");
            matches.rejectPendingFor(c, lost.id(), matchId, now);
            matches.rejectPendingFor(c, found.id(), matchId, now);
            checkpoint("competitors-rejected");

            Match confirmed = matches.findById(c, matchId).orElseThrow();
            return new MatchDetails(confirmed,
                    requireReport(c, lost.id()), requireReport(c, found.id()), breakdown);
        });
    }

    /** Отклонение конкретной пары. Сами объявления остаются активными. */
    public void reject(long matchId) {
        tx.inTransaction(c -> {
            requirePending(c, matchId);
            if (matches.decide(c, matchId, MatchStatus.REJECTED, now()) != 1) {
                throw new ServiceException("Решение по этой паре уже принято.");
            }
            return null;
        });
    }

    /** Отклоняет все ожидающие пары объявления (используется при архивировании в той же транзакции). */
    void rejectAllPendingFor(Connection c, long reportId) throws SQLException {
        matches.rejectPendingFor(c, reportId, -1, now());
    }

    public List<MatchDetails> listByStatus(MatchStatus status) {
        return tx.read(c -> {
            List<MatchDetails> result = new ArrayList<>();
            for (Match m : matches.findByStatus(c, status)) {
                result.add(details(c, m));
            }
            return result;
        });
    }

    public List<MatchDetails> listPending() {
        return listByStatus(MatchStatus.PENDING);
    }

    /** История — подтверждённые пары с датой подтверждения. */
    public List<MatchDetails> listHistory() {
        return listByStatus(MatchStatus.CONFIRMED);
    }

    /** Подробности одного совпадения с актуальной расшифровкой баллов. */
    public MatchDetails getDetails(long matchId) {
        return tx.read(c -> details(c, matches.findById(c, matchId)
                .orElseThrow(() -> new ServiceException("Совпадение №" + matchId + " не найдено."))));
    }

    /**
     * Точка контроля внутри транзакции подтверждения. В приложении ничего не делает;
     * в интеграционном тесте переопределяется, чтобы сымитировать сбой посередине транзакции.
     */
    protected void checkpoint(String step) {
    }

    private MatchDetails details(Connection c, Match m) throws SQLException {
        Report lost = requireReport(c, m.lostId());
        Report found = requireReport(c, m.foundId());
        return new MatchDetails(m, lost, found, scorer.score(lost, found));
    }

    private Match requirePending(Connection c, long matchId) throws SQLException {
        Match match = matches.findById(c, matchId)
                .orElseThrow(() -> new ServiceException("Совпадение №" + matchId + " не найдено."));
        if (!match.isPending()) {
            throw new ServiceException("Решение по этой паре уже принято: "
                    + match.status().label().toLowerCase() + " " + match.decidedAt() + ".");
        }
        return match;
    }

    private void changeStatus(Connection c, long reportId, ReportStatus target) throws SQLException {
        if (reports.updateStatus(c, reportId, ReportStatus.OPEN, target) != 1) {
            throw new ServiceException("Объявление №" + reportId + " уже не активно.");
        }
    }

    private Report requireReport(Connection c, long id) throws SQLException {
        return reports.findById(c, id)
                .orElseThrow(() -> new ServiceException("Объявление №" + id + " не найдено."));
    }

    private String now() {
        return LocalDateTime.now(clock).format(TIMESTAMP);
    }
}
