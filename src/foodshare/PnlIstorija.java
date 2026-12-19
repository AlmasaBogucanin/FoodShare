package foodshare;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PnlIstorija extends javax.swing.JPanel implements Refresh {

    private static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final Color BOJA_NEPROCITANO = new Color(0xFFF9F0);

    private final List<Integer> idsObavestenja = new ArrayList<>();

    private final DefaultTableModel modelObavestenja = new DefaultTableModel(
            new Object[]{"Datum", "Obaveštenje", "Pročitano"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final DefaultTableModel modelAktivnosti = new DefaultTableModel(
            new Object[]{"Datum", "Korisnik", "Akcija", "Opis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JLabel lblNemaObavestenja = new JLabel("Nema obaveštenja");
    private final JLabel lblNemaAktivnosti = new JLabel("Nema aktivnosti");
    private boolean greskaPrikazana;

    public PnlIstorija() {
        initComponents();
        ukrasi();
        pripremiTabele();
        poveziDogadjaje();
    }

    private void ukrasi() {
        setBackground(Boje.POZADINA);
        setBorder(UI.padding(18, 22, 18, 22));
        setPreferredSize(null);
        setMinimumSize(null);
        setMaximumSize(null);

        pnlZaglavlje.setOpaque(false);
        pnlSadrzaj.setOpaque(false);

        lblNaslov.setFont(UI.font(Font.BOLD, 24));
        lblNaslov.setForeground(Boje.TEKST);
        lblPodnaslov.setFont(UI.font(Font.PLAIN, 13));
        lblPodnaslov.setForeground(Boje.TEKST_SLAB);

        UI.stilDugme(btnOsvezi, UI.STIL_SEKUNDARNO);
        UI.visinaDugmeta(btnOsvezi, 34);

        UI.stilKartica(pnlObavestenja);
        UI.stilKartica(pnlAktivnosti);

        lblNaslovObavestenja.setFont(UI.font(Font.BOLD, 15));
        lblNaslovObavestenja.setForeground(Boje.TEKST);
        lblBedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
        lblBedzNeprocitanih.setToolTipText("Nema nepročitanih obaveštenja");

        chkSamoNeprocitana.setFont(UI.font(Font.PLAIN, 12));
        chkSamoNeprocitana.setForeground(Boje.TEKST);
        chkSamoNeprocitana.setOpaque(false);
        chkSamoNeprocitana.setFocusPainted(false);

        UI.stilDugme(btnOznaciProcitano, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnOznaciSveProcitano, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnObrisiObavestenje, UI.STIL_OPASNO);
        UI.visinaDugmeta(btnOznaciProcitano, 30);
        UI.visinaDugmeta(btnOznaciSveProcitano, 30);
        UI.visinaDugmeta(btnObrisiObavestenje, 30);

        lblNaslovAktivnosti.setFont(UI.font(Font.BOLD, 15));
        lblNaslovAktivnosti.setForeground(Boje.TEKST);
        lblInfoAktivnosti.setFont(UI.font(Font.PLAIN, 12));
        lblInfoAktivnosti.setForeground(Boje.TEKST_SLAB);
    }

    private void pripremiTabele() {
        tblObavestenja.setModel(modelObavestenja);
        tblAktivnosti.setModel(modelAktivnosti);

        UI.stilTabela(tblObavestenja);
        tblObavestenja.setRowHeight(40);
        tblObavestenja.setToolTipText("Dvoklik za detalje");
        int[] sirine = {140, 700, 140};
        int[] minSirine = {120, 240, 120};
        for (int i = 0; i < sirine.length; i++) {
            var kolona = tblObavestenja.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirine[i]);
            kolona.setMinWidth(minSirine[i]);
        }

        tblObavestenja.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    int red = tblObavestenja.rowAtPoint(e.getPoint());
                    if (red >= 0) {
                        tblObavestenja.setRowSelectionInterval(red, red);
                        prikaziDetaljeObavestenja(red);
                    }
                }
            }
        });

        tblObavestenja.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component komponenta = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                setBorder(UI.padding(0, 12, 0, 12));
                boolean neprocitano = "Ne".equals(table.getValueAt(row, 2));
                if (!isSelected) {
                    setBackground(neprocitano ? BOJA_NEPROCITANO : Boje.KARTICA);
                    setForeground(Boje.TEKST);
                } else {
                    setForeground(table.getSelectionForeground());
                }
                return komponenta;
            }
        });

        tblObavestenja.getColumnModel().getColumn(2).setCellRenderer(new BedzRenderer(vrednost -> {
            if ("Da".equals(vrednost)) {
                return new BedzRenderer.Bedz("Pročitano", Boje.ZELENA_BG, Boje.ZELENA_TX);
            }
            if ("Ne".equals(vrednost)) {
                return new BedzRenderer.Bedz("Nepročitano", Boje.NARANDZ_BG, Boje.NARANDZ_TX);
            }
            return null;
        }) {
            @Override
            protected Color bojaPozadine(JTable tabela, boolean selektovano, int red) {
                if (selektovano) {
                    return tabela.getSelectionBackground();
                }
                boolean neprocitano = "Ne".equals(tabela.getValueAt(red, 2));
                return neprocitano ? BOJA_NEPROCITANO : Boje.KARTICA;
            }
        });

        UI.stilSkrol(scrObavestenja);
        postaviPoruku(tblObavestenja, lblNemaObavestenja);

        UI.stilTabela(tblAktivnosti);
        tblAktivnosti.setRowHeight(40);
        tblAktivnosti.setToolTipText("Dvoklik za detalje");
        int[] sirineAktivnosti = {150, 170, 150, 560};
        int[] minSirineAktivnosti = {130, 110, 110, 200};
        for (int i = 0; i < sirineAktivnosti.length; i++) {
            var kolona = tblAktivnosti.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirineAktivnosti[i]);
            kolona.setMinWidth(minSirineAktivnosti[i]);
        }

        tblAktivnosti.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1) {
                    int red = tblAktivnosti.rowAtPoint(e.getPoint());
                    if (red >= 0) {
                        tblAktivnosti.setRowSelectionInterval(red, red);
                        prikaziDetaljeAktivnosti(red);
                    }
                }
            }
        });

        UI.stilSkrol(scrAktivnosti);
        postaviPoruku(tblAktivnosti, lblNemaAktivnosti);
    }

    private void poveziDogadjaje() {
        btnOsvezi.addActionListener(e -> refresh());
        chkSamoNeprocitana.addActionListener(e -> refresh());
        btnOznaciProcitano.addActionListener(e -> oznaciProcitano());
        btnOznaciSveProcitano.addActionListener(e -> oznaciSveProcitano());
        btnObrisiObavestenje.addActionListener(e -> obrisiObavestenje());
    }

    private void postaviPoruku(JTable tabela, JLabel poruka) {
        poruka.setHorizontalAlignment(JLabel.CENTER);
        poruka.setVerticalAlignment(JLabel.TOP);
        poruka.setFont(UI.font(Font.PLAIN, 13));
        poruka.setForeground(Boje.TEKST_SLAB);
        poruka.setOpaque(false);
        poruka.setVisible(false);
        tabela.add(poruka);

        tabela.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                poruka.setBounds(0, 12, tabela.getWidth(), 22);
            }
        });
        poruka.setBounds(0, 12, tabela.getWidth(), 22);
    }

    @Override
    public void refresh() {
        if (Sesija.getId() == 0) {
            ocisti();
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            ucitajObavestenja(c);
            ucitajAktivnosti(c);
            greskaPrikazana = false;
        } catch (SQLException ex) {
            ocisti();
            if (!greskaPrikazana) {
                greskaPrikazana = true;
                JOptionPane.showMessageDialog(this,
                        "Greška pri učitavanju istorije: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ucitajObavestenja(Connection c) throws SQLException {
        modelObavestenja.setRowCount(0);
        idsObavestenja.clear();

        String sql = "SELECT obavestenje_id, datum, poruka, procitano "
                + "FROM obavestenje WHERE korisnik_id = ? AND obrisano = 0 ";
        if (chkSamoNeprocitana.isSelected()) {
            sql += "AND procitano = 0 ";
        }
        sql += "ORDER BY datum DESC, obavestenje_id DESC LIMIT 50";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Sesija.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    idsObavestenja.add(rs.getInt("obavestenje_id"));
                    modelObavestenja.addRow(new Object[]{
                        formatDatum(rs.getTimestamp("datum")),
                        rs.getString("poruka"),
                        rs.getBoolean("procitano") ? "Da" : "Ne"
                    });
                }
            }
        }

        long neprocitanih = 0;
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM obavestenje "
                + "WHERE korisnik_id = ? AND procitano = 0 AND obrisano = 0")) {
            ps.setInt(1, Sesija.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    neprocitanih = rs.getLong(1);
                }
            }
        }

        if (neprocitanih > 0) {
            lblBedzNeprocitanih.postavi(String.valueOf(neprocitanih), Boje.CRVENA_BG, Boje.CRVENA_TX);
            lblBedzNeprocitanih.setToolTipText("Broj nepročitanih obaveštenja");
        } else {
            lblBedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
            lblBedzNeprocitanih.setToolTipText("Nema nepročitanih obaveštenja");
        }

        lblNemaObavestenja.setVisible(modelObavestenja.getRowCount() == 0);
    }

    private void ucitajAktivnosti(Connection c) throws SQLException {
        modelAktivnosti.setRowCount(0);

        String sql = "SELECT e.datum, e.akcija, e.opis, "
                + "k.korisnicko_ime, k.naziv_organizacije "
                + "FROM evidencija_aktivnosti e "
                + "LEFT JOIN korisnik k ON k.korisnik_id = e.korisnik_id ";
        if (!Sesija.jeAdmin()) {
            sql += "WHERE e.korisnik_id = ? ";
        }
        sql += "ORDER BY e.datum DESC, e.evidencija_id DESC LIMIT 50";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (!Sesija.jeAdmin()) {
                ps.setInt(1, Sesija.getId());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String korisnik = rs.getString("naziv_organizacije");
                    if (korisnik == null || korisnik.isBlank()) {
                        korisnik = rs.getString("korisnicko_ime");
                    }
                    if (korisnik == null || korisnik.isBlank()) {
                        korisnik = "Sistem";
                    }
                    modelAktivnosti.addRow(new Object[]{
                        formatDatum(rs.getTimestamp("datum")),
                        korisnik,
                        rs.getString("akcija"),
                        rs.getString("opis")
                    });
                }
            }
        }

        lblNemaAktivnosti.setVisible(modelAktivnosti.getRowCount() == 0);
    }

    private void oznaciProcitano() {
        if (Sesija.getId() == 0) {
            return;
        }

        int red = tblObavestenja.getSelectedRow();
        if (red < 0 || red >= idsObavestenja.size()) {
            JOptionPane.showMessageDialog(this, "Izaberite obaveštenje u tabeli.");
            return;
        }

        int id = idsObavestenja.get(red);
        String sql = "UPDATE obavestenje SET procitano = 1 "
                + "WHERE obavestenje_id = ? AND korisnik_id = ? AND obrisano = 0";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, Sesija.getId());
            ps.executeUpdate();
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
        }
    }

    private void oznaciSveProcitano() {
        if (Sesija.getId() == 0) {
            return;
        }

        String sql = "UPDATE obavestenje SET procitano = 1 "
                + "WHERE korisnik_id = ? AND procitano = 0 AND obrisano = 0";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Sesija.getId());
            int broj = ps.executeUpdate();
            refresh();
            if (broj == 0) {
                JOptionPane.showMessageDialog(this, "Nema nepročitanih obaveštenja.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
        }
    }

    private void obrisiObavestenje() {
        if (Sesija.getId() == 0) {
            return;
        }

        int red = tblObavestenja.getSelectedRow();
        if (red < 0 || red >= idsObavestenja.size()) {
            JOptionPane.showMessageDialog(this, "Izaberite obaveštenje u tabeli.");
            return;
        }

        int potvrda = JOptionPane.showConfirmDialog(this, "Ukloniti izabrano obaveštenje?");
        if (potvrda != JOptionPane.YES_OPTION) {
            return;
        }

        int id = idsObavestenja.get(red);
        String sql = "UPDATE obavestenje SET obrisano = 1 "
                + "WHERE obavestenje_id = ? AND korisnik_id = ?";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, Sesija.getId());
            ps.executeUpdate();
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
        }
    }

    private void prikaziDetaljeObavestenja(int red) {
        if (red < 0 || red >= modelObavestenja.getRowCount()) {
            return;
        }
        prikaziDetalje("Obaveštenje", detaljiObavestenja(red));
    }

    private void prikaziDetaljeAktivnosti(int red) {
        if (red < 0 || red >= modelAktivnosti.getRowCount()) {
            return;
        }
        prikaziDetalje("Aktivnost", detaljiAktivnosti(red));
    }

    private String detaljiObavestenja(int red) {
        return modelObavestenja.getColumnName(0).trim() + ": "
                + vrednost(modelObavestenja.getValueAt(red, 0)) + "\n"
                + modelObavestenja.getColumnName(2).trim() + ": "
                + vrednost(modelObavestenja.getValueAt(red, 2)) + "\n\n"
                + modelObavestenja.getColumnName(1).trim() + ":\n"
                + vrednost(modelObavestenja.getValueAt(red, 1));
    }

    private String detaljiAktivnosti(int red) {
        StringBuilder detalji = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            detalji.append(modelAktivnosti.getColumnName(i).trim())
                    .append(": ")
                    .append(vrednost(modelAktivnosti.getValueAt(red, i)))
                    .append("\n");
        }
        detalji.append("\n")
                .append(modelAktivnosti.getColumnName(3).trim())
                .append(":\n")
                .append(vrednost(modelAktivnosti.getValueAt(red, 3)));
        return detalji.toString();
    }

    private void prikaziDetalje(String naslov, String tekst) {
        java.awt.Window vlasnik = javax.swing.SwingUtilities.getWindowAncestor(this);
        java.awt.Frame frame = vlasnik instanceof java.awt.Frame ? (java.awt.Frame) vlasnik : null;

        DlgDetalji dialog = new DlgDetalji(frame, true);
        dialog.postaviDetalje(naslov, tekst);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private String vrednost(Object vrednost) {
        return vrednost == null ? "" : String.valueOf(vrednost);
    }

    private String formatDatum(Timestamp timestamp) {
        return timestamp == null ? "" : timestamp.toLocalDateTime().format(FORMAT_DATUMA);
    }

    private void ocisti() {
        modelObavestenja.setRowCount(0);
        modelAktivnosti.setRowCount(0);
        idsObavestenja.clear();
        lblBedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
        lblNemaObavestenja.setVisible(true);
        lblNemaAktivnosti.setVisible(true);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlZaglavlje = new javax.swing.JPanel();
        lblNaslov = new javax.swing.JLabel();
        lblPodnaslov = new javax.swing.JLabel();
        btnOsvezi = new javax.swing.JButton();
        pnlSadrzaj = new javax.swing.JPanel();
        pnlObavestenja = new javax.swing.JPanel();
        lblNaslovObavestenja = new javax.swing.JLabel();
        lblBedzNeprocitanih = new foodshare.PilulaLabel();
        chkSamoNeprocitana = new javax.swing.JCheckBox();
        btnOznaciProcitano = new javax.swing.JButton();
        btnOznaciSveProcitano = new javax.swing.JButton();
        btnObrisiObavestenje = new javax.swing.JButton();
        scrObavestenja = new javax.swing.JScrollPane();
        tblObavestenja = new javax.swing.JTable();
        pnlAktivnosti = new javax.swing.JPanel();
        lblNaslovAktivnosti = new javax.swing.JLabel();
        lblInfoAktivnosti = new javax.swing.JLabel();
        scrAktivnosti = new javax.swing.JScrollPane();
        tblAktivnosti = new javax.swing.JTable();

        lblNaslov.setText("Istorija");

        lblPodnaslov.setText("Obaveštenja i evidencija aktivnosti na platformi");

        btnOsvezi.setText("Osveži");

        lblNaslovObavestenja.setText("Obaveštenja");

        lblBedzNeprocitanih.setText("0");

        chkSamoNeprocitana.setText("Samo nepročitana");

        btnOznaciProcitano.setText("Označi pročitano");

        btnOznaciSveProcitano.setText("Označi sve pročitano");

        btnObrisiObavestenje.setText("Obriši obaveštenje");

        tblObavestenja.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Datum", "Obaveštenje", "Pročitano"
            }
        ));
        scrObavestenja.setViewportView(tblObavestenja);

        lblNaslovAktivnosti.setText("Aktivnosti");

        lblInfoAktivnosti.setText("Poslednjih 50 zapisa");

        tblAktivnosti.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Datum", "Korisnik", "Akcija", "Opis"
            }
        ));
        scrAktivnosti.setViewportView(tblAktivnosti);

        javax.swing.GroupLayout pnlZaglavljeLayout = new javax.swing.GroupLayout(pnlZaglavlje);
        pnlZaglavlje.setLayout(pnlZaglavljeLayout);
        pnlZaglavljeLayout.setHorizontalGroup(
            pnlZaglavljeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlZaglavljeLayout.createSequentialGroup()
                .addGroup(pnlZaglavljeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNaslov)
                    .addComponent(lblPodnaslov))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnOsvezi))
        );
        pnlZaglavljeLayout.setVerticalGroup(
            pnlZaglavljeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlZaglavljeLayout.createSequentialGroup()
                .addGroup(pnlZaglavljeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNaslov)
                    .addComponent(btnOsvezi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPodnaslov))
        );

        javax.swing.GroupLayout pnlObavestenjaLayout = new javax.swing.GroupLayout(pnlObavestenja);
        pnlObavestenja.setLayout(pnlObavestenjaLayout);
        pnlObavestenjaLayout.setHorizontalGroup(
            pnlObavestenjaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlObavestenjaLayout.createSequentialGroup()
                .addComponent(lblNaslovObavestenja)
                .addGap(8, 8, 8)
                .addComponent(lblBedzNeprocitanih, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(chkSamoNeprocitana)
                .addGap(8, 8, 8)
                .addComponent(btnOznaciProcitano)
                .addGap(8, 8, 8)
                .addComponent(btnOznaciSveProcitano)
                .addGap(8, 8, 8)
                .addComponent(btnObrisiObavestenje))
            .addComponent(scrObavestenja, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );
        pnlObavestenjaLayout.setVerticalGroup(
            pnlObavestenjaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlObavestenjaLayout.createSequentialGroup()
                .addGroup(pnlObavestenjaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNaslovObavestenja)
                    .addComponent(lblBedzNeprocitanih, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkSamoNeprocitana)
                    .addComponent(btnOznaciProcitano)
                    .addComponent(btnOznaciSveProcitano)
                    .addComponent(btnObrisiObavestenje))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrObavestenja, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlAktivnostiLayout = new javax.swing.GroupLayout(pnlAktivnosti);
        pnlAktivnosti.setLayout(pnlAktivnostiLayout);
        pnlAktivnostiLayout.setHorizontalGroup(
            pnlAktivnostiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAktivnostiLayout.createSequentialGroup()
                .addComponent(lblNaslovAktivnosti)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblInfoAktivnosti))
            .addComponent(scrAktivnosti, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );
        pnlAktivnostiLayout.setVerticalGroup(
            pnlAktivnostiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAktivnostiLayout.createSequentialGroup()
                .addGroup(pnlAktivnostiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNaslovAktivnosti)
                    .addComponent(lblInfoAktivnosti))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrAktivnosti, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE))
        );

        pnlSadrzaj.setLayout(new java.awt.GridLayout(2, 1, 0, 14));
        pnlSadrzaj.add(pnlObavestenja);
        pnlSadrzaj.add(pnlAktivnosti);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlZaglavlje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlSadrzaj, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(22, 22, 22))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(pnlZaglavlje, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlSadrzaj, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnObrisiObavestenje;
    private javax.swing.JButton btnOsvezi;
    private javax.swing.JButton btnOznaciProcitano;
    private javax.swing.JButton btnOznaciSveProcitano;
    private javax.swing.JCheckBox chkSamoNeprocitana;
    private foodshare.PilulaLabel lblBedzNeprocitanih;
    private javax.swing.JLabel lblInfoAktivnosti;
    private javax.swing.JLabel lblNaslov;
    private javax.swing.JLabel lblNaslovAktivnosti;
    private javax.swing.JLabel lblNaslovObavestenja;
    private javax.swing.JLabel lblPodnaslov;
    private javax.swing.JPanel pnlAktivnosti;
    private javax.swing.JPanel pnlObavestenja;
    private javax.swing.JPanel pnlSadrzaj;
    private javax.swing.JPanel pnlZaglavlje;
    private javax.swing.JScrollPane scrAktivnosti;
    private javax.swing.JScrollPane scrObavestenja;
    private javax.swing.JTable tblAktivnosti;
    private javax.swing.JTable tblObavestenja;
    // End of variables declaration//GEN-END:variables
}
