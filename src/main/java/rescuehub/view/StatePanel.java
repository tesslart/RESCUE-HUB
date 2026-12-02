package rescuehub.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridBagLayout;

/** Контейнер с четырьмя состояниями экрана: загрузка, результат, пустой список, ошибка (с повтором). */
public class StatePanel extends JPanel {

    private static final String CONTENT = "content";
    private static final String LOADING = "loading";
    private static final String EMPTY = "empty";
    private static final String ERROR = "error";

    private final CardLayout cards = new CardLayout();
    private final JLabel loadingLabel = new JLabel("Загрузка…");
    private final JLabel emptyLabel = new JLabel();
    private final JLabel errorLabel = new JLabel();
    private final JButton retryButton = Theme.secondaryButton("Повторить");
    private Runnable retryAction = () -> { };

    public StatePanel(JComponent content) {
        setLayout(cards);
        setOpaque(false);
        add(content, CONTENT);

        JProgressBar progress = new JProgressBar();
        progress.setIndeterminate(true);
        loadingLabel.setForeground(Theme.MUTED);
        add(centered(loadingLabel, progress), LOADING);

        emptyLabel.setForeground(Theme.MUTED);
        emptyLabel.setFont(Theme.H2.deriveFont(14f));
        add(centered(emptyLabel), EMPTY);

        errorLabel.setForeground(Theme.ERROR);
        retryButton.addActionListener(e -> retryAction.run());
        add(centered(Theme.label("⚠ Не удалось загрузить данные", Theme.H2, Theme.ERROR), errorLabel, retryButton), ERROR);
        cards.show(this, LOADING);
    }

    private static JPanel centered(JComponent... items) {
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        for (JComponent item : items) {
            item.setAlignmentX(Component.CENTER_ALIGNMENT);
            column.add(item);
            column.add(Box.createVerticalStrut(10));
        }
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        wrapper.add(column);
        return wrapper;
    }

    public void setRetryAction(Runnable action) {
        this.retryAction = action;
    }

    public void showLoading() {
        cards.show(this, LOADING);
    }

    public void showContent() {
        cards.show(this, CONTENT);
    }

    public void showEmpty(String message) {
        emptyLabel.setText(message);
        cards.show(this, EMPTY);
    }

    public void showError(String message) {
        errorLabel.setText("<html><div style='text-align:center;width:420px'>" + escape(message) + "</div></html>");
        cards.show(this, ERROR);
    }

    static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }
}
