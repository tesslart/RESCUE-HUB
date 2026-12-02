package rescuehub.controller;

import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;
import rescuehub.service.MatchService;
import rescuehub.view.Dialogs;
import rescuehub.view.MainFrame;
import rescuehub.view.MatchCandidatesDialog;
import rescuehub.view.MatchesPanel;

import java.awt.Component;
import java.util.function.Consumer;

/** Поиск кандидатов, сравнение, подтверждение и отклонение пар, история. */
public class MatchController implements MatchesPanel.Listener {

    private final MatchService matchService;
    private final MainFrame frame;
    private Runnable dataChanged = () -> { };

    public MatchController(MatchService matchService, MainFrame frame) {
        this.matchService = matchService;
        this.frame = frame;
        frame.matchesPanel().setListener(this);
    }

    public void setDataChangedHandler(Runnable dataChanged) {
        this.dataChanged = dataChanged;
    }

    public void refresh() {
        for (MatchStatus status : MatchStatus.values()) {
            load(status);
        }
    }

    private void load(MatchStatus status) {
        MatchesPanel view = frame.matchesPanel();
        view.showLoading(status);
        Async.run(() -> matchService.listByStatus(status),
                list -> view.showMatches(status, list),
                error -> view.showError(status, ErrorMessages.describe(error)));
    }

    // ---------- Раздел «Совпадения» ----------

    @Override
    public void onRefreshMatches() {
        refresh();
    }

    @Override
    public void onFindAllMatches() {
        MatchesPanel view = frame.matchesPanel();
        view.setBusy(true);
        Async.run(matchService::findMatchesForAllOpen,
                pending -> {
                    view.setBusy(false);
                    frame.setStatus("Поиск завершён. Ожидают проверки: " + pending + ".");
                    view.selectTab(MatchStatus.PENDING);
                    dataChanged.run();
                },
                error -> {
                    view.setBusy(false);
                    Dialogs.error(frame, ErrorMessages.describe(error));
                });
    }

    @Override
    public void onConfirm(MatchDetails details) {
        confirm(frame, details, frame.matchesPanel()::setBusy, () -> { });
    }

    @Override
    public void onReject(MatchDetails details) {
        reject(frame, details, frame.matchesPanel()::setBusy, () -> { });
    }

    // ---------- Окно кандидатов для одного объявления ----------

    public void openCandidates(Report source) {
        MatchCandidatesDialog dialog = new MatchCandidatesDialog(frame, source);
        Runnable reload = () -> loadCandidates(dialog, source);
        dialog.setActions(
                d -> confirm(dialog, d, dialog::setBusy, dialog::dispose),
                d -> reject(dialog, d, dialog::setBusy, reload),
                reload);
        reload.run();
        dialog.setVisible(true);
    }

    private void loadCandidates(MatchCandidatesDialog dialog, Report source) {
        dialog.showLoading();
        Async.run(() -> matchService.findMatches(source.id()),
                candidates -> {
                    dialog.showCandidates(candidates);
                    dataChanged.run();              // могли появиться новые PENDING-записи
                },
                error -> dialog.showError(ErrorMessages.describe(error)));
    }

    // ---------- Решения ----------

    private void confirm(Component owner, MatchDetails d, Consumer<Boolean> busy, Runnable after) {
        boolean ok = Dialogs.confirm(owner, "Подтверждение совпадения",
                "Подтвердить, что это одно и то же животное?\n\n"
                        + "Потерялся: " + d.lost().shortTitle() + "\n"
                        + "Найден:      " + d.found().shortTitle() + "\n"
                        + "Оценка: " + d.score() + " из 100\n\n"
                        + "Оба объявления будут завершены, остальные ожидающие пары\n"
                        + "с их участием — отклонены. Решение нельзя отменить.", "Подтвердить");
        if (!ok) {
            return;
        }
        busy.accept(true);                           // блокируем повторное нажатие
        Async.run(() -> matchService.confirm(d.match().id()),
                confirmed -> {
                    busy.accept(false);
                    frame.setStatus("Пара №" + confirmed.match().id() + " подтверждена "
                            + confirmed.match().decidedAt() + ".");
                    Dialogs.info(owner, "Готово", "Совпадение подтверждено. Объявления №" + d.lost().id()
                            + " и №" + d.found().id() + " завершены.");
                    after.run();
                    dataChanged.run();
                },
                error -> {
                    busy.accept(false);
                    Dialogs.error(owner, ErrorMessages.describe(error));
                    dataChanged.run();               // показать актуальное состояние
                });
    }

    private void reject(Component owner, MatchDetails d, Consumer<Boolean> busy, Runnable after) {
        boolean ok = Dialogs.confirm(owner, "Отклонение совпадения",
                "Отклонить пару №" + d.match().id() + "?\n\n"
                        + "Потерялся: " + d.lost().shortTitle() + "\n"
                        + "Найден:      " + d.found().shortTitle() + "\n\n"
                        + "Объявления останутся активными, эта пара больше не будет предлагаться.", "Отклонить");
        if (!ok) {
            return;
        }
        busy.accept(true);
        Async.run(() -> {
                    matchService.reject(d.match().id());
                    return null;
                },
                done -> {
                    busy.accept(false);
                    frame.setStatus("Пара №" + d.match().id() + " отклонена.");
                    after.run();
                    dataChanged.run();
                },
                error -> {
                    busy.accept(false);
                    Dialogs.error(owner, ErrorMessages.describe(error));
                    dataChanged.run();
                });
    }
}
