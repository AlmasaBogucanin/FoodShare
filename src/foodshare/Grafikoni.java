package foodshare;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import javax.swing.JPanel;

public final class Grafikoni {

    private static final Color GRID = new Color(0xE5E7EB);
    private static final Color NARANDZASTA = new Color(0xF97316);
    private static final Color[] PALETA = {
        new Color(0x1F9D6B), new Color(0xF97316), new Color(0x0EA5E9),
        new Color(0xEAB308), new Color(0x9CA3AF), new Color(0x8B5CF6)
    };

    private Grafikoni() {
    }

    public static String formatBroj(double vrednost) {
        if (vrednost == Math.rint(vrednost)) {
            return String.format(Locale.ROOT, "%,d", Math.round(vrednost)).replace(',', '.');
        }
        return String.format(Locale.ROOT, "%,.1f", vrednost).replace(',', '.');
    }

    public static class Stupci extends JPanel {

        private String[] oznake = new String[0];
        private double[] vrednosti = new double[0];

        public Stupci() {
            setOpaque(false);
            setPreferredSize(new Dimension(360, 160));
        }

        public void postavi(String[] oznake, double[] vrednosti) {
            this.oznake = oznake == null ? new String[0] : oznake;
            this.vrednosti = vrednosti == null ? new double[0] : vrednosti;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int sirina = getWidth();
                int visina = getHeight();
                int levo = 44;
                int desno = 10;
                int gore = 20;
                int dole = 24;
                int pw = sirina - levo - desno;
                int ph = visina - gore - dole;
                if (pw <= 0 || ph <= 0) {
                    return;
                }

                double maks = 0;
                for (double v : vrednosti) {
                    maks = Math.max(maks, v);
                }
                if (maks <= 0) {
                    maks = 1;
                }
                double korak = maks / 4.0;
                int stepen = (int) Math.pow(10, Math.floor(Math.log10(korak)));
                maks = Math.ceil(korak / stepen) * stepen * 4;

                Font mali = UI.font(Font.PLAIN, 11);
                g2.setFont(mali);
                FontMetrics fm = g2.getFontMetrics();

                for (int i = 0; i <= 4; i++) {
                    int y = gore + ph - (int) Math.round(ph * i / 4.0);
                    g2.setColor(GRID);
                    g2.drawLine(levo, y, levo + pw, y);

                    String oznaka = formatBroj(maks * i / 4.0);
                    g2.setColor(Boje.TEKST_SLAB);
                    g2.drawString(oznaka, levo - 8 - fm.stringWidth(oznaka), y + fm.getAscent() / 2 - 1);
                }

                if (oznake.length == 0 || vrednosti.length == 0) {
                    String poruka = "Nema podataka";
                    g2.setColor(Boje.TEKST_SLAB);
                    g2.drawString(poruka, levo + (pw - fm.stringWidth(poruka)) / 2,
                            gore + ph / 2);
                    return;
                }

                int slot = pw / oznake.length;
                int barW = Math.min(32, Math.max(10, (int) (slot * 0.46)));
                Font bold = UI.font(Font.BOLD, 11);
                for (int i = 0; i < oznake.length && i < vrednosti.length; i++) {
                    int cx = levo + slot * i + slot / 2;
                    int bh = (int) Math.round(ph * Math.max(0, vrednosti[i]) / maks);
                    int y = gore + ph - bh;

                    g2.setColor(i == oznake.length - 1 ? NARANDZASTA : Boje.PRIMARNA);
                    g2.fill(new RoundRectangle2D.Double(cx - barW / 2, y, barW, bh, 8, 8));

                    if (vrednosti[i] > 0) {
                        String v = formatBroj(vrednosti[i]);
                        g2.setFont(bold);
                        g2.setColor(Boje.TEKST);
                        g2.drawString(v, cx - g2.getFontMetrics().stringWidth(v) / 2, y - 5);
                    }

                    g2.setFont(mali);
                    g2.setColor(Boje.TEKST_SLAB);
                    g2.drawString(oznake[i], cx - fm.stringWidth(oznake[i]) / 2,
                            gore + ph + fm.getAscent() + 6);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    public static class Prsten extends JPanel {

        private String[] nazivi = new String[0];
        private double[] vrednosti = new double[0];

        public Prsten() {
            setOpaque(false);
            setPreferredSize(new Dimension(360, 160));
        }

        public void postavi(String[] nazivi, double[] vrednosti) {
            this.nazivi = nazivi == null ? new String[0] : nazivi;
            this.vrednosti = vrednosti == null ? new double[0] : vrednosti;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int sirina = getWidth();
                int visina = getHeight();
                double ukupno = 0;
                for (double v : vrednosti) {
                    ukupno += v;
                }

                if (ukupno <= 0 || nazivi.length == 0) {
                    g2.setFont(UI.font(Font.PLAIN, 12));
                    g2.setColor(Boje.TEKST_SLAB);
                    String poruka = "Nema podataka";
                    g2.drawString(poruka,
                            (sirina - g2.getFontMetrics().stringWidth(poruka)) / 2,
                            visina / 2);
                    return;
                }

                int precnik = Math.min(132, Math.min(visina - 16, sirina / 2 - 24));
                precnik = Math.max(60, precnik);
                int x = 16;
                int y = (visina - precnik) / 2;

                double ugao = 90;
                for (int i = 0; i < nazivi.length && i < vrednosti.length; i++) {
                    double deo = -360.0 * vrednosti[i] / ukupno;
                    g2.setColor(PALETA[i % PALETA.length]);
                    g2.fill(new Arc2D.Double(x, y, precnik, precnik, ugao, deo, Arc2D.PIE));
                    ugao += deo;
                }

                int unutrasnji = (int) (precnik * 0.58);
                g2.setColor(Boje.KARTICA);
                g2.fillOval(x + (precnik - unutrasnji) / 2, y + (precnik - unutrasnji) / 2,
                        unutrasnji, unutrasnji);

                g2.setFont(UI.font(Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                int legendX = x + precnik + 20;
                int redH = 21;
                int legendY = Math.max(8, (visina - nazivi.length * redH) / 2);
                for (int i = 0; i < nazivi.length && i < vrednosti.length; i++) {
                    int cy = legendY + i * redH;
                    g2.setColor(PALETA[i % PALETA.length]);
                    g2.fillOval(legendX, cy + (fm.getHeight() - 9) / 2, 9, 9);

                    int procenat = (int) Math.round(vrednosti[i] * 100.0 / ukupno);
                    String opis = nazivi[i] + " (" + procenat + "%)";
                    int maxSirina = sirina - legendX - 10;
                    if (fm.stringWidth(opis) > maxSirina) {
                        while (opis.length() > 4 && fm.stringWidth(opis) > maxSirina) {
                            opis = opis.substring(0, opis.length() - 2);
                        }
                        opis += "…";
                    }
                    g2.setColor(Boje.TEKST_SLAB);
                    g2.drawString(opis, legendX + 16, cy + fm.getAscent());
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
