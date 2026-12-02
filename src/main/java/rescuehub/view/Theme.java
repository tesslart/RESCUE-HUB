package rescuehub.view;

import rescuehub.model.MatchStatus;
import rescuehub.model.ReportStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** Оформление: спокойный светлый фон, тёмный текст и один акцентный цвет. */
public final class Theme {

    public static final Color BACKGROUND = new Color(0xF4F6F5);
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xD9E0DE);
    public static final Color TEXT = new Color(0x1B2631);
    public static final Color MUTED = new Color(0x5D6B78);
    public static final Color ACCENT = new Color(0x17695F);
    public static final Color ACCENT_LIGHT = new Color(0xE2F0EC);
    public static final Color ERROR = new Color(0xB3261E);
    public static final Color SELECTION = new Color(0xCFE6E0);

    public static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font SMALL = BASE.deriveFont(12f);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);
    public static final Font H1 = BASE.deriveFont(Font.BOLD, 22f);
    public static final Font H2 = BASE.deriveFont(Font.BOLD, 16f);
    public static final Font NUMBER = BASE.deriveFont(Font.BOLD, 34f);

    private Theme() {
    }

    public static void install() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("Viewport.background", SURFACE);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", BACKGROUND);
        UIManager.put("Table.selectionBackground", SELECTION);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        for (String key : new String[]{"Label.font", "Button.font", "ToggleButton.font", "ComboBox.font",
                "TextField.font", "TextArea.font", "Table.font", "TableHeader.font", "TabbedPane.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "CheckBox.font", "ToolTip.font"}) {
            UIManager.put(key, BASE);
        }
        UIManager.put("Label.foreground", TEXT);
    }

    public static JButton primaryButton(String text) {
        JButton b = baseButton(text);
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setFont(BOLD);
        return b;
    }

    public static JButton secondaryButton(String text) {
        JButton b = baseButton(text);
        b.setBackground(SURFACE);
        b.setForeground(ACCENT);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(6, 13, 6, 13)));
        return b;
    }

    private static JButton baseButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(true);
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public static JComponent card(JComponent c) {
        c.setBackground(SURFACE);
        c.setOpaque(true);
        c.setBorder(cardBorder());
        return c;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Цвета статуса: [фон, текст]. Статусы отличаются не только цветом, но и подписью. */
    public static Color[] statusColors(Enum<?> status) {
        if (status == ReportStatus.OPEN || status == MatchStatus.CONFIRMED) {
            return new Color[]{ACCENT_LIGHT, ACCENT};
        }
        if (status == MatchStatus.PENDING) {
            return new Color[]{new Color(0xFFF3D6), new Color(0x6F4D00)};
        }
        if (status == ReportStatus.RESOLVED) {
            return new Color[]{new Color(0xE4EBF5), new Color(0x2B4870)};
        }
        return new Color[]{new Color(0xECEEEF), new Color(0x4F5962)};
    }

    /** Значок перед подписью статуса — дополнительное отличие помимо цвета. */
    public static String statusText(Enum<?> status) {
        String symbol;
        if (status == ReportStatus.OPEN) {
            symbol = "●";
        } else if (status == MatchStatus.PENDING) {
            symbol = "◷";
        } else if (status == ReportStatus.RESOLVED || status == MatchStatus.CONFIRMED) {
            symbol = "✔";
        } else if (status == MatchStatus.REJECTED) {
            symbol = "✖";
        } else {
            symbol = "■";
        }
        return symbol + " " + status;
    }

    public static JLabel statusBadge(Enum<?> status) {
        Color[] colors = statusColors(status);
        JLabel badge = new JLabel(statusText(status));
        badge.setOpaque(true);
        badge.setBackground(colors[0]);
        badge.setForeground(colors[1]);
        badge.setFont(BOLD);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 9, 3, 9));
        return badge;
    }
}
