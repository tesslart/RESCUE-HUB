package rescuehub.controller;

import rescuehub.model.DashboardStats;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.model.ReportFilter;
import rescuehub.model.ReportInput;
import rescuehub.model.ReportKind;
import rescuehub.service.DatabaseService;
import rescuehub.service.ReportService;
import rescuehub.service.ValidationException;
import rescuehub.view.DashboardPanel;
import rescuehub.view.Dialogs;
import rescuehub.view.MainFrame;
import rescuehub.view.ReportDetailsDialog;
import rescuehub.view.ReportForm;
import rescuehub.view.ReportsPanel;

import java.util.EnumMap;
import java.util.Map;

/** Сводка, каталог, форма и подробности объявления. View не меняет статусы сам — только через этот контроллер и сервис. */
public class ReportController implements DashboardPanel.Listener, ReportsPanel.Listener, ReportDetailsDialog.Listener {

    private record DashboardData(DashboardStats stats, boolean empty) {
    }

    private final ReportService reportService;
    private final DatabaseService databaseService;
    private final MainFrame frame;
    private final Map<ReportKind, Integer> requestNumbers = new EnumMap<>(ReportKind.class);
    private MatchController matchController;
    private Runnable dataChanged = () -> { };

    public ReportController(ReportService reportService, DatabaseService databaseService, MainFrame frame) {
        this.reportService = reportService;
        this.databaseService = databaseService;
        this.frame = frame;
        frame.dashboardPanel().setListener(this);
        frame.reportsPanel().setListener(this);
        frame.onNewReport(this::newReport);
    }

    public void setMatchController(MatchController matchController) {
        this.matchController = matchController;
    }

    public void setDataChangedHandler(Runnable dataChanged) {
        this.dataChanged = dataChanged;
    }

    public void refresh() {
        loadDashboard();
        for (ReportKind kind : ReportKind.values()) {
            loadReports(frame.reportsPanel().currentFilter(kind));
        }
    }

    // ---------- Сводка ----------

    private void loadDashboard() {
        DashboardPanel view = frame.dashboardPanel();
        view.showLoading();
        Async.run(() -> new DashboardData(reportService.stats(), !databaseService.hasReports()),
                data -> view.showStats(data.stats(), data.empty()),
                error -> view.showError(ErrorMessages.describe(error)));
    }

    @Override
    public void onRefreshDashboard() {
        loadDashboard();
    }

    @Override
    public void onLoadDemoData() {
        frame.dashboardPanel().setDemoLoading(true);
        Async.run(() -> {
                    databaseService.loadDemoData();
                    return null;
                },
                ok -> {
                    frame.dashboardPanel().setDemoLoading(false);
                    frame.setStatus("Учебные данные загружены из seed.sql.");
                    dataChanged.run();
                },
                error -> {
                    frame.dashboardPanel().setDemoLoading(false);
                    Dialogs.error(frame, ErrorMessages.describe(error));
                });
    }

    @Override
    public void onCardSelected(DashboardPanel.Card card) {
        switch (card) {
            case ACTIVE_LOST -> {
                frame.reportsPanel().showOnlyActive(ReportKind.LOST);
                frame.showSection(MainFrame.REPORTS);
            }
            case ACTIVE_FOUND -> {
                frame.reportsPanel().showOnlyActive(ReportKind.FOUND);
                frame.showSection(MainFrame.REPORTS);
            }
            case PENDING -> {
                frame.matchesPanel().selectTab(MatchStatus.PENDING);
                frame.showSection(MainFrame.MATCHES);
            }
            case CONFIRMED -> {
                frame.matchesPanel().selectTab(MatchStatus.CONFIRMED);
                frame.showSection(MainFrame.MATCHES);
            }
        }
    }

    // ---------- Каталог ----------

    @Override
    public void onFilterChanged(ReportFilter filter) {
        loadReports(filter);
    }

    private void loadReports(ReportFilter filter) {
        ReportKind kind = filter.kind();
        int request = requestNumbers.merge(kind, 1, Integer::sum);
        ReportsPanel view = frame.reportsPanel();
        view.showLoading(kind);
        Async.run(() -> reportService.list(filter),
                reports -> {
                    if (request == requestNumbers.get(kind)) {        // игнорируем устаревшие ответы
                        view.showReports(kind, reports);
                    }
                },
                error -> {
                    if (request == requestNumbers.get(kind)) {
                        view.showError(kind, ErrorMessages.describe(error));
                    }
                });
    }

    @Override
    public void onOpenReport(long reportId) {
        Async.run(() -> reportService.get(reportId),
                this::showDetails,
                error -> Dialogs.error(frame, ErrorMessages.describe(error)));
    }

    private void showDetails(Report report) {
        ReportDetailsDialog dialog = new ReportDetailsDialog(frame, report);
        dialog.setListener(this);
        dialog.setVisible(true);
    }

    // ---------- Форма ----------

    public void newReport() {
        openForm(null, frame.reportsPanel().selectedKind());
    }

    private void openForm(Report existing, ReportKind defaultKind) {
        ReportForm form = new ReportForm(frame, existing, defaultKind);
        form.setListener((f, input) -> save(f, existing, input));
        form.setVisible(true);
    }

    private void save(ReportForm form, Report existing, ReportInput input) {
        form.clearErrors();
        form.setSaving(true);
        Async.run(() -> existing == null ? reportService.create(input) : reportService.update(existing.id(), input),
                saved -> {
                    form.dispose();
                    frame.setStatus((existing == null ? "Создано объявление " : "Сохранено объявление ")
                            + saved.shortTitle() + ".");
                    frame.reportsPanel().selectKind(saved.kind());
                    frame.showSection(MainFrame.REPORTS);
                    dataChanged.run();
                },
                error -> {
                    form.setSaving(false);
                    if (error instanceof ValidationException v) {
                        form.showFieldErrors(v.fieldErrors());
                    } else {
                        form.showGeneralError(ErrorMessages.describe(error));
                    }
                });
    }

    // ---------- Подробности ----------

    @Override
    public void onEdit(ReportDetailsDialog dialog, Report report) {
        dialog.dispose();
        openForm(report, report.kind());
    }

    @Override
    public void onArchive(ReportDetailsDialog dialog, Report report) {
        boolean ok = Dialogs.confirm(dialog, "Архивирование",
                "Архивировать объявление " + report.shortTitle() + "?\n\n"
                        + "Объявление станет доступно только для просмотра,\n"
                        + "все его ожидающие совпадения будут отклонены.", "Архивировать");
        if (!ok) {
            return;
        }
        dialog.setBusy(true);
        Async.run(() -> {
                    reportService.archive(report.id());
                    return null;
                },
                done -> {
                    dialog.dispose();
                    frame.setStatus("Объявление №" + report.id() + " перенесено в архив.");
                    dataChanged.run();
                },
                error -> {
                    dialog.setBusy(false);
                    Dialogs.error(dialog, ErrorMessages.describe(error));
                });
    }

    @Override
    public void onFindMatches(ReportDetailsDialog dialog, Report report) {
        dialog.dispose();
        matchController.openCandidates(report);
    }
}
