package rescuehub.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

/** Главное окно: шапка с названием центра и кнопкой «Новое объявление», навигация и разделы в CardLayout. */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String REPORTS = "reports";
    public static final String MATCHES = "matches";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JToggleButton> navButtons = new LinkedHashMap<>();
    private final JButton newReportButton = Theme.primaryButton("+ Новое объявление");
    private final JLabel statusBar = Theme.label(" ", Theme.SMALL, Theme.MUTED);

    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final ReportsPanel reportsPanel = new ReportsPanel();
    private final MatchesPanel matchesPanel = new MatchesPanel();

    public MainFrame() {
        super("RESCUE HUB — поиск потерянных животных");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BACKGROUND);
        root.add(buildHeader(), BorderLayout.NORTH);

        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        content.add(dashboardPanel, DASHBOARD);
        content.add(reportsPanel, REPORTS);
        content.add(matchesPanel, MATCHES);
        root.add(content, BorderLayout.CENTER);

        statusBar.setBorder(BorderFactory.createEmptyBorder(4, 20, 8, 20));
        root.add(statusBar, BorderLayout.SOUTH);
        setContentPane(root);
        showSection(DASHBOARD);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 20, 0, 20)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(Theme.label("RESCUE HUB", Theme.H1, Theme.ACCENT));
        titles.add(Theme.label("Волонтёрский центр поиска потерянных животных", Theme.BASE, Theme.MUTED));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        actions.setOpaque(false);
        actions.add(newReportButton);
        top.add(actions, BorderLayout.EAST);
        header.add(top, BorderLayout.NORTH);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        ButtonGroup group = new ButtonGroup();
        addNav(nav, group, DASHBOARD, "Сводка");
        addNav(nav, group, REPORTS, "Объявления");
        addNav(nav, group, MATCHES, "Совпадения и история");
        header.add(nav, BorderLayout.SOUTH);
        return header;
    }

    private void addNav(JPanel nav, ButtonGroup group, String section, String title) {
        JToggleButton b = new JToggleButton(title);
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> showSection(section));
        b.addChangeListener(e -> styleNav(b));
        group.add(b);
        navButtons.put(section, b);
        nav.add(b);
        nav.add(Box.createHorizontalStrut(4));
        styleNav(b);
    }

    private static void styleNav(JToggleButton b) {
        boolean selected = b.isSelected();
        b.setForeground(selected ? Theme.ACCENT : Theme.MUTED);
        b.setFont(selected ? Theme.BOLD : Theme.BASE);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, selected ? Theme.ACCENT : new Color(0, 0, 0, 0)),
                BorderFactory.createEmptyBorder(6, 12, 8, 12)));
    }

    public void showSection(String section) {
        cards.show(content, section);
        navButtons.get(section).setSelected(true);
    }

    public void onNewReport(Runnable action) {
        newReportButton.addActionListener(e -> action.run());
    }

    public void setStatus(String text) {
        statusBar.setText(text == null || text.isBlank() ? " " : text);
    }

    public DashboardPanel dashboardPanel() {
        return dashboardPanel;
    }

    public ReportsPanel reportsPanel() {
        return reportsPanel;
    }

    public MatchesPanel matchesPanel() {
        return matchesPanel;
    }
}
