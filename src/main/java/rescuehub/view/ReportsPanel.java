package rescuehub.view;

import rescuehub.model.District;
import rescuehub.model.Report;
import rescuehub.model.ReportFilter;
import rescuehub.model.ReportKind;
import rescuehub.model.ReportStatus;
import rescuehub.model.Species;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Каталог объявлений: вкладки «Потерялись» и «Найдены», поиск, фильтры и сортировка по дате. */
public class ReportsPanel extends JPanel {

    public interface Listener {
        void onFilterChanged(ReportFilter filter);

        void onOpenReport(long reportId);
    }

    private final JTabbedPane tabs = new JTabbedPane();
    private final Map<ReportKind, ReportListPanel> lists = new EnumMap<>(ReportKind.class);
    private Listener listener;

    public ReportsPanel() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        add(Theme.label("Каталог объявлений", Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        for (ReportKind kind : ReportKind.values()) {
            ReportListPanel list = new ReportListPanel(kind);
            lists.put(kind, list);
            tabs.addTab(kind.pluralLabel(), list);
        }
        add(tabs, BorderLayout.CENTER);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public ReportKind selectedKind() {
        return ReportKind.values()[tabs.getSelectedIndex()];
    }

    public void selectKind(ReportKind kind) {
        tabs.setSelectedIndex(kind.ordinal());
    }

    public ReportFilter currentFilter(ReportKind kind) {
        return lists.get(kind).filter();
    }

    /** Показать только активные объявления данного типа (переход со сводки). */
    public void showOnlyActive(ReportKind kind) {
        selectKind(kind);
        lists.get(kind).setStatusFilter(ReportStatus.OPEN);
    }

    public void showLoading(ReportKind kind) {
        lists.get(kind).state.showLoading();
    }

    public void showReports(ReportKind kind, List<Report> reports) {
        lists.get(kind).showReports(reports);
    }

    public void showError(ReportKind kind, String message) {
        lists.get(kind).state.showError(message);
    }

    /** Список одного типа объявлений. */
    private final class ReportListPanel extends JPanel {

        private final ReportKind kind;
        private final JTextField search = new JTextField(18);
        private final JComboBox<Object> district = Combos.withAll("Все районы", District.values());
        private final JComboBox<Object> species = Combos.withAll("Все виды", Species.values());
        private final JComboBox<Object> status = Combos.withAll("Все статусы", ReportStatus.values());
        private final JComboBox<String> sort = new JComboBox<>(new String[]{"Сначала новые", "Сначала старые"});
        private final ReportTableModel model = new ReportTableModel();
        private final JTable table = new JTable(model);
        private final JButton openButton = Theme.primaryButton("Подробнее");
        private final JLabel counter = Theme.label(" ", Theme.SMALL, Theme.MUTED);
        private final StatePanel state;
        private final Timer searchDelay = new Timer(300, e -> fireFilterChanged());
        private boolean silent;

        ReportListPanel(ReportKind kind) {
            super(new BorderLayout(0, 8));
            this.kind = kind;
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            setBackground(Theme.BACKGROUND);

            JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            filters.setOpaque(false);
            filters.add(new JLabel("Поиск по описанию:"));
            filters.add(search);
            filters.add(district);
            filters.add(species);
            filters.add(status);
            filters.add(sort);
            JButton reset = Theme.secondaryButton("Сбросить");
            filters.add(reset);
            add(filters, BorderLayout.NORTH);

            table.setRowHeight(28);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setAutoCreateRowSorter(false);
            table.setFillsViewportHeight(true);
            table.setShowVerticalLines(false);
            table.setGridColor(Theme.BORDER);
            table.setDefaultRenderer(ReportStatus.class, new StatusCellRenderer());
            int[] widths = {50, 80, 100, 90, 110, 95, 120, 420};
            for (int i = 0; i < widths.length; i++) {
                table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            }
            table.getTableHeader().setReorderingAllowed(false);
            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
            state = new StatePanel(scroll);
            state.setRetryAction(this::fireFilterChanged);
            add(state, BorderLayout.CENTER);

            JPanel bottom = new JPanel(new BorderLayout());
            bottom.setOpaque(false);
            bottom.add(counter, BorderLayout.WEST);
            bottom.add(openButton, BorderLayout.EAST);
            add(bottom, BorderLayout.SOUTH);
            openButton.setEnabled(false);

            searchDelay.setRepeats(false);
            search.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    searchDelay.restart();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    searchDelay.restart();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    searchDelay.restart();
                }
            });
            district.addActionListener(e -> fireFilterChanged());
            species.addActionListener(e -> fireFilterChanged());
            status.addActionListener(e -> fireFilterChanged());
            sort.addActionListener(e -> fireFilterChanged());
            reset.addActionListener(e -> reset());

            table.getSelectionModel().addListSelectionListener(e -> openButton.setEnabled(table.getSelectedRow() >= 0));
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && table.rowAtPoint(e.getPoint()) >= 0) {
                        openSelected();
                    }
                }
            });
            openButton.addActionListener(e -> openSelected());
        }

        private void openSelected() {
            int row = table.getSelectedRow();
            if (row >= 0 && listener != null) {
                listener.onOpenReport(model.rowAt(row).id());
            }
        }

        ReportFilter filter() {
            return new ReportFilter(kind, search.getText(),
                    Combos.selected(district, District.class),
                    Combos.selected(species, Species.class),
                    Combos.selected(status, ReportStatus.class),
                    sort.getSelectedIndex() == 0);
        }

        void setStatusFilter(ReportStatus value) {
            silent = true;
            search.setText("");
            district.setSelectedIndex(0);
            species.setSelectedIndex(0);
            silent = false;
            status.setSelectedItem(value);
            fireFilterChanged();
        }

        private void reset() {
            silent = true;
            search.setText("");
            district.setSelectedIndex(0);
            species.setSelectedIndex(0);
            status.setSelectedIndex(0);
            sort.setSelectedIndex(0);
            silent = false;
            fireFilterChanged();
        }

        private void fireFilterChanged() {
            searchDelay.stop();
            if (!silent && listener != null) {
                listener.onFilterChanged(filter());
            }
        }

        void showReports(List<Report> reports) {
            Long selectedId = table.getSelectedRow() >= 0 ? model.rowAt(table.getSelectedRow()).id() : null;
            model.setRows(reports);
            counter.setText("Найдено объявлений: " + reports.size());
            if (reports.isEmpty()) {
                boolean filtered = !search.getText().isBlank() || district.getSelectedIndex() > 0
                        || species.getSelectedIndex() > 0 || status.getSelectedIndex() > 0;
                state.showEmpty(filtered
                        ? "По заданным условиям ничего не найдено. Измените фильтры или нажмите «Сбросить»."
                        : "Объявлений пока нет. Создайте первое кнопкой «Новое объявление».");
                return;
            }
            for (int i = 0; selectedId != null && i < reports.size(); i++) {
                if (reports.get(i).id().equals(selectedId)) {
                    table.setRowSelectionInterval(i, i);
                }
            }
            state.showContent();
        }
    }
}
