package rescuehub.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

/** Ячейка таблицы со статусом: подпись + значок + цвет. */
class StatusCellRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (value instanceof Enum<?> status) {
            Color[] colors = Theme.statusColors(status);
            l.setText(Theme.statusText(status));
            l.setForeground(colors[1]);
            l.setBackground(isSelected ? Theme.SELECTION : colors[0]);
            l.setFont(Theme.BOLD);
        }
        l.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        return l;
    }
}
