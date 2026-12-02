package rescuehub.view;

import rescuehub.model.Report;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Карточка со всеми признаками объявления (используется в подробностях и при сравнении). */
class ReportCard extends RoundedPanel {

    ReportCard(Report r, boolean showContact) {
        super(new BorderLayout(0, 12));
        Theme.card(this);

        JPanel head = new JPanel(new BorderLayout(8, 0));
        head.setOpaque(false);
        JPanel titles = new JPanel(new BorderLayout(0, 2));
        titles.setOpaque(false);
        titles.add(Theme.label(r.kind().label().toUpperCase() + " · " + r.species().label().toUpperCase(),
                Theme.CAPTION, Theme.MINT), BorderLayout.NORTH);
        titles.add(Theme.label("Объявление №" + r.id(), Theme.H2, Theme.TEXT), BorderLayout.CENTER);
        head.add(titles, BorderLayout.WEST);
        JPanel badgeWrap = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(Theme.statusBadge(r.status()));
        head.add(badgeWrap, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        int row = 0;
        row = line(grid, row, "Вид", r.species().label());
        row = line(grid, row, "Размер", r.size().label());
        row = line(grid, row, "Окрас", r.color().label());
        row = line(grid, row, "Район", r.district().label());
        row = line(grid, row, "Дата происшествия", r.eventDate().toString());
        row = line(grid, row, "Статус", r.status().label());
        if (showContact) {
            row = line(grid, row, "Учебный контакт", r.contact());
        }
        line(grid, row, "Создано", r.createdAt());
        add(grid, BorderLayout.CENTER);

        JTextArea text = new JTextArea(r.description());
        text.setEditable(false);
        ((javax.swing.text.DefaultCaret) text.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setRows(3);
        text.setBackground(Theme.SURFACE_2);
        text.setForeground(Theme.TEXT);
        text.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JPanel description = new JPanel(new BorderLayout(0, 4));
        description.setOpaque(false);
        description.add(Theme.label("Описание / комментарий", Theme.SMALL, Theme.MUTED), BorderLayout.NORTH);
        description.add(text, BorderLayout.CENTER);
        add(description, BorderLayout.SOUTH);
    }

    private static int line(JPanel grid, int row, String name, String value) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 0, 2, 14);
        grid.add(Theme.label(name, Theme.BASE, Theme.MUTED), c);
        c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = row;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(2, 0, 2, 0);
        JLabel v = Theme.label(value, Theme.BOLD, Theme.TEXT);
        grid.add(v, c);
        return row + 1;
    }
}
