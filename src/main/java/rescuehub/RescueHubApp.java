package rescuehub;

import rescuehub.controller.MatchController;
import rescuehub.controller.ReportController;
import rescuehub.repository.MatchRepository;
import rescuehub.repository.ReportRepository;
import rescuehub.repository.SQLiteConnection;
import rescuehub.service.DatabaseService;
import rescuehub.service.MatchScorer;
import rescuehub.service.MatchService;
import rescuehub.service.ReportService;
import rescuehub.service.TransactionManager;
import rescuehub.view.Dialogs;
import rescuehub.view.MainFrame;
import rescuehub.view.Theme;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.concurrent.ExecutionException;

/**
 * Точка входа: собирает слои MVC и запускает окно через SwingUtilities.invokeLater.
 * <p>
 * Путь к базе: системное свойство {@code -Drescuehub.db=путь} (по умолчанию {@code rescue-hub.db}
 * в текущем каталоге). При первом запуске с новым файлом загружаются учебные данные seed.sql;
 * отключить: {@code -Drescuehub.seed=false}.
 */
public final class RescueHubApp {

    private RescueHubApp() {
    }

    public static void main(String[] args) {
        Path dbFile = Path.of(System.getProperty("rescuehub.db", "rescue-hub.db"));
        boolean seedOnFirstRun = Boolean.parseBoolean(System.getProperty("rescuehub.seed", "true"));
        SwingUtilities.invokeLater(() -> start(dbFile, seedOnFirstRun));
    }

    private static void start(Path dbFile, boolean seedOnFirstRun) {
        Theme.install();
        boolean firstRun = !Files.exists(dbFile);

        SQLiteConnection database = new SQLiteConnection(dbFile);
        TransactionManager tx = new TransactionManager(database);
        ReportRepository reportRepository = new ReportRepository();
        MatchRepository matchRepository = new MatchRepository();
        Clock clock = Clock.systemDefaultZone();
        MatchService matchService = new MatchService(tx, reportRepository, matchRepository, new MatchScorer(), clock);
        ReportService reportService = new ReportService(tx, reportRepository, matchRepository, matchService, clock);
        DatabaseService databaseService = new DatabaseService(database);

        MainFrame frame = new MainFrame();
        ReportController reportController = new ReportController(reportService, databaseService, frame);
        MatchController matchController = new MatchController(matchService, frame);
        reportController.setMatchController(matchController);
        Runnable refreshAll = () -> {
            reportController.refresh();
            matchController.refresh();
        };
        reportController.setDataChangedHandler(refreshAll);
        matchController.setDataChangedHandler(refreshAll);

        frame.setStatus("База данных: " + databaseService.location() + "  ·  подготовка…");
        frame.setVisible(true);

        // Схема (и при первом запуске — учебные данные) готовятся в фоне, окно уже показывает «Загрузка…».
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                databaseService.initSchema();
                if (firstRun && seedOnFirstRun && !databaseService.hasReports()) {
                    databaseService.loadDemoData();
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    frame.setStatus("База данных: " + databaseService.location()
                            + (firstRun && seedOnFirstRun ? "  ·  загружены учебные данные seed.sql" : ""));
                } catch (InterruptedException | ExecutionException e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    Dialogs.error(frame, "Не удалось подготовить базу данных:\n" + cause.getMessage());
                }
                refreshAll.run();
            }
        }.execute();
    }
}
