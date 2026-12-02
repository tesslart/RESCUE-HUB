package rescuehub.view;

import rescuehub.model.DashboardStats;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Главный экран: четыре показателя, вычисленных из базы данных. */
public class DashboardPanel extends JPanel {

    public enum Card { ACTIVE_LOST, ACTIVE_FOUND, PENDING, CONFIRMED }

    public interface Listener {
        void onRefreshDashboard();

        void onLoadDemoData();

        void onCardSelected(Card card);
    }

    private final JLabel activeLost = number();
    private final JLabel activeFound = number();
    private final JLabel pending = number();
    private final JLabel confirmed = number();
    private final JButton refreshButton = Theme.secondaryButton("Обновить");
    private final JButton demoButton = Theme.primaryButton("Загрузить учебные данные (seed.sql)");
    private final JPanel emptyHint = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final StatePanel state;
    private Listener listener;

    public DashboardPanel() {
        super(new BorderLayout(0, 16));
        setOpaque(false);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.label("Сводка", Theme.H2, Theme.TEXT), BorderLayout.WEST);
        head.add(refreshButton, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 14));
        grid.setOpaque(false);
        grid.add(statCard(activeLost, "Активные потерянные", "Объявления «Потерялись» в статусе «Активно»", Card.ACTIVE_LOST));
        grid.add(statCard(activeFound, "Активные найденные", "Объявления «Найдены» в статусе «Активно»", Card.ACTIVE_FOUND));
        grid.add(statCard(pending, "Ожидают проверки", "Совпадения, по которым нет решения", Card.PENDING));
        grid.add(statCard(confirmed, "Успешно завершены", "Подтверждённые пары — животное вернулось", Card.CONFIRMED));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(grid);

        JPanel help = new JPanel(new BorderLayout());
        Theme.card(help);
        help.setAlignmentX(Component.LEFT_ALIGNMENT);
        help.add(new JLabel("<html><b>Как работать с системой</b><br><br>"
                + "1. Зарегистрируйте объявление кнопкой «Новое объявление».<br>"
                + "2. Откройте его в разделе «Объявления» и нажмите «Найти совпадения».<br>"
                + "3. Сравните пару: баллы показывают совпадение признаков (район 35, окрас 30, дата 20, размер 15), "
                + "а не вероятность, что это одно животное.<br>"
                + "4. Подтвердите пару после связи с людьми — оба объявления будут завершены.</html>"),
                BorderLayout.CENTER);
        emptyHint.setOpaque(false);
        emptyHint.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        emptyHint.add(demoButton);
        emptyHint.setVisible(false);
        help.add(emptyHint, BorderLayout.SOUTH);
        body.add(javax.swing.Box.createVerticalStrut(16));
        body.add(help);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        state = new StatePanel(top);
        add(state, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> listener.onRefreshDashboard());
        demoButton.addActionListener(e -> listener.onLoadDemoData());
        state.setRetryAction(() -> listener.onRefreshDashboard());
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private static JLabel number() {
        JLabel l = Theme.label("—", Theme.NUMBER, Theme.ACCENT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel statCard(JLabel value, String title, String hint, Card card) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        Theme.card(p);
        JLabel t = Theme.label(title, Theme.BOLD, Theme.TEXT);
        JLabel h = Theme.label("<html>" + hint + "</html>", Theme.SMALL, Theme.MUTED);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        h.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(value);
        p.add(t);
        p.add(javax.swing.Box.createVerticalStrut(4));
        p.add(h);
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setToolTipText("Открыть список");
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                listener.onCardSelected(card);
            }
        });
        return p;
    }

    public void showLoading() {
        refreshButton.setEnabled(false);
        state.showLoading();
    }

    public void showStats(DashboardStats stats, boolean databaseEmpty) {
        activeLost.setText(String.valueOf(stats.activeLost()));
        activeFound.setText(String.valueOf(stats.activeFound()));
        pending.setText(String.valueOf(stats.pendingMatches()));
        confirmed.setText(String.valueOf(stats.confirmedPairs()));
        emptyHint.setVisible(databaseEmpty);
        demoButton.setEnabled(true);
        refreshButton.setEnabled(true);
        state.showContent();
    }

    public void setDemoLoading(boolean loading) {
        demoButton.setEnabled(!loading);
        demoButton.setText(loading ? "Загрузка учебных данных…" : "Загрузить учебные данные (seed.sql)");
    }

    public void showError(String message) {
        refreshButton.setEnabled(true);
        state.showError(message);
    }
}
