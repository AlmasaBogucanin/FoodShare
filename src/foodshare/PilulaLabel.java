package foodshare;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;

public class PilulaLabel extends JLabel {

    private Color pozadina = Boje.SIVA_BG;

    public PilulaLabel() {
        setOpaque(false);
        setFont(UI.font(Font.BOLD, 12));
        setBorder(new EmptyBorder(4, 10, 4, 10));
        setHorizontalAlignment(CENTER);
        setForeground(Boje.SIVA_TX);
    }

    public void postavi(String tekst, Color novaPozadina, Color novaBojaTeksta) {
        setText(tekst);
        this.pozadina = novaPozadina;
        setForeground(novaBojaTeksta);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(pozadina);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
