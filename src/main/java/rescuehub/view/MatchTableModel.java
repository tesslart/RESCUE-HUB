package rescuehub.view;

import rescuehub.model.MatchDetails;
import rescuehub.model.MatchStatus;
import rescuehub.model.Report;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Строки списка совпадений. */
class MatchTableModel extends AbstractTableModel {

    private final String dateColumn;
    private List<MatchDetails> rows = new ArrayList<>();

    MatchTableModel(String dateColumn) {
        this.dateColumn = dateColumn;
    }

    void setRows(List<MatchDetails> details) {
        rows = new ArrayList<>(details);
        fireTableDataChanged();
    }

    MatchDetails rowAt(int row) {
        return rows.get(row);
    }

    int indexOfMatch(long matchId) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).match().id() == matchId) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return 6;
    }

    @Override
    public String getColumnName(int column) {
        return switch (column) {
            case 0 -> "Баллы";
            case 1 -> "Потерялся";
            case 2 -> "Найден";
            case 3 -> "Статус";
            case 4 -> "Пара №";
            default -> dateColumn;
        };
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0, 4 -> Long.class;
            case 3 -> MatchStatus.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        MatchDetails d = rows.get(row);
        return switch (column) {
            case 0 -> (long) d.score();
            case 1 -> describe(d.lost());
            case 2 -> describe(d.found());
            case 3 -> d.match().status();
            case 4 -> d.match().id();
            default -> d.match().decidedAt() != null ? d.match().decidedAt() : d.match().createdAt();
        };
    }

    private static String describe(Report r) {
        return r.shortTitle();
    }
}
