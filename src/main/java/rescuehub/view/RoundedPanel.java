package rescuehub.view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Панель-карточка со скруглёнными углами, тонкой рамкой и (по желанию) градиентной заливкой. */
public class RoundedPanel extends JPanel {

    private final int arc;
    private Color gradientEnd;
    private Color borderColor = Theme.BORDER;

    public RoundedPanel(LayoutManager layout) {
        this(layout, 20);
    }

    public RoundedPanel(LayoutManager layout, int arc) {
        super(layout == null ? new FlowLayout() : layout);
        this.arc = arc;
        setOpaque(false);
        setBackground(Theme.SURFACE);
    }

    /** Заливка градиентом от фона панели (левый верх) к указанному цвету (правый низ). */
    public RoundedPanel gradientTo(Color end) {
        this.gradientEnd = end;
        repaint();
        return this;
    }

    public RoundedPanel borderColor(Color color) {
        this.borderColor = color;
        repaint();
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        g2.setPaint(gradientEnd == null ? getBackground()
                : new GradientPaint(0, 0, getBackground(), w, h, gradientEnd));
        g2.fillRoundRect(0, 0, w, h, arc, arc);
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, w, h, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
