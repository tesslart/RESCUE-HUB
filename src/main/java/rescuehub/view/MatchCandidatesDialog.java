package rescuehub.view;

import rescuehub.model.MatchDetails;
import rescuehub.model.Report;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.List;
import java.util.function.Consumer;

/** Окно «Найти совпадения»: кандидаты для одного объявления (по убыванию баллов) и сравнение пары. */
public class MatchCandidatesDialog extends JDialog {

    private final MatchListView list = new MatchListView("Дата создания",
            "Кандидатов с оценкой от 50 баллов нет. Попробуйте позже, когда появятся новые объявления.");
    private final JButton closeButton = Theme.secondaryButton("Закрыть");

    public MatchCandidatesDialog(Window owner, Report source) {
        super(owner, "Совпадения для объявления №" + source.id(), ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        root.add(Theme.sectionHeader("Кандидаты для объявления №" + source.id(),
                source.kind().label() + ": " + source.shortTitle() + " · сортировка по убыванию баллов"),
                BorderLayout.NORTH);
        root.add(list, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.add(closeButton);
        root.add(bottom, BorderLayout.SOUTH);
        closeButton.addActionListener(e -> dispose());
        setContentPane(root);
        setSize(1080, 700);
        setLocationRelativeTo(owner);
    }

    public void setActions(Consumer<MatchDetails> onConfirm, Consumer<MatchDetails> onReject, Runnable onRetry) {
        list.setActions(onConfirm, onReject);
        list.setRetryAction(onRetry);
    }

    public void showLoading() {
        list.showLoading();
    }

    public void showCandidates(List<MatchDetails> candidates) {
        list.showMatches(candidates);
    }

    public void showError(String message) {
        list.showError(message);
    }

    public void setBusy(boolean busy) {
        list.setBusy(busy);
        closeButton.setEnabled(!busy);
    }
}
