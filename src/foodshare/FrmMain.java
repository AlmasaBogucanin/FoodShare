package foodshare;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.accessibility.Accessible;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.TabbedPaneUI;

public class FrmMain extends javax.swing.JFrame {

    private static final String REZERVA_ZA_X = "    ";
    private static final int SIRINA_X = 20;

    private Timer satTimer;
    private TabbedPaneSaX xUI;
    private final Map<Component, TabInfo> taboviInfo = new LinkedHashMap<>();

    private record TabInfo(String naslov, Icon ikona, String tooltip, int redosled) {
    }

    public FrmMain() {
        initComponents();
        setLocationRelativeTo(null);
        instalirajX();
        zapamtiTabove();
        postaviKorisnika();
        pokreniSat();
        poveziNavigaciju();
        omoguciZatvaranjeTabova();
        primeniUloge();
        tabovi.addChangeListener(e -> osveziAktivniTab());
        btnOdjava.addActionListener(e -> odjaviSe());
        SwingUtilities.invokeLater(this::osveziAktivniTab);
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        lblNaziv = new javax.swing.JLabel();
        lblUloga = new javax.swing.JLabel();
        lblSat = new javax.swing.JLabel();
        btnOdjava = new javax.swing.JButton();
        tabovi = new javax.swing.JTabbedPane();
        pnlPocetna = new foodshare.PnlPocetna();
        pnlPonude = new foodshare.PnlPonude();
        pnlZahtevi = new foodshare.PnlZahtevi();
        pnlKorisnici = new foodshare.PnlKorisnici();
        pnlIstorija = new foodshare.PnlIstorija();
        pnlKategorije = new foodshare.PnlKategorije();
        pnlNavigacija = new javax.swing.JPanel();
        btnNavPocetna = new javax.swing.JButton();
        btnNavPonude = new javax.swing.JButton();
        btnNavZahtevi = new javax.swing.JButton();
        btnNavKorisnici = new javax.swing.JButton();
        btnNavIstorija = new javax.swing.JButton();
        btnNavKategorije = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(800, 500));

        lblNaziv.setFont(new java.awt.Font("Segoe UI", 0, 18));
        lblNaziv.setText("FOODSHARE");

        lblUloga.setFont(new java.awt.Font("Segoe UI", 0, 14));

        lblSat.setFont(new java.awt.Font("Segoe UI", 0, 14));
        lblSat.setText("?");

        btnOdjava.setText("Odjavi se");

        tabovi.setName("pnlPocetna");

        tabovi.addTab("Početna", pnlPocetna);

        pnlPonude.setName("PnlPonude");

        tabovi.addTab("Ponude", pnlPonude);

        pnlZahtevi.setName("pnlZahtevi");

        tabovi.addTab("Zahtevi", pnlZahtevi);

        pnlKorisnici.setName("pnlKorisnici");

        tabovi.addTab("Korisnici", pnlKorisnici);

        pnlIstorija.setName("pnlIstorija");

        tabovi.addTab("Istorija", pnlIstorija);

        pnlKategorije.setName("pnlKategorije");

        tabovi.addTab("Kategorije", pnlKategorije);

        pnlNavigacija.setLayout(new java.awt.GridLayout(8, 0, 1, 8));

        btnNavPocetna.setText("Početna");
        pnlNavigacija.add(btnNavPocetna);

        btnNavPonude.setText("Ponude");
        pnlNavigacija.add(btnNavPonude);

        btnNavZahtevi.setText("Zahtevi");
        pnlNavigacija.add(btnNavZahtevi);

        btnNavKorisnici.setText("Korisnici");
        pnlNavigacija.add(btnNavKorisnici);

        btnNavIstorija.setText("Istorija");
        pnlNavigacija.add(btnNavIstorija);

        btnNavKategorije.setText("Kategorije");
        pnlNavigacija.add(btnNavKategorije);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlNavigacija, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblNaziv, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblUloga, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(118, 118, 118)
                        .addComponent(lblSat, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(76, 76, 76)
                        .addComponent(btnOdjava))
                    .addComponent(tabovi, javax.swing.GroupLayout.PREFERRED_SIZE, 748, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(157, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblUloga))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblSat, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnOdjava))))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlNavigacija, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(tabovi, javax.swing.GroupLayout.PREFERRED_SIZE, 371, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(87, Short.MAX_VALUE))
        );

        pack();
    }//GEN-END:initComponents

    private void instalirajX() {
        xUI = new TabbedPaneSaX(tabovi.getUI());
        tabovi.setUI(xUI);
    }

    private void zapamtiTabove() {
        for (int i = 0; i < tabovi.getTabCount(); i++) {
            Component panel = tabovi.getComponentAt(i);
            String naslov = tabovi.getTitleAt(i);
            Icon ikona = tabovi.getIconAt(i);
            String tooltip = tabovi.getToolTipTextAt(i);

            taboviInfo.put(panel, new TabInfo(naslov, ikona, tooltip, i));
            tabovi.setTitleAt(i, naslov + REZERVA_ZA_X);
        }
    }

    private void omoguciZatvaranjeTabova() {
        tabovi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                if (jeNaX(e.getX(), e.getY())) {
                    zatvoriTab(tabovi.indexAtLocation(e.getX(), e.getY()));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                tabovi.setCursor(Cursor.getDefaultCursor());
                if (xUI != null) {
                    xUI.postaviHover(-1, false);
                }
            }
        });

        tabovi.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean naX = jeNaX(e.getX(), e.getY());
                if (xUI != null) {
                    xUI.postaviHover(naX ? tabovi.indexAtLocation(e.getX(), e.getY()) : -1, naX);
                }
                tabovi.setCursor(Cursor.getPredefinedCursor(
                        naX ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private boolean jeNaX(int x, int y) {
        int indeks = tabovi.indexAtLocation(x, y);
        if (indeks < 0) {
            return false;
        }

        Rectangle granice = tabovi.getBoundsAt(indeks);
        return granice != null && x >= granice.x + granice.width - SIRINA_X;
    }

    private void zatvoriTab(int indeks) {
        if (indeks < 0 || indeks >= tabovi.getTabCount()) {
            return;
        }

        if (xUI != null) {
            xUI.postaviHover(-1, false);
        }
        tabovi.removeTabAt(indeks);
    }

    private int otvoriTab(Component panel) {
        TabInfo info = taboviInfo.get(panel);
        if (info == null) {
            return -1;
        }

        int indeks = 0;
        for (int i = 0; i < tabovi.getTabCount(); i++) {
            TabInfo postojeci = taboviInfo.get(tabovi.getComponentAt(i));
            if (postojeci != null && postojeci.redosled() < info.redosled()) {
                indeks++;
            }
        }

        tabovi.insertTab(info.naslov() + REZERVA_ZA_X, info.ikona(), panel, info.tooltip(), indeks);
        return indeks;
    }

    private void postaviKorisnika() {
        String naziv = Sesija.getNaziv();
        if (naziv == null || naziv.isBlank()) {
            naziv = "FoodShare";
        }

        lblNaziv.setText(naziv);
        lblNaziv.setToolTipText(naziv);
        lblUloga.setText(tekstUloge());
        lblUloga.setToolTipText(lblUloga.getText());
        setTitle("FoodShare - " + naziv);
    }

    private String tekstUloge() {
        if (Sesija.jeAdmin()) {
            return "Administrator";
        }
        if (Sesija.jeDonator() && Sesija.jePrimalac()) {
            return "Donator i primalac";
        }
        if (Sesija.jeDonator()) {
            return "Donator";
        }
        if (Sesija.jePrimalac()) {
            return "Primalac";
        }
        return "Korisnik";
    }

    private void pokreniSat() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss");
        satTimer = new Timer(1000, e -> lblSat.setText(LocalTime.now().format(format)));
        satTimer.setInitialDelay(0);
        satTimer.start();
    }

    private void poveziNavigaciju() {
        btnNavPocetna.addActionListener(e -> prikaziTab(pnlPocetna));
        btnNavPonude.addActionListener(e -> prikaziTab(pnlPonude));
        btnNavZahtevi.addActionListener(e -> prikaziTab(pnlZahtevi));
        btnNavKorisnici.addActionListener(e -> prikaziTab(pnlKorisnici));
        btnNavIstorija.addActionListener(e -> prikaziTab(pnlIstorija));
        btnNavKategorije.addActionListener(e -> prikaziTab(pnlKategorije));
    }

    private void prikaziTab(Component panel) {
        int indeks = tabovi.indexOfComponent(panel);
        if (indeks < 0) {
            indeks = otvoriTab(panel);
        }

        if (indeks < 0) {
            return;
        }

        if (tabovi.getSelectedIndex() == indeks) {
            osvezi(panel);
        } else {
            tabovi.setSelectedIndex(indeks);
        }
    }

    private void osveziAktivniTab() {
        osvezi(tabovi.getSelectedComponent());
    }

    private void osvezi(Component panel) {
        if (panel instanceof Refresh refresh) {
            refresh.refresh();
        }
    }

    private void primeniUloge() {
        if (!Sesija.jeAdmin()) {
            ukloniModul(pnlKorisnici);
            ukloniModul(pnlKategorije);
            ukloniNavigaciju(btnNavKorisnici);
            ukloniNavigaciju(btnNavKategorije);
        }

        if (!Sesija.jeAdmin() && !Sesija.jeDonator() && !Sesija.jePrimalac()) {
            ukloniModul(pnlPonude);
            ukloniModul(pnlZahtevi);
            ukloniNavigaciju(btnNavPonude);
            ukloniNavigaciju(btnNavZahtevi);
        }

        zatvoriSveOsim(pnlPocetna);
        prikaziTab(pnlPocetna);
    }

    private void ukloniModul(Component panel) {
        ukloniTab(panel);
        taboviInfo.remove(panel);
    }

    private void ukloniTab(Component panel) {
        int indeks = tabovi.indexOfComponent(panel);
        if (indeks >= 0) {
            tabovi.removeTabAt(indeks);
        }
    }

    private void zatvoriSveOsim(Component zadrzati) {
        for (int i = tabovi.getTabCount() - 1; i >= 0; i--) {
            if (tabovi.getComponentAt(i) != zadrzati) {
                tabovi.removeTabAt(i);
            }
        }
    }

    private void ukloniNavigaciju(JButton dugme) {
        pnlNavigacija.remove(dugme);
        pnlNavigacija.revalidate();
        pnlNavigacija.repaint();
    }

    private void odjaviSe() {
        int odgovor = JOptionPane.showConfirmDialog(this,
                "Da li želiš da se odjaviš?",
                "Odjava", JOptionPane.YES_NO_OPTION);
        if (odgovor != JOptionPane.YES_OPTION) {
            return;
        }

        if (satTimer != null) {
            satTimer.stop();
        }
        Sesija.odjavi();
        dispose();
        new LoginFrm().setVisible(true);
    }

    private static final class TabbedPaneSaX extends TabbedPaneUI {

        private final TabbedPaneUI delegate;
        private JTabbedPane tabPane;
        private int hoverTab = -1;
        private boolean hoverX;

        TabbedPaneSaX(TabbedPaneUI delegate) {
            this.delegate = delegate;
        }

        @Override
        public void installUI(JComponent c) {
            delegate.installUI(c);
            if (c instanceof JTabbedPane pane) {
                tabPane = pane;
            }
        }

        @Override
        public void uninstallUI(JComponent c) {
            delegate.uninstallUI(c);
            tabPane = null;
        }

        void postaviHover(int tab, boolean naX) {
            if (hoverTab == tab && hoverX == naX) {
                return;
            }
            hoverTab = tab;
            hoverX = naX;
            if (tabPane != null) {
                tabPane.repaint();
            }
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            delegate.paint(g, c);
            if (c instanceof JTabbedPane tabovi) {
                nacrtajX(g, tabovi);
            }
        }

        @Override
        public void update(Graphics g, JComponent c) {
            paint(g, c);
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return delegate.getPreferredSize(c);
        }

        @Override
        public Dimension getMinimumSize(JComponent c) {
            return delegate.getMinimumSize(c);
        }

        @Override
        public Dimension getMaximumSize(JComponent c) {
            return delegate.getMaximumSize(c);
        }

        @Override
        public boolean contains(JComponent c, int x, int y) {
            return delegate.contains(c, x, y);
        }

        @Override
        public int getBaseline(JComponent c, int width, int height) {
            return delegate.getBaseline(c, width, height);
        }

        @Override
        public Component.BaselineResizeBehavior getBaselineResizeBehavior(JComponent c) {
            return delegate.getBaselineResizeBehavior(c);
        }

        @Override
        public int getAccessibleChildrenCount(JComponent c) {
            return delegate.getAccessibleChildrenCount(c);
        }

        @Override
        public Accessible getAccessibleChild(JComponent c, int i) {
            return delegate.getAccessibleChild(c, i);
        }

        @Override
        public int tabForCoordinate(JTabbedPane pane, int x, int y) {
            return delegate.tabForCoordinate(pane, x, y);
        }

        @Override
        public Rectangle getTabBounds(JTabbedPane pane, int index) {
            return delegate.getTabBounds(pane, index);
        }

        @Override
        public int getTabRunCount(JTabbedPane pane) {
            return delegate.getTabRunCount(pane);
        }

        private void nacrtajX(Graphics g, JTabbedPane tabovi) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(1.4f));

                for (int i = 0; i < tabovi.getTabCount(); i++) {
                    Rectangle r = delegate.getTabBounds(tabovi, i);
                    if (r == null || r.width <= 0 || r.height <= 0) {
                        continue;
                    }

                    int velicina = 10;
                    int x = r.x + r.width - 16;
                    int y = r.y + (r.height - velicina) / 2;
                    boolean naX = i == hoverTab && hoverX;

                    g2.setStroke(new BasicStroke(naX ? 1.9f : 1.4f));
                    if (naX) {
                        g2.setColor(new Color(200, 40, 40));
                    } else if (i == tabovi.getSelectedIndex()) {
                        g2.setColor(new Color(70, 70, 70));
                    } else {
                        g2.setColor(new Color(130, 130, 130));
                    }
                    g2.drawLine(x, y, x + velicina, y + velicina);
                    g2.drawLine(x + velicina, y, x, y + velicina);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    public static void main(String args[]) {

        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmMain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmMain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmMain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmMain.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmMain().setVisible(true);
            }
        });
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnNavIstorija;
    private javax.swing.JButton btnNavKategorije;
    private javax.swing.JButton btnNavKorisnici;
    private javax.swing.JButton btnNavPocetna;
    private javax.swing.JButton btnNavPonude;
    private javax.swing.JButton btnNavZahtevi;
    private javax.swing.JButton btnOdjava;
    private javax.swing.JLabel lblNaziv;
    private javax.swing.JLabel lblSat;
    private javax.swing.JLabel lblUloga;
    private foodshare.PnlIstorija pnlIstorija;
    private foodshare.PnlKategorije pnlKategorije;
    private foodshare.PnlKorisnici pnlKorisnici;
    private javax.swing.JPanel pnlNavigacija;
    private foodshare.PnlPocetna pnlPocetna;
    private foodshare.PnlPonude pnlPonude;
    private foodshare.PnlZahtevi pnlZahtevi;
    private javax.swing.JTabbedPane tabovi;
    //GEN-END:variables
}
