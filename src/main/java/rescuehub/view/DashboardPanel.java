package rescuehub.view;

import rescuehub.model.DashboardStats;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Главный экран: приветственный блок и четыре показателя, вычисленных из базы данных. */
public class DashboardPanel extends JPanel {

    public enum Card { ACTIVE_LOST, ACTIVE_FOUND, PENDING, CONFIRMED }

    public interface Listener {
        void onRefreshDashboard();

        void onLoadDemoData();

        void onCardSelected(Card card);
    }

    private final JLabel heroNumber = Theme.label("—", Theme.NUMBER.deriveFont(44f), Theme.ACCENT);
    private final JLabel activeLost = number(Theme.TEXT);
    private final JLabel activeFound = number(Theme.TEXT);
    private final JLabel pending = number(Theme.WARNING);
    private final JLabel confirmed = number(Theme.MINT);
    private final JButton refreshButton = Theme.secondaryButton("Обновить");
    private final JButton demoButton = Theme.primaryButton("Загрузить учебные данные (seed.sql)");
    private final JPanel emptyHint = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final StatePanel state;
    private Listener listener;

    public DashboardPanel() {
        super(new BorderLayout());
        setOpaque(false);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(left(buildHero()));
        body.add(Box.createVerticalStrut(26));

        JPanel statsHead = new JPanel(new BorderLayout());
        statsHead.setOpaque(false);
        statsHead.add(Theme.caption("Показатели центра"), BorderLayout.WEST);
        statsHead.add(refreshButton, BorderLayout.EAST);
        body.add(left(statsHead));
        body.add(Box.createVerticalStrut(10));

        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 14));
        grid.setOpaque(false);
        grid.add(statCard(activeLost, "Активные потерянные", "Ищут хозяева", Card.ACTIVE_LOST));
        grid.add(statCard(activeFound, "Активные найденные", "Ждут своих хозяев", Card.ACTIVE_FOUND));
        grid.add(statCard(pending, "Ожидают проверки", "Совпадения без решения", Card.PENDING));
        grid.add(statCard(confirmed, "Успешно завершены", "Подтверждённые пары", Card.CONFIRMED));
        body.add(left(grid));
        body.add(Box.createVerticalStrut(18));

        RoundedPanel help = new RoundedPanel(new BorderLayout(0, 8));
        Theme.card(help);
        help.add(Theme.caption("Как работать с системой"), BorderLayout.NORTH);
        String mint = Theme.hex(Theme.MINT);
        help.add(Theme.label("<html><div style='line-height:150%'>"
                + "<span style='color:" + mint + "'>1</span>&nbsp; Зарегистрируйте объявление кнопкой «Новое объявление».<br>"
                + "<span style='color:" + mint + "'>2</span>&nbsp; Откройте его в разделе «Объявления» и нажмите «Найти совпадения».<br>"
                + "<span style='color:" + mint + "'>3</span>&nbsp; Сравните пару: район 35, окрас 30, дата 20, размер 15 баллов — "
                + "это совпадение признаков, а не вероятность.<br>"
                + "<span style='color:" + mint + "'>4</span>&nbsp; Подтвердите пару после связи с людьми — оба объявления будут завершены."
                + "</div></html>", Theme.BASE, Theme.TEXT), BorderLayout.CENTER);
        emptyHint.setOpaque(false);
        emptyHint.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        emptyHint.add(demoButton);
        emptyHint.setVisible(false);
        help.add(emptyHint, BorderLayout.SOUTH);
        body.add(left(help));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(body, BorderLayout.NORTH);
        state = new StatePanel(top);
        add(state, BorderLayout.CENTER);

        refreshButton.addActionListener(e -> listener.onRefreshDashboard());
        demoButton.addActionListener(e -> listener.onLoadDemoData());
        state.setRetryAction(() -> listener.onRefreshDashboard());
    }

    /** Заголовок как в образце: две строки, вторая — мятным цветом, справа градиентная карточка. */
    private JPanel buildHero() {
        JPanel hero = new JPanel(new BorderLayout(24, 0));
        hero.setOpaque(false);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(left(Theme.label("Каждый питомец", Theme.HERO, Theme.TEXT)));
        text.add(left(Theme.label("должен вернуться домой.", Theme.HERO, Theme.MINT)));
        text.add(Box.createVerticalStrut(10));
        text.add(left(Theme.label("Потерянные и найденные животные, совпадения и решения — в одном месте.",
                Theme.BASE.deriveFont(15f), Theme.MUTED)));
        hero.add(text, BorderLayout.CENTER);

        RoundedPanel highlight = new RoundedPanel(null, 24);
        highlight.setLayout(new BoxLayout(highlight, BoxLayout.Y_AXIS));
        highlight.setBackground(Theme.HERO_START);
        highlight.gradientTo(Theme.HERO_END).borderColor(Theme.ACCENT.darker());
        highlight.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        highlight.add(left(heroNumber));
        highlight.add(left(Theme.label("животных вернулись домой", Theme.BASE, Theme.MUTED)));
        highlight.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        highlight.addMouseListener(click(Card.CONFIRMED));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(highlight, BorderLayout.NORTH);
        hero.add(holder, BorderLayout.EAST);
        return hero;
    }

    private static <T extends java.awt.Component> T left(T c) {
        if (c instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return c;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private static JLabel number(Color color) {
        return left(Theme.label("—", Theme.NUMBER, color));
    }

    private MouseAdapter click(Card card) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                listener.onCardSelected(card);
            }
        };
    }

    private JPanel statCard(JLabel value, String title, String hint, Card card) {
        RoundedPanel p = new RoundedPanel(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        Theme.card(p);
        p.add(value);
        p.add(Box.createVerticalStrut(2));
        p.add(left(Theme.label(title, Theme.BOLD.deriveFont(14f), Theme.TEXT)));
        p.add(Box.createVerticalStrut(3));
        p.add(left(Theme.label(hint, Theme.SMALL, Theme.MUTED)));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        p.setToolTipText("Открыть список");
        p.addMouseListener(click(card));
        return p;
    }

    public void showLoading() {
        refreshButton.setEnabled(false);
        state.showLoading();
    }

    public void showStats(DashboardStats stats, boolean databaseEmpty) {
        heroNumber.setText(String.valueOf(stats.confirmedPairs()));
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
