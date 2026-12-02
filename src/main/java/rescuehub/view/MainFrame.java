package rescuehub.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.LinkedHashMap;
import java.util.Map;

/** Главное окно: шапка с логотипом, навигацией и кнопкой «Новое объявление»; разделы в CardLayout. */
public class MainFrame extends JFrame {

    public static final String DASHBOARD = "dashboard";
    public static final String REPORTS = "reports";
    public static final String MATCHES = "matches";

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, JToggleButton> navButtons = new LinkedHashMap<>();
    private final JButton newReportButton = Theme.primaryButton("+  Новое объявление");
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
        content.setBorder(BorderFactory.createEmptyBorder(22, 32, 6, 32));
        content.add(dashboardPanel, DASHBOARD);
        content.add(reportsPanel, REPORTS);
        content.add(matchesPanel, MATCHES);
        root.add(content, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 32, 10, 32)));
        footer.add(statusBar, BorderLayout.CENTER);
        footer.add(Theme.label("RESCUE HUB · Java Swing + SQLite", Theme.SMALL, Theme.MUTED), BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        showSection(DASHBOARD);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 32, 12, 32)));

        JLabel logo = new JLabel("<html><span style='color:" + Theme.hex(Theme.MINT) + "'>✦</span>&nbsp;&nbsp;"
                + "RESCUE <span style='color:" + Theme.hex(Theme.MINT) + "'>HUB</span></html>");
        logo.setFont(Theme.H2.deriveFont(17f));
        logo.setForeground(Theme.TEXT);
        header.add(logo, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        addNav(right, group, DASHBOARD, "Сводка");
        addNav(right, group, REPORTS, "Объявления");
        addNav(right, group, MATCHES, "Совпадения");
        right.add(Box.createHorizontalStrut(18));
        right.add(newReportButton);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void addNav(JPanel nav, ButtonGroup group, String section, String title) {
        JToggleButton b = Theme.navButton(title);
        b.addActionListener(e -> showSection(section));
        group.add(b);
        navButtons.put(section, b);
        nav.add(b);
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
