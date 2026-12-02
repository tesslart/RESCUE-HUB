package rescuehub.service;

import rescuehub.repository.MatchRepository;
import rescuehub.repository.ReportRepository;
import rescuehub.repository.SQLiteConnection;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/** Сборка сервисов на отдельной временной БД с фиксированными «сегодня» = 2025-12-01. */
final class TestApp {

    static final Clock CLOCK = Clock.fixed(Instant.parse("2025-12-01T10:00:00Z"), ZoneId.of("UTC"));

    final SQLiteConnection database;
    final TransactionManager tx;
    final MatchService matches;
    final ReportService reports;

    TestApp(Path dbFile) {
        this(dbFile, null);
    }

    /** @param failAtStep шаг транзакции подтверждения, на котором имитируется сбой (null — без сбоя) */
    TestApp(Path dbFile, String failAtStep) {
        database = new SQLiteConnection(dbFile);
        database.initSchema();
        tx = new TransactionManager(database);
        ReportRepository reportRepository = new ReportRepository();
        MatchRepository matchRepository = new MatchRepository();
        matches = new MatchService(tx, reportRepository, matchRepository, new MatchScorer(), CLOCK) {
            @Override
            protected void checkpoint(String step) {
                if (step.equals(failAtStep)) {
                    throw new IllegalStateException("Искусственная ошибка на шаге " + step);
                }
            }
        };
        reports = new ReportService(tx, reportRepository, matchRepository, matches, CLOCK);
    }
}
