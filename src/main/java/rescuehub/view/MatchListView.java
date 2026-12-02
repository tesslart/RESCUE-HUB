package rescuehub.view;

import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Consumer;

/** Список пар сверху и экран сравнения снизу; используется в разделе совпадений и в окне кандидатов. */
class MatchListView extends JPanel {

    private final MatchTableModel model;
    private final JTable table;
    private final ComparePanel compare = new ComparePanel();
    private final StatePanel state;
    private final String emptyMessage;

    MatchListView(String dateColumn, String emptyMessage) {
        super(new BorderLayout());
        setOpaque(false);
        this.emptyMessage = emptyMessage;
        model = new MatchTableModel(dateColumn);
        table = new JTable(model);
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(Theme.BORDER);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(MatchStatus.class, new StatusCellRenderer());
        int[] widths = {60, 310, 310, 175, 60, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                MatchDetails d = row >= 0 ? model.rowAt(row) : null;
                compare.setDetails(d, d != null && d.match().isPending());
            }
        });

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        tableCard.add(tableScroll);
        compare.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableCard, compare);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setResizeWeight(0.3);
        split.setDividerLocation(175);
        split.setOpaque(false);
        state = new StatePanel(split);
        add(state, BorderLayout.CENTER);
    }

    void setActions(Consumer<MatchDetails> onConfirm, Consumer<MatchDetails> onReject) {
        compare.setActions(onConfirm, onReject);
    }

    void setRetryAction(Runnable retry) {
        state.setRetryAction(retry);
    }

    void showLoading() {
        state.showLoading();
    }

    void showError(String message) {
        state.showError(message);
    }

    void showMatches(List<MatchDetails> matches) {
        long selectedId = table.getSelectedRow() >= 0 ? model.rowAt(table.getSelectedRow()).match().id() : -1;
        model.setRows(matches);
        if (matches.isEmpty()) {
            compare.setDetails(null, false);
            state.showEmpty(emptyMessage);
            return;
        }
        int index = Math.max(0, model.indexOfMatch(selectedId));
        table.setRowSelectionInterval(index, index);
        state.showContent();
    }

    void setBusy(boolean busy) {
        compare.setBusy(busy);
        table.setEnabled(!busy);
    }
}
