package foodshare;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.function.Function;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;

public class BedzRenderer extends JLabel implements TableCellRenderer {

    public record Bedz(String tekst, Color pozadina, Color tekstBoja) {
    }

    private final Function<Object, Bedz> mapiranje;
    private Color bojaPilule;

    public BedzRenderer(Function<Object, Bedz> mapiranje) {
        this.mapiranje = mapiranje;
        setOpaque(true);
        setFont(UI.font(Font.BOLD, 12));
        setBorder(new EmptyBorder(0, 12, 0, 12));
    }

    protected Color bojaPozadine(JTable tabela, boolean selektovano, int red) {
        return selektovano ? tabela.getSelectionBackground() : Boje.KARTICA;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setBackground(bojaPozadine(table, isSelected, row));

        Bedz bedz = mapiranje.apply(value);
        if (bedz == null || bedz.tekst() == null || bedz.tekst().isBlank()) {
            setText("");
            bojaPilule = null;
            setForeground(Boje.TEKST_SLAB);
        } else {
            setText(bedz.tekst());
            bojaPilule = bedz.pozadina();
            setForeground(bedz.tekstBoja());
        }
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());

            String tekst = getText();
            if (tekst == null || tekst.isEmpty()) {
                return;
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int paddingX = 10;
            int paddingY = 4;
            int sirinaPilule = fm.stringWidth(tekst) + paddingX * 2;
            int visinaPilule = Math.min(getHeight() - 8, fm.getHeight() + paddingY * 2);
            int x = getInsets().left;
            int y = (getHeight() - visinaPilule) / 2;

            if (bojaPilule != null) {
                g2.setColor(bojaPilule);
                g2.fillRoundRect(x, y, sirinaPilule, visinaPilule,
                        visinaPilule, visinaPilule);
            }

            g2.setColor(getForeground());
            int tekstY = y + (visinaPilule - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(tekst, x + paddingX, tekstY);
        } finally {
            g2.dispose();
        }
    }
}
