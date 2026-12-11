package foodshare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class PnlPocetna extends javax.swing.JPanel implements Refresh {

    private static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final List<Integer> idsObavestenja = new ArrayList<>();
    private DefaultTableModel modelObavestenja;
    private DefaultTableModel modelAktivnosti;
    private boolean greskaPrikazana;

    public PnlPocetna() {
        initComponents();
        pripremiTabele();
        btnOznaciProcitano.addActionListener(e -> oznaciProcitano());
    }

    @SuppressWarnings("unchecked")
    //GEN-BEGIN:initComponents
    private void initComponents() {

        lblBrojPonuda = new javax.swing.JLabel();
        lblBrojZahteva = new javax.swing.JLabel();
        lblPreuzetoMesec = new javax.swing.JLabel();
        lblNeprocitanih = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblObavestenja = new javax.swing.JTable();
        btnOznaciProcitano = new javax.swing.JButton();
        lblAktivnosti = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblAktivnosti = new javax.swing.JTable();

        lblBrojPonuda.setText("Broj ponuda");

        lblBrojZahteva.setText("Zahtevbr");

        lblPreuzetoMesec.setText("preuzeto");

        lblNeprocitanih.setText("neprocitanih");

        tblObavestenja.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Datum", "Obaveštenje ", "Pročitano"
            }
        ));
        jScrollPane1.setViewportView(tblObavestenja);

        btnOznaciProcitano.setText("Oznaci procitano");

        lblAktivnosti.setText("Aktivnosti");

        tblAktivnosti.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Datum", "Korisnik ", "Akcija ", "Opis "
            }
        ));
        jScrollPane2.setViewportView(tblAktivnosti);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addComponent(lblBrojPonuda)
                        .addGap(31, 31, 31)
                        .addComponent(lblBrojZahteva)
                        .addGap(69, 69, 69)
                        .addComponent(lblPreuzetoMesec)
                        .addGap(110, 110, 110)
                        .addComponent(lblNeprocitanih))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 532, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(88, 88, 88)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnOznaciProcitano)
                .addGap(28, 28, 28))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblAktivnosti)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBrojPonuda)
                    .addComponent(lblBrojZahteva)
                    .addComponent(lblPreuzetoMesec)
                    .addComponent(lblNeprocitanih))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(btnOznaciProcitano))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(28, 28, 28)
                .addComponent(lblAktivnosti)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );
    }//GEN-END:initComponents

    private void pripremiTabele() {
        modelObavestenja = (DefaultTableModel) tblObavestenja.getModel();
        modelAktivnosti = (DefaultTableModel) tblAktivnosti.getModel();

        tblObavestenja.setDefaultEditor(Object.class, null);
        tblAktivnosti.setDefaultEditor(Object.class, null);
    }

    @Override
    public void refresh() {
        if (Sesija.getId() == 0) {
            ocisti();
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            ucitajKartice(c);
            ucitajObavestenja(c);
            ucitajAktivnosti(c);
            greskaPrikazana = false;
        } catch (SQLException ex) {
            prikaziGresku(ex);
        }
    }

    private void ucitajKartice(Connection c) throws SQLException {
        int id = Sesija.getId();

        lblBrojPonuda.setText("Ponude: " + brojAktivnihPonuda(c, id));
        lblBrojZahteva.setText("Zahtevi: " + brojZahteva(c, id));
        lblPreuzetoMesec.setText("Preuzeto mesec: " + brojPreuzetihMesec(c, id));
        lblNeprocitanih.setText("Nepročitano: " + brojNeprocitanih(c, id));
    }

    private long brojAktivnihPonuda(Connection c, int id) throws SQLException {
        if (Sesija.jeAdmin()) {
            return upit(c, "SELECT COUNT(*) FROM ponuda_hrane "
                    + "WHERE status IN ('dostupna','rezervisana') AND kraj_preuzimanja > NOW()");
        }

        if (Sesija.jeDonator()) {
            return upit(c, "SELECT COUNT(*) FROM ponuda_hrane "
                    + "WHERE donator_id = ? AND status IN ('dostupna','rezervisana') "
                    + "AND kraj_preuzimanja > NOW()", id);
        }

        return upit(c, "SELECT COUNT(*) FROM v_dostupne_ponude");
    }

    private long brojZahteva(Connection c, int id) throws SQLException {
        if (Sesija.jeAdmin()) {
            return upit(c, "SELECT COUNT(*) FROM zahtev WHERE status = 'na_cekanju'");
        }

        return upit(c, "SELECT COUNT(*) FROM zahtev z "
                + "JOIN ponuda_hrane p ON p.ponuda_hrane_id = z.ponuda_hrane_id "
                + "WHERE z.status = 'na_cekanju' AND (p.donator_id = ? OR z.primalac_id = ?)",
                id, id);
    }

    private long brojPreuzetihMesec(Connection c, int id) throws SQLException {
        String uslov = "datum_preuzimanja >= DATE_FORMAT(CURDATE(), '%Y-%m-01')";
        if (Sesija.jeAdmin()) {
            return upit(c, "SELECT COUNT(*) FROM v_preuzeta_hrana WHERE " + uslov);
        }

        return upit(c, "SELECT COUNT(*) FROM v_preuzeta_hrana WHERE " + uslov
                + " AND (donator_id = ? OR primalac_id = ?)", id, id);
    }

    private long brojNeprocitanih(Connection c, int id) throws SQLException {
        return upit(c, "SELECT COUNT(*) FROM obavestenje "
                + "WHERE korisnik_id = ? AND procitano = 0", id);
    }

    private long upit(Connection c, String sql, Object... parametri) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametri.length; i++) {
                ps.setObject(i + 1, parametri[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private void ucitajObavestenja(Connection c) throws SQLException {
        modelObavestenja.setRowCount(0);
        idsObavestenja.clear();

        String sql = "SELECT obavestenje_id, datum, poruka, procitano "
                + "FROM obavestenje WHERE korisnik_id = ? "
                + "ORDER BY datum DESC, obavestenje_id DESC LIMIT 50";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Sesija.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    idsObavestenja.add(rs.getInt("obavestenje_id"));

                    Object[] red = new Object[modelObavestenja.getColumnCount()];
                    if (red.length > 0) {
                        red[0] = formatDatum(rs.getTimestamp("datum"));
                    }
                    if (red.length > 1) {
                        red[1] = rs.getString("poruka");
                    }
                    if (red.length > 2) {
                        red[2] = rs.getBoolean("procitano") ? "Da" : "Ne";
                    }
                    modelObavestenja.addRow(red);
                }
            }
        }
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

                    Object[] red = new Object[modelAktivnosti.getColumnCount()];
                    if (red.length > 0) {
                        red[0] = formatDatum(rs.getTimestamp("datum"));
                    }
                    if (red.length > 1) {
                        red[1] = korisnik;
                    }
                    if (red.length > 2) {
                        red[2] = rs.getString("akcija");
                    }
                    if (red.length > 3) {
                        red[3] = rs.getString("opis");
                    }
                    modelAktivnosti.addRow(red);
                }
            }
        }
    }

    private void oznaciProcitano() {
        int red = tblObavestenja.getSelectedRow();
        if (red < 0 || red >= idsObavestenja.size()) {
            JOptionPane.showMessageDialog(this,
                    "Izaberite obaveštenje u tabeli.",
                    "Obaveštenje", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = idsObavestenja.get(red);
        String sql = "UPDATE obavestenje SET procitano = 1 "
                + "WHERE obavestenje_id = ? AND korisnik_id = ?";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, Sesija.getId());
            ps.executeUpdate();
            refresh();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Greška: " + ex.getMessage(),
                    "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatDatum(Timestamp timestamp) {
        return timestamp == null ? "" : timestamp.toLocalDateTime().format(FORMAT_DATUMA);
    }

    private void ocisti() {
        modelObavestenja.setRowCount(0);
        modelAktivnosti.setRowCount(0);
        idsObavestenja.clear();

        lblBrojPonuda.setText("Ponude: 0");
        lblBrojZahteva.setText("Zahtevi: 0");
        lblPreuzetoMesec.setText("Preuzeto mesec: 0");
        lblNeprocitanih.setText("Nepročitano: 0");
    }

    private void prikaziGresku(SQLException ex) {
        ocisti();
        lblBrojPonuda.setText("Ponude: —");
        lblBrojZahteva.setText("Zahtevi: —");
        lblPreuzetoMesec.setText("Preuzeto mesec: —");
        lblNeprocitanih.setText("Nepročitano: —");
        lblBrojPonuda.setToolTipText(ex.getMessage());

        if (!greskaPrikazana) {
            greskaPrikazana = true;
            JOptionPane.showMessageDialog(this,
                    "Greška pri učitavanju početne: " + ex.getMessage(),
                    "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    //GEN-BEGIN:variables
    private javax.swing.JButton btnOznaciProcitano;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAktivnosti;
    private javax.swing.JLabel lblBrojPonuda;
    private javax.swing.JLabel lblBrojZahteva;
    private javax.swing.JLabel lblNeprocitanih;
    private javax.swing.JLabel lblPreuzetoMesec;
    private javax.swing.JTable tblAktivnosti;
    private javax.swing.JTable tblObavestenja;
    //GEN-END:variables
}
