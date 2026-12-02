package rescuehub.view;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import rescuehub.model.MatchStatus;
import rescuehub.model.ReportStatus;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.util.Map;

/**
 * Оформление приложения: тёмно-синий фон, светлый текст, фиолетовый акцент и мятный второй цвет.
 * Тёмная тема — по умолчанию; светлая включается параметром {@code -Drescuehub.theme=light}.
 * Все цвета и шрифты собраны здесь — экраны используют только эти константы.
 */
public final class Theme {

    public static final boolean DARK = !"light".equalsIgnoreCase(System.getProperty("rescuehub.theme", "dark"));

    static {
        FlatInterFont.install();   // шрифт регистрируется до создания констант Font ниже
    }

    public static final Color BACKGROUND = DARK ? new Color(0x0E1128) : new Color(0xF4F5FB);
    public static final Color SURFACE = DARK ? new Color(0x171B3A) : Color.WHITE;
    public static final Color SURFACE_2 = DARK ? new Color(0x1F2448) : new Color(0xEEF0F8);
    public static final Color BORDER = DARK ? new Color(0x2B3163) : new Color(0xDDE0EE);
    public static final Color TEXT = DARK ? new Color(0xF1F2FF) : new Color(0x171A35);
    public static final Color MUTED = DARK ? new Color(0x9BA1C9) : new Color(0x5F6588);
    public static final Color ACCENT = DARK ? new Color(0x8B7CF6) : new Color(0x6C5CE7);
    public static final Color ACCENT_HOVER = DARK ? new Color(0x9D90F8) : new Color(0x7D6EF0);
    public static final Color ACCENT_PRESSED = DARK ? new Color(0x7564E8) : new Color(0x5A4AD6);
    public static final Color MINT = DARK ? new Color(0x5EE6B5) : new Color(0x0FA57A);
    public static final Color ERROR = DARK ? new Color(0xFF7A8A) : new Color(0xC92A3C);
    public static final Color WARNING = DARK ? new Color(0xFFC861) : new Color(0x9A6700);
    public static final Color SELECTION = DARK ? new Color(0x2D2A63) : new Color(0xE4E0FD);
    /** Градиент «главной» карточки (как блок «событий на неделе» в образце). */
    public static final Color HERO_START = DARK ? new Color(0x2E2A6E) : new Color(0xE9E6FF);
    public static final Color HERO_END = DARK ? new Color(0x1C1F48) : new Color(0xF6F5FF);

    public static final Font BASE = new Font(FlatInterFont.FAMILY, Font.PLAIN, 13);
    public static final Font SMALL = BASE.deriveFont(12f);
    public static final Font BOLD = new Font(FlatInterFont.FAMILY_SEMIBOLD, Font.PLAIN, 13);
    public static final Font CAPTION = new Font(FlatInterFont.FAMILY_SEMIBOLD, Font.PLAIN, 11);
    public static final Font H2 = new Font(FlatInterFont.FAMILY, Font.BOLD, 18);
    public static final Font H1 = new Font(FlatInterFont.FAMILY, Font.BOLD, 22);
    public static final Font HERO = new Font(FlatInterFont.FAMILY, Font.BOLD, 40);
    public static final Font NUMBER = new Font(FlatInterFont.FAMILY, Font.BOLD, 36);

    private Theme() {
    }

    public static void install() {
        FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
        FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);
        FlatLaf.setGlobalExtraDefaults(Map.of(
                "@background", hex(BACKGROUND),
                "@foreground", hex(TEXT),
                "@accentColor", hex(ACCENT),
                "@selectionBackground", hex(SELECTION),
                "@selectionForeground", hex(TEXT),
                "@disabledForeground", hex(MUTED)));
        if (DARK) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }

        Object[] defaults = {
                "defaultFont", BASE,
                "Panel.background", BACKGROUND,
                "Label.foreground", TEXT,
                "Component.arc", 14,
                "Button.arc", 999,
                "TextComponent.arc", 14,
                "CheckBox.arc", 6,
                "ProgressBar.arc", 999,
                "Component.focusWidth", 1,
                "Component.innerFocusWidth", 0,
                "Component.borderColor", BORDER,
                "Component.focusedBorderColor", ACCENT,
                "Component.focusColor", new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 90),
                "TextField.background", SURFACE_2,
                "FormattedTextField.background", SURFACE_2,
                "TextArea.background", SURFACE_2,
                "ComboBox.background", SURFACE_2,
                "ComboBox.buttonBackground", SURFACE_2,
                "ComboBox.buttonEditableBackground", SURFACE_2,
                "ComboBox.popupBackground", SURFACE,
                "ComboBox.selectionBackground", SELECTION,
                "List.background", SURFACE,
                "TextComponent.placeholderForeground", MUTED,
                "TextField.placeholderForeground", MUTED,
                "Table.background", SURFACE,
                "Table.foreground", TEXT,
                "Table.gridColor", BORDER,
                "Table.selectionBackground", SELECTION,
                "Table.selectionForeground", TEXT,
                "Table.selectionInactiveBackground", SELECTION,
                "Table.selectionInactiveForeground", TEXT,
                "Table.cellFocusColor", ACCENT,
                "Table.showHorizontalLines", true,
                "Table.showVerticalLines", false,
                "Table.intercellSpacing", new java.awt.Dimension(0, 1),
                "TableHeader.background", SURFACE_2,
                "TableHeader.foreground", MUTED,
                "TableHeader.font", CAPTION,
                "TableHeader.height", 32,
                "TableHeader.separatorColor", SURFACE_2,
                "TableHeader.bottomSeparatorColor", BORDER,
                "ScrollPane.background", SURFACE,
                "Viewport.background", SURFACE,
                "ScrollBar.width", 10,
                "ScrollBar.thumbArc", 999,
                "ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2),
                "ScrollBar.track", SURFACE,
                "ScrollBar.thumb", BORDER,
                "TabbedPane.background", BACKGROUND,
                "TabbedPane.foreground", MUTED,
                "TabbedPane.selectedForeground", TEXT,
                "TabbedPane.underlineColor", MINT,
                "TabbedPane.inactiveUnderlineColor", MINT,
                "TabbedPane.hoverColor", SURFACE,
                "TabbedPane.focusColor", BACKGROUND,
                "TabbedPane.contentAreaColor", BORDER,
                "TabbedPane.tabHeight", 38,
                "TabbedPane.tabSeparatorsFullHeight", false,
                "TabbedPane.font", BOLD,
                "SplitPane.background", BACKGROUND,
                "SplitPaneDivider.draggingColor", ACCENT,
                "SplitPane.dividerSize", 8,
                "OptionPane.background", SURFACE,
                "OptionPane.messageForeground", TEXT,
                "ToolTip.background", SURFACE_2,
                "ToolTip.foreground", TEXT,
                "ProgressBar.foreground", ACCENT,
                "ProgressBar.background", SURFACE_2,
                "Separator.foreground", BORDER,
        };
        for (int i = 0; i < defaults.length; i += 2) {
            UIManager.put(defaults[i], defaults[i + 1]);
        }
    }

    // ---------- Кнопки ----------

    /** Основная кнопка-«пилюля» с фиолетовым акцентом. */
    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        style(b, "arc: 999; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0; margin: 8,18,8,18;"
                + "background: " + hex(ACCENT) + "; foreground: #FFFFFF;"
                + "hoverBackground: " + hex(ACCENT_HOVER) + "; pressedBackground: " + hex(ACCENT_PRESSED) + ";"
                + "disabledBackground: " + hex(SURFACE_2) + "; disabledText: " + hex(MUTED) + ";"
                + "font: $semibold.font");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Второстепенная кнопка: тёмная «пилюля» с тонкой рамкой. */
    public static JButton secondaryButton(String text) {
        JButton b = new JButton(text);
        style(b, "arc: 999; borderWidth: 1; focusWidth: 0; innerFocusWidth: 0; margin: 7,16,7,16;"
                + "background: " + hex(SURFACE) + "; foreground: " + hex(TEXT) + ";"
                + "borderColor: " + hex(BORDER) + "; hoverBorderColor: " + hex(ACCENT) + ";"
                + "hoverBackground: " + hex(SURFACE_2) + "; pressedBackground: " + hex(SELECTION) + ";"
                + "font: $semibold.font");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Фильтр-«чип» (как категории «Музыка», «Спорт» в образце). */
    public static JToggleButton chip(String text) {
        JToggleButton b = new JToggleButton(text);
        style(b, "arc: 999; borderWidth: 1; focusWidth: 0; innerFocusWidth: 0; margin: 6,16,6,16;"
                + "background: " + hex(SURFACE) + "; foreground: " + hex(TEXT) + ";"
                + "borderColor: " + hex(BORDER) + "; hoverBackground: " + hex(SURFACE_2) + ";"
                + "selectedBackground: " + hex(ACCENT) + "; selectedForeground: #FFFFFF;"
                + "font: $semibold.font");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Пункт навигации в шапке: выбранный подсвечивается тёмной «пилюлей». */
    public static JToggleButton navButton(String text) {
        JToggleButton b = new JToggleButton(text);
        style(b, "arc: 999; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0; margin: 9,18,9,18;"
                + "background: " + hex(BACKGROUND) + "; foreground: " + hex(MUTED) + ";"
                + "hoverBackground: " + hex(SURFACE) + "; selectedBackground: " + hex(SURFACE_2) + ";"
                + "selectedForeground: " + hex(TEXT) + ";"
                + "font: $semibold.font");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static void style(JComponent c, String flatStyle) {
        c.putClientProperty(FlatClientProperties.STYLE, flatStyle);
    }

    // ---------- Карточки и подписи ----------

    public static Border cardBorder() {
        return BorderFactory.createEmptyBorder(16, 18, 16, 18);
    }

    /** Карточка: скруглённый фон SURFACE с тонкой рамкой (для RoundedPanel) и внутренние отступы. */
    public static JComponent card(JComponent c) {
        c.setBackground(SURFACE);
        c.setBorder(cardBorder());
        if (!(c instanceof RoundedPanel)) {
            c.setOpaque(true);
        }
        return c;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Заголовок раздела: крупное название и пояснение серым. */
    public static JComponent sectionHeader(String title, String subtitle) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(label(title, H1.deriveFont(26f), TEXT), java.awt.BorderLayout.NORTH);
        p.add(label(subtitle, BASE.deriveFont(14f), MUTED), java.awt.BorderLayout.CENTER);
        return p;
    }

    /** Подпись раздела заглавными буквами, как «1 СОБЫТИЕ» в образце. */
    public static JLabel caption(String text) {
        return label(text.toUpperCase(), CAPTION, MUTED);
    }

    public static String hex(Color c) {
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    // ---------- Статусы ----------

    /** Основной цвет статуса. Статусы различаются и цветом, и подписью со значком. */
    public static Color statusColor(Enum<?> status) {
        if (status == ReportStatus.OPEN || status == MatchStatus.CONFIRMED) {
            return MINT;
        }
        if (status == MatchStatus.PENDING) {
            return WARNING;
        }
        if (status == ReportStatus.RESOLVED) {
            return ACCENT;
        }
        if (status == MatchStatus.REJECTED) {
            return ERROR;
        }
        return MUTED;
    }

    /** Цвета статуса: [фон, текст]. Фон — полупрозрачный оттенок основного цвета. */
    public static Color[] statusColors(Enum<?> status) {
        Color c = statusColor(status);
        return new Color[]{new Color(c.getRed(), c.getGreen(), c.getBlue(), DARK ? 40 : 32), c};
    }

    /** Значок перед подписью статуса — дополнительное отличие помимо цвета. */
    public static String statusText(Enum<?> status) {
        String symbol;
        if (status == ReportStatus.OPEN) {
            symbol = "●";
        } else if (status == MatchStatus.PENDING) {
            symbol = "○";
        } else if (status == ReportStatus.RESOLVED || status == MatchStatus.CONFIRMED) {
            symbol = "✓";
        } else if (status == MatchStatus.REJECTED) {
            symbol = "×";
        } else {
            symbol = "■";
        }
        return symbol + " " + status;
    }

    public static PillLabel statusBadge(Enum<?> status) {
        PillLabel badge = new PillLabel();
        badge.setStatus(status);
        return badge;
    }
}
