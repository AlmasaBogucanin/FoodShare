package foodshare;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public final class UI {

    public static final String STIL_PRIMARNO = "arc: 12; background: #1F9D6B; foreground: #FFFFFF; "
            + "borderWidth: 0; focusedBackground: #1F9D6B; hoverBackground: #25B27A; "
            + "pressedBackground: #17855A; disabledBackground: #B9DFD0; disabledText: #F4FBF8;";

    public static final String STIL_SEKUNDARNO = "arc: 12; background: #FFFFFF; foreground: #1F2937; "
            + "borderWidth: 1; borderColor: #E5E7EB; focusedBackground: #FFFFFF; "
            + "hoverBackground: #F9FAFB; pressedBackground: #F3F4F6; "
            + "disabledBackground: #F9FAFB; disabledText: #9CA3AF;";

    public static final String STIL_OPASNO = "arc: 12; background: #FEE2E2; foreground: #B91C1C; "
            + "borderWidth: 0; focusedBackground: #FEE2E2; hoverBackground: #FECACA; "
            + "pressedBackground: #FCA5A5; disabledBackground: #F3F4F6; disabledText: #9CA3AF;";

    public static final String STIL_UPOZORENJE = "arc: 12; background: #FFEDD5; foreground: #B45309; "
            + "borderWidth: 0; focusedBackground: #FFEDD5; hoverBackground: #FED7AA; "
            + "pressedBackground: #FDBA74; disabledBackground: #F3F4F6; disabledText: #9CA3AF;";

    private UI() {
    }

    public static Font font(int stil, int velicina) {
        return new Font("Segoe UI", stil, velicina);
    }

    public static EmptyBorder padding(int gore, int levo, int dole, int desno) {
        return new EmptyBorder(gore, levo, dole, desno);
    }

    public static JButton dugme(String tekst, String stil) {
        JButton dugme = new JButton(tekst);
        stilDugme(dugme, stil);
        return dugme;
    }

    public static void stilDugme(JButton dugme, String stil) {
        dugme.putClientProperty("FlatLaf.style", stil);
        dugme.setFont(font(Font.PLAIN, 13));
        dugme.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dugme.setFocusPainted(false);
        dugme.setMargin(new Insets(8, 14, 8, 14));
    }

    public static void visinaDugmeta(JButton dugme, int visina) {
        Dimension pref = dugme.getPreferredSize();
        dugme.setPreferredSize(new Dimension(pref.width, visina));
    }

    public static void stilKartica(JPanel panel) {
        panel.setBackground(Boje.KARTICA);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Boje.BORDER, 1, true),
                new EmptyBorder(12, 16, 10, 16)));
    }

    public static void stilTabela(JTable tabela) {
        tabela.setRowHeight(42);
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.setGridColor(Boje.LINIJA_TABELE);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setSelectionBackground(Boje.SELEKCIJA);
        tabela.setSelectionForeground(Boje.TEKST);
        tabela.setFillsViewportHeight(true);
        tabela.setBackground(Boje.KARTICA);
        tabela.setFont(font(Font.PLAIN, 13));
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getTableHeader().setFont(font(Font.BOLD, 12));
        tabela.getTableHeader().setForeground(Boje.TEKST_SLAB);
        tabela.setDefaultRenderer(Object.class, celija());
    }

    public static JScrollPane stilSkrol(JScrollPane skrol) {
        skrol.setBorder(BorderFactory.createEmptyBorder());
        skrol.setViewportBorder(null);
        skrol.setBackground(Boje.KARTICA);
        skrol.getViewport().setBackground(Boje.KARTICA);
        skrol.getVerticalScrollBar().setUnitIncrement(16);
        return skrol;
    }

    public static DefaultTableCellRenderer celija() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component komponenta = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                setFont(table.getFont());

                if (!isSelected) {
                    setBackground(Boje.KARTICA);
                    setForeground(Boje.TEKST);
                }
                return komponenta;
            }
        };
        renderer.setOpaque(true);
        return renderer;
    }
}
