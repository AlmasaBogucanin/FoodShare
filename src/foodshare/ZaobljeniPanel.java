package foodshare;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class ZaobljeniPanel extends JPanel {

    private final int arc;

    public ZaobljeniPanel(LayoutManager layout) {
        this(layout, 16);
    }

    public ZaobljeniPanel(LayoutManager layout, int arc) {
        super(layout);
        this.arc = arc;
        setOpaque(false);
        setBackground(Boje.KARTICA);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int sirina = getWidth() - 1;
            int visina = getHeight() - 1;

            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, sirina, visina, arc, arc);

            g2.setColor(Boje.BORDER);
            g2.drawRoundRect(0, 0, sirina, visina, arc, arc);
        } finally {
            g2.dispose();
        }

        super.paintComponent(g);
    }
}
