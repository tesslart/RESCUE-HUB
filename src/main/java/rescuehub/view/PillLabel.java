package rescuehub.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Метка-«пилюля» (значок статуса): скруглённый полупрозрачный фон, цветной текст со значком. */
public class PillLabel extends JLabel {

    public PillLabel() {
        setOpaque(false);
        setFont(Theme.CAPTION.deriveFont(12f));
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }

    public void setStatus(Enum<?> status) {
        java.awt.Color[] colors = Theme.statusColors(status);
        setText(Theme.statusText(status));
        setBackground(colors[0]);
        setForeground(colors[1]);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }
}
