package rescuehub.view;

import rescuehub.model.MatchDetails;
import rescuehub.model.Report;
import rescuehub.model.ScoreBreakdown;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Point;
import java.util.function.Consumer;

/** Экран сравнения: два объявления рядом, процент совпадения и расшифровка по четырём компонентам. */
public class ComparePanel extends JPanel {

    private final JPanel body = new JPanel(new BorderLayout(0, 12));
    private final JScrollPane scroll;
    private final JButton confirmButton = Theme.primaryButton("Подтвердить совпадение");
    private final JButton rejectButton = Theme.secondaryButton("Отклонить");
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    private Consumer<MatchDetails> onConfirm = d -> { };
    private Consumer<MatchDetails> onReject = d -> { };
    private MatchDetails current;

    public ComparePanel() {
        super(new BorderLayout());
        setOpaque(false);
        body.setOpaque(false);
        scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        actions.add(rejectButton);
        actions.add(confirmButton);
        add(actions, BorderLayout.SOUTH);
        confirmButton.addActionListener(e -> {
            if (current != null) {
                onConfirm.accept(current);
            }
        });
        rejectButton.addActionListener(e -> {
            if (current != null) {
                onReject.accept(current);
            }
        });
        setDetails(null, false);
    }

    public void setActions(Consumer<MatchDetails> onConfirm, Consumer<MatchDetails> onReject) {
        this.onConfirm = onConfirm;
        this.onReject = onReject;
    }

    /** @param decidable показывать ли кнопки решения (только для PENDING) */
    public void setDetails(MatchDetails details, boolean decidable) {
        current = details;
        body.removeAll();
        if (details == null) {
            JLabel hint = Theme.label("Выберите пару в списке, чтобы сравнить объявления.", Theme.BASE, Theme.MUTED);
            hint.setHorizontalAlignment(JLabel.CENTER);
            body.add(hint, BorderLayout.CENTER);
        } else {
            JPanel summary = new JPanel(new BorderLayout(0, 12));
            summary.setOpaque(false);
            summary.add(scoreHeader(details), BorderLayout.NORTH);
            summary.add(breakdownTable(details), BorderLayout.CENTER);
            body.add(summary, BorderLayout.NORTH);
            JPanel pair = new JPanel(new GridLayout(1, 2, 12, 0));
            pair.setOpaque(false);
            pair.add(new ReportCard(details.lost(), true));
            pair.add(new ReportCard(details.found(), true));
            body.add(pair, BorderLayout.CENTER);
        }
        actions.setVisible(details != null && decidable);
        setBusy(false);
        body.revalidate();
        body.repaint();
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(new Point(0, 0)));
    }

    public void setBusy(boolean busy) {
        confirmButton.setEnabled(!busy);
        rejectButton.setEnabled(!busy);
        confirmButton.setText(busy ? "Выполняется…" : "Подтвердить совпадение");
    }

    private static JPanel scoreHeader(MatchDetails d) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(18, 4), 24);
        p.setBackground(Theme.HERO_START);
        p.gradientTo(Theme.HERO_END).borderColor(Theme.ACCENT.darker());
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel number = Theme.label(d.score() + "%", Theme.NUMBER, Theme.ACCENT);
        p.add(number, BorderLayout.WEST);
        JPanel text = new JPanel(new GridLayout(3, 1));
        text.setOpaque(false);
        text.add(Theme.label("Совпадение признаков: " + d.score() + " баллов из 100  ·  пара №" + d.match().id()
                + "  ·  " + Theme.statusText(d.match().status()), Theme.BOLD, Theme.TEXT));
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(d.score());
        bar.setForeground(Theme.ACCENT);
        bar.setBackground(Theme.SURFACE_2);
        bar.setBorderPainted(false);
        bar.setOpaque(false);
        text.add(bar);
        text.add(Theme.label("Число отражает совпадение признаков, а не вероятность того, что это одно животное.",
                Theme.SMALL, Theme.MUTED));
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    private static JPanel breakdownTable(MatchDetails d) {
        ScoreBreakdown b = d.breakdown();
        Report lost = d.lost();
        Report found = d.found();
        RoundedPanel p = new RoundedPanel(new GridBagLayout());
        Theme.card(p);
        int row = 0;
        header(p, row++);
        row(p, row++, "Район", lost.district().label(), found.district().label(), b.districtPoints(), 35);
        row(p, row++, "Окрас", lost.color().label(), found.color().label(), b.colorPoints(), 30);
        row(p, row++, "Дата (0–7 дней)", lost.eventDate().toString(),
                found.eventDate() + "  (прошло дней: " + b.daysBetween() + ")", b.datePoints(), 20);
        row(p, row++, "Размер", lost.size().label(), found.size().label(), b.sizePoints(), 15);
        GridBagConstraints c = cell(0, row);
        c.gridwidth = 4;
        p.add(Theme.label("Итого", Theme.H2.deriveFont(15f), Theme.TEXT), c);
        p.add(Theme.label(b.total() + " / 100", Theme.H2.deriveFont(15f), Theme.ACCENT), cell(4, row));
        return p;
    }

    private static void header(JPanel p, int row) {
        String[] titles = {"Признак", "Потерялся", "Найден", "Совпадает", "Баллы"};
        for (int i = 0; i < titles.length; i++) {
            p.add(Theme.label(titles[i].toUpperCase(), Theme.CAPTION, Theme.MUTED), cell(i, row));
        }
    }

    private static void row(JPanel p, int row, String name, String lost, String found, int points, int max) {
        p.add(Theme.label(name, Theme.BOLD, Theme.TEXT), cell(0, row));
        p.add(Theme.label(lost, Theme.BASE, Theme.TEXT), cell(1, row));
        p.add(Theme.label(found, Theme.BASE, Theme.TEXT), cell(2, row));
        boolean ok = points > 0;
        p.add(Theme.label(ok ? "✓ да" : "× нет", Theme.BOLD, ok ? Theme.MINT : Theme.MUTED), cell(3, row));
        p.add(Theme.label("+" + points + " из " + max, Theme.BOLD, ok ? Theme.MINT : Theme.MUTED), cell(4, row));
    }

    private static GridBagConstraints cell(int x, int y) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = x == 2 ? 1 : 0.3;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 0, 3, 16);
        return c;
    }
}
