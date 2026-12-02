package rescuehub.view;

import rescuehub.model.Report;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

/**
 * Подробности объявления. Для активного доступны изменение, архивирование и поиск совпадений,
 * для завершённого — только просмотр.
 */
public class ReportDetailsDialog extends JDialog {

    public interface Listener {
        void onEdit(ReportDetailsDialog dialog, Report report);

        void onArchive(ReportDetailsDialog dialog, Report report);

        void onFindMatches(ReportDetailsDialog dialog, Report report);
    }

    private final JButton editButton = Theme.secondaryButton("Изменить");
    private final JButton archiveButton = Theme.secondaryButton("Архивировать");
    private final JButton findButton = Theme.primaryButton("Найти совпадения");
    private Listener listener;

    public ReportDetailsDialog(Window owner, Report report) {
        super(owner, "Объявление №" + report.id(), ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));
        root.add(new ReportCard(report, true), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new BorderLayout());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton close = Theme.secondaryButton("Закрыть");
        close.addActionListener(e -> dispose());
        if (report.isOpen()) {
            right.add(editButton);
            right.add(archiveButton);
            right.add(findButton);
            editButton.addActionListener(e -> listener.onEdit(this, report));
            archiveButton.addActionListener(e -> listener.onArchive(this, report));
            findButton.addActionListener(e -> listener.onFindMatches(this, report));
        } else {
            buttons.add(Theme.label("Объявление завершено — доступен только просмотр.", Theme.SMALL, Theme.MUTED),
                    BorderLayout.WEST);
        }
        right.add(close);
        buttons.add(right, BorderLayout.EAST);
        root.add(buttons, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setSize(new Dimension(Math.max(getWidth(), 560), getHeight()));
        setLocationRelativeTo(owner);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setBusy(boolean busy) {
        editButton.setEnabled(!busy);
        archiveButton.setEnabled(!busy);
        findButton.setEnabled(!busy);
    }
}
