package rescuehub.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rescuehub.model.DashboardStats;
import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.repository.DataAccessException;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static rescuehub.model.AnimalColor.BLACK;
import static rescuehub.model.AnimalColor.GRAY;
import static rescuehub.model.AnimalSize.MEDIUM;
import static rescuehub.model.AnimalSize.SMALL;
import static rescuehub.model.District.CENTRAL;
import static rescuehub.model.District.NORTH;
import static rescuehub.model.Species.CAT;
import static rescuehub.model.Species.DOG;
import static rescuehub.service.TestReports.input;

/** Интеграционные тесты сервисов на отдельной временной БД SQLite. */
class MatchServiceIntegrationTest {

    @TempDir
    Path tempDir;

    private TestApp newApp() {
        return new TestApp(tempDir.resolve("test.db"));
    }

    private static Report lostCat(TestApp app) {
        return app.reports.create(input(ReportKind.LOST, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-10"));
    }

    private static int count(TestApp app, String sql) throws SQLException {
        try (Connection c = app.database.open(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    @DisplayName("Контрольный пример: кандидат 85 с расшифровкой, собака исключена, 20 баллов не показаны")
    void controlExampleThroughService() {
        TestApp app = newApp();
        Report lost = lostCat(app);
        Report best = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, SMALL, "2025-11-13"));
        Report otherDistrict = app.reports.create(input(ReportKind.FOUND, CAT, NORTH, GRAY, SMALL, "2025-11-13"));
        app.reports.create(input(ReportKind.FOUND, CAT, NORTH, BLACK, SMALL, "2025-11-13"));   // 20
        app.reports.create(input(ReportKind.FOUND, DOG, CENTRAL, GRAY, SMALL, "2025-11-13"));  // другой вид

        List<MatchDetails> candidates = app.matches.findMatches(lost.id());

        assertEquals(2, candidates.size());
        assertEquals(best.id(), candidates.get(0).found().id());
        assertEquals(85, candidates.get(0).score());
        assertEquals(35, candidates.get(0).breakdown().districtPoints());
        assertEquals(otherDistrict.id(), candidates.get(1).found().id());
        assertEquals(50, candidates.get(1).score());
    }

    @Test
    @DisplayName("Повторный поиск не создаёт дубликатов, REJECTED не возвращается в PENDING")
    void repeatedSearchDoesNotDuplicateAndRejectedStaysRejected() throws SQLException {
        TestApp app = newApp();
        Report lost = lostCat(app);
        app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, SMALL, "2025-11-12"));

        List<MatchDetails> first = app.matches.findMatches(lost.id());
        List<MatchDetails> second = app.matches.findMatches(lost.id());
        assertEquals(2, first.size());
        assertEquals(first.get(0).match().id(), second.get(0).match().id());
        assertEquals(2, count(app, "SELECT COUNT(*) FROM matches"));

        long rejectedId = first.get(0).match().id();
        app.matches.reject(rejectedId);
        List<MatchDetails> third = app.matches.findMatches(lost.id());

        assertEquals(1, third.size());
        assertEquals(2, count(app, "SELECT COUNT(*) FROM matches"));
        assertEquals(MatchStatus.REJECTED, app.matches.getDetails(rejectedId).match().status());
        assertEquals(ReportStatus.OPEN, app.reports.get(lost.id()).status(), "отклонение не закрывает объявления");
        assertThrows(ServiceException.class, () -> app.matches.reject(rejectedId), "повторное решение");
    }

    @Test
    @DisplayName("UNIQUE(lost_id, found_id) не даёт вставить пару дважды")
    void uniqueConstraintRejectsDuplicatePair() {
        TestApp app = newApp();
        Report lost = lostCat(app);
        Report found = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        app.matches.findMatches(lost.id());
        assertThrows(DataAccessException.class, () -> app.tx.inTransaction(c ->
                new rescuehub.repository.MatchRepository().insertPending(c, lost.id(), found.id(), 100, "x")));
    }

    @Test
    @DisplayName("Подтверждение закрывает обе записи и отклоняет конкурентов; повтор запрещён")
    void confirmClosesBothAndRejectsCompetitors() {
        TestApp app = newApp();
        Report lost = lostCat(app);
        Report found100 = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        Report found85 = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, SMALL, "2025-11-12"));
        Report otherLost = app.reports.create(input(ReportKind.LOST, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-09"));
        app.matches.findMatchesForAllOpen();
        assertEquals(4, app.matches.listPending().size());

        MatchDetails top = app.matches.findMatches(lost.id()).get(0);
        assertEquals(found100.id(), top.found().id());
        MatchDetails confirmed = app.matches.confirm(top.match().id());

        assertEquals(MatchStatus.CONFIRMED, confirmed.match().status());
        assertTrue(confirmed.match().decidedAt() != null);
        assertEquals(ReportStatus.RESOLVED, app.reports.get(lost.id()).status());
        assertEquals(ReportStatus.RESOLVED, app.reports.get(found100.id()).status());
        // Конкуренты: (lost, found85) и (otherLost, found100) отклонены; (otherLost, found85) не затронута.
        assertEquals(2, app.matches.listByStatus(MatchStatus.REJECTED).size());
        List<MatchDetails> pending = app.matches.listPending();
        assertEquals(1, pending.size());
        assertEquals(otherLost.id(), pending.get(0).lost().id());
        assertEquals(found85.id(), pending.get(0).found().id());
        assertEquals(new DashboardStats(1, 1, 1, 1), app.reports.stats());

        assertThrows(ServiceException.class, () -> app.matches.confirm(top.match().id()));
        assertThrows(ServiceException.class, () -> app.matches.findMatches(lost.id()));
        assertEquals(1, app.matches.listHistory().size());
    }

    @Test
    @DisplayName("Искусственная ошибка в середине транзакции подтверждения — ни одно изменение не сохраняется")
    void failureInTheMiddleRollsBackEverything() {
        Path db = tempDir.resolve("tx.db");
        TestApp setup = new TestApp(db);
        Report lost = lostCat(setup);
        Report found = setup.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        setup.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, SMALL, "2025-11-12"));
        long matchId = setup.matches.findMatches(lost.id()).get(0).match().id();

        TestApp failing = new TestApp(db, "lost-resolved");   // сбой после закрытия первого объявления
        assertThrows(IllegalStateException.class, () -> failing.matches.confirm(matchId));

        assertEquals(MatchStatus.PENDING, setup.matches.getDetails(matchId).match().status());
        assertEquals(null, setup.matches.getDetails(matchId).match().decidedAt());
        assertEquals(ReportStatus.OPEN, setup.reports.get(lost.id()).status());
        assertEquals(ReportStatus.OPEN, setup.reports.get(found.id()).status());
        assertEquals(2, setup.matches.listPending().size());

        // После сбоя операцию можно повторить — она проходит полностью.
        setup.matches.confirm(matchId);
        assertEquals(ReportStatus.RESOLVED, setup.reports.get(found.id()).status());
    }

    @Test
    @DisplayName("Подтверждение перечитывает объявления: архивированное нельзя подтвердить")
    void confirmRechecksReports() {
        TestApp app = newApp();
        Report lost = lostCat(app);
        Report found = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        long matchId = app.matches.findMatches(lost.id()).get(0).match().id();
        // Архивирование отклоняет ожидающую пару, поэтому подтвердить её уже нельзя.
        app.reports.archive(found.id());
        assertThrows(ServiceException.class, () -> app.matches.confirm(matchId));
        assertEquals(ReportStatus.OPEN, app.reports.get(lost.id()).status());
    }

    @Test
    @DisplayName("Редактирование пересчитывает PENDING: ниже порога — запись удаляется, иначе баллы обновляются")
    void editRecalculatesPending() throws SQLException {
        TestApp app = newApp();
        Report lost = lostCat(app);
        Report found = app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        long matchId = app.matches.findMatches(lost.id()).get(0).match().id();
        assertEquals(100, app.matches.getDetails(matchId).score());

        app.reports.update(found.id(), input(ReportKind.FOUND, CAT, CENTRAL, GRAY, SMALL, "2025-11-11"));
        assertEquals(85, app.matches.getDetails(matchId).score());

        app.reports.update(found.id(), input(ReportKind.FOUND, CAT, NORTH, BLACK, SMALL, "2025-11-11"));
        assertEquals(0, count(app, "SELECT COUNT(*) FROM matches"));
    }

    @Test
    @DisplayName("Ограничения БД: RESOLVED нельзя вернуть в OPEN, решённую пару нельзя изменить или удалить")
    void databaseTriggersProtectFinalStates() {
        TestApp app = newApp();
        Report lost = lostCat(app);
        app.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        long matchId = app.matches.findMatches(lost.id()).get(0).match().id();
        app.matches.confirm(matchId);

        assertThrows(DataAccessException.class, () -> app.tx.inTransaction(c -> {
            try (Statement st = c.createStatement()) {
                return st.executeUpdate("UPDATE reports SET status = 'OPEN' WHERE id = " + lost.id());
            }
        }));
        assertThrows(DataAccessException.class, () -> app.tx.inTransaction(c -> {
            try (Statement st = c.createStatement()) {
                return st.executeUpdate("UPDATE matches SET status = 'PENDING', decided_at = NULL WHERE id = " + matchId);
            }
        }));
        assertThrows(DataAccessException.class, () -> app.tx.inTransaction(c -> {
            try (Statement st = c.createStatement()) {
                return st.executeUpdate("DELETE FROM reports WHERE id = " + lost.id());
            }
        }));
    }

    @Test
    @DisplayName("Данные и история сохраняются после «перезапуска» (новое подключение к тому же файлу)")
    void dataSurvivesRestart() {
        Path db = tempDir.resolve("restart.db");
        TestApp first = new TestApp(db);
        Report lost = lostCat(first);
        first.reports.create(input(ReportKind.FOUND, CAT, CENTRAL, GRAY, MEDIUM, "2025-11-11"));
        first.matches.confirm(first.matches.findMatches(lost.id()).get(0).match().id());

        TestApp second = new TestApp(db);
        assertEquals(1, second.matches.listHistory().size());
        assertEquals(new DashboardStats(0, 0, 0, 1), second.reports.stats());
    }

    @Test
    @DisplayName("Учебные данные seed.sql: 30 объявлений, ожидаемые пары и конкуренты для №8")
    void seedDataProducesExpectedCandidates() {
        TestApp app = newApp();
        app.database.loadSeed();
        assertEquals(new DashboardStats(14, 14, 0, 1), app.reports.stats());

        app.matches.findMatchesForAllOpen();
        List<MatchDetails> pending = app.matches.listPending();
        assertTrue(pending.size() >= 5, "не менее 5 допустимых пар");
        assertTrue(pending.stream().allMatch(d -> d.score() >= MatchScorer.THRESHOLD));

        List<MatchDetails> forDog8 = app.matches.findMatches(8);
        assertEquals(List.of(20L, 21L, 22L), forDog8.stream().map(d -> d.found().id()).toList());
        assertEquals(List.of(100, 85, 65), forDog8.stream().map(MatchDetails::score).toList());
        assertEquals(85, app.matches.findMatches(1).get(0).score());
    }
}
