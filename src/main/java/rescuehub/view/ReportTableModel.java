package rescuehub.view;

import rescuehub.model.Report;
import rescuehub.model.ReportStatus;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/** Строки каталога: вид, окрас, размер, район, дата происшествия, статус, описание. */
class ReportTableModel extends AbstractTableModel {

    private static final String[] COLUMNS = {"№", "Вид", "Окрас", "Размер", "Район", "Дата", "Статус", "Описание"};

    private List<Report> rows = new ArrayList<>();

    void setRows(List<Report> reports) {
        rows = new ArrayList<>(reports);
        fireTableDataChanged();
    }

    Report rowAt(int row) {
        return rows.get(row);
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == 6 ? ReportStatus.class : column == 0 ? Long.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Report r = rows.get(row);
        return switch (column) {
            case 0 -> r.id();
            case 1 -> r.species().label();
            case 2 -> r.color().label();
            case 3 -> r.size().label();
            case 4 -> r.district().label();
            case 5 -> r.eventDate().toString();
            case 6 -> r.status();
            default -> r.description();
        };
    }
}
