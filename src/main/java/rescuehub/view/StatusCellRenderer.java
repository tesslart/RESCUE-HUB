package rescuehub.view;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Component;
import java.awt.FlowLayout;

/** Ячейка таблицы со статусом в виде «пилюли»: подпись + значок + цвет. */
class StatusCellRenderer implements TableCellRenderer {

    private final JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private final PillLabel pill = new PillLabel();

    StatusCellRenderer() {
        holder.add(pill);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                   boolean hasFocus, int row, int column) {
        holder.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
        if (value instanceof Enum<?> status) {
            pill.setStatus(status);
        }
        return holder;
    }
}
