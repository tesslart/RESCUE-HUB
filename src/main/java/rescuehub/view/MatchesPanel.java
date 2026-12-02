package rescuehub.view;

import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Раздел совпадений: ожидающие проверки, история подтверждённых пар и отклонённые. */
public class MatchesPanel extends JPanel {

    public interface Listener {
        void onRefreshMatches();

        void onFindAllMatches();

        void onConfirm(MatchDetails details);

        void onReject(MatchDetails details);
    }

    private final JTabbedPane tabs = new JTabbedPane();
    private final Map<MatchStatus, MatchListView> views = new EnumMap<>(MatchStatus.class);
    private final JButton findAllButton = Theme.primaryButton("Найти совпадения для всех активных");
    private final JButton refreshButton = Theme.secondaryButton("Обновить");
    private Listener listener;

    public MatchesPanel() {
        super(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.sectionHeader("Совпадения и история",
                "Сравните пары, подтвердите или отклоните их. Решённые пары сохраняются в истории."), BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setOpaque(false);
        buttons.add(refreshButton);
        buttons.add(findAllButton);
        head.add(buttons, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        addTab(MatchStatus.PENDING, "Ожидают проверки", "Дата создания",
                "Ожидающих совпадений нет. Нажмите «Найти совпадения для всех активных» или откройте объявление.");
        addTab(MatchStatus.CONFIRMED, "История (завершённые пары)", "Дата подтверждения",
                "Подтверждённых пар пока нет.");
        addTab(MatchStatus.REJECTED, "Отклонённые", "Дата решения", "Отклонённых пар нет.");
        add(tabs, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> listener.onRefreshMatches());
        findAllButton.addActionListener(e -> listener.onFindAllMatches());
    }

    private void addTab(MatchStatus status, String title, String dateColumn, String emptyMessage) {
        MatchListView view = new MatchListView(dateColumn, emptyMessage);
        view.setActions(d -> listener.onConfirm(d), d -> listener.onReject(d));
        view.setRetryAction(() -> listener.onRefreshMatches());
        views.put(status, view);
        tabs.addTab(title, view);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void selectTab(MatchStatus status) {
        tabs.setSelectedComponent(views.get(status));
    }

    public void showLoading(MatchStatus status) {
        views.get(status).showLoading();
    }

    public void showMatches(MatchStatus status, List<MatchDetails> matches) {
        views.get(status).showMatches(matches);
        int index = tabs.indexOfComponent(views.get(status));
        String base = tabs.getTitleAt(index).replaceAll(" \\(\\d+\\)$", "");
        tabs.setTitleAt(index, base + " (" + matches.size() + ")");
    }

    public void showError(MatchStatus status, String message) {
        views.get(status).showError(message);
    }

    /** Блокировка кнопок на время операции (подтверждение, отклонение, поиск). */
    public void setBusy(boolean busy) {
        findAllButton.setEnabled(!busy);
        refreshButton.setEnabled(!busy);
        findAllButton.setText(busy ? "Выполняется…" : "Найти совпадения для всех активных");
        views.values().forEach(v -> v.setBusy(busy));
    }
}
