package foodshare;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

public class DlgPonuda extends javax.swing.JDialog {

    private final List<Integer> idKategorija = new ArrayList<>();
    private int idPonude = 0;
    private boolean sacuvano = false;

    public DlgPonuda(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setTitle("Ponuda");
        podesiFormu();
        poveziDogadjaje();
        setLocationRelativeTo(parent);
    }

    private void podesiFormu() {
        spnRokUpotrebe.setModel(new SpinnerDateModel());
        spnRokUpotrebe.setEditor(new JSpinner.DateEditor(spnRokUpotrebe, "dd.MM.yyyy"));
        spnPocetakPreuzimanja.setModel(new SpinnerDateModel());
        spnPocetakPreuzimanja.setEditor(new JSpinner.DateEditor(spnPocetakPreuzimanja, "dd.MM.yyyy HH:mm"));
        spnKrajPreuzimanja.setModel(new SpinnerDateModel());
        spnKrajPreuzimanja.setEditor(new JSpinner.DateEditor(spnKrajPreuzimanja, "dd.MM.yyyy HH:mm"));

        getRootPane().setDefaultButton(btnSacuvaj);
        txtOpis.setLineWrap(true);
        txtOpis.setWrapStyleWord(true);
    }

    private void poveziDogadjaje() {
        btnSacuvaj.addActionListener(e -> sacuvaj());
        btnPonisti.addActionListener(e -> dispose());
    }

    public void postaviPonudu(Integer id) {
        sacuvano = false;
        idPonude = id == null ? 0 : id;
        ucitajKategorije();

        if (idPonude > 0) {
            popuniFormu(idPonude);
        } else {
            ocistiFormu();
            omoguciFormu(true);
            btnSacuvaj.setEnabled(true);
            btnPonisti.setText("Poništi");
            lblNaslovForme.setText("Nova ponuda");
            setTitle("Nova ponuda");
            txtNaziv.requestFocusInWindow();
        }
    }

    public boolean jeSacuvano() {
        return sacuvano;
    }

    private void ucitajKategorije() {
        cmbKategorija.removeAllItems();
        idKategorija.clear();

        String sql = "SELECT kategorija_hrane_id, naziv FROM kategorija_hrane "
                + "WHERE aktivna = 1 ORDER BY naziv";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cmbKategorija.addItem(rs.getString("naziv"));
                idKategorija.add(rs.getInt("kategorija_hrane_id"));
            }
        } catch (SQLException ex) {
            greska("Greška pri učitavanju kategorija: " + ex.getMessage());
        }
    }

    private void popuniFormu(int id) {
        idPonude = 0;
        String sql = "SELECT * FROM ponuda_hrane WHERE ponuda_hrane_id = ?";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    greska("Ponuda nije pronađena.");
                    btnSacuvaj.setEnabled(false);
                    return;
                }

                idPonude = id;
                txtNaziv.setText(rs.getString("naziv"));
                postaviKategoriju(rs.getInt("kategorija_hrane_id"));
                txtKolicina.setText(formatKolicinu(rs.getBigDecimal("kolicina")));
                cmbJedinicaMere.setSelectedItem(rs.getString("jedinica_mere"));
                spnRokUpotrebe.setValue(rs.getDate("rok_upotrebe"));
                spnPocetakPreuzimanja.setValue(rs.getTimestamp("pocetak_preuzimanja"));
                spnKrajPreuzimanja.setValue(rs.getTimestamp("kraj_preuzimanja"));
                txtGrad.setText(rs.getString("grad"));
                txtAdresaPreuzimanja.setText(rs.getString("adresa_preuzimanja"));
                txtUsloviCuvanja.setText(rs.getString("uslovi_cuvanja"));
                txtOpis.setText(rs.getString("opis"));

                String status = rs.getString("status");
                boolean izmenjiva = "dostupna".equals(status) || "rezervisana".equals(status);

                omoguciFormu(izmenjiva);
                btnSacuvaj.setEnabled(izmenjiva);
                btnPonisti.setText(izmenjiva ? "Poništi" : "Zatvori");
                lblNaslovForme.setText(izmenjiva
                        ? "Izmena ponude #" + id
                        : "Ponuda #" + id + " (samo pregled)");
                setTitle(izmenjiva ? "Izmena ponude #" + id : "Ponuda #" + id);

                if (izmenjiva) {
                    txtNaziv.requestFocusInWindow();
                }
            }
        } catch (SQLException ex) {
            greska("Greška pri učitavanju ponude: " + ex.getMessage());
        }
    }

    private void postaviKategoriju(int id) {
        for (int i = 0; i < idKategorija.size(); i++) {
            if (idKategorija.get(i) == id) {
                cmbKategorija.setSelectedIndex(i);
                return;
            }
        }
    }

    private String formatKolicinu(BigDecimal kolicina) {
        if (kolicina == null) {
            return "";
        }
        return kolicina.stripTrailingZeros().toPlainString();
    }

    private void ocistiFormu() {
        txtNaziv.setText("");
        txtKolicina.setText("");
        txtGrad.setText("");
        txtAdresaPreuzimanja.setText("");
        txtUsloviCuvanja.setText("");
        txtOpis.setText("");

        if (cmbKategorija.getItemCount() > 0) {
            cmbKategorija.setSelectedIndex(0);
        }
        if (cmbJedinicaMere.getItemCount() > 0) {
            cmbJedinicaMere.setSelectedIndex(0);
        }

        Calendar kalendar = Calendar.getInstance();
        kalendar.add(Calendar.DAY_OF_MONTH, 3);
        spnRokUpotrebe.setValue(kalendar.getTime());

        kalendar = Calendar.getInstance();
        kalendar.add(Calendar.HOUR_OF_DAY, 1);
        kalendar.set(Calendar.SECOND, 0);
        kalendar.set(Calendar.MILLISECOND, 0);
        spnPocetakPreuzimanja.setValue(kalendar.getTime());

        kalendar.add(Calendar.HOUR_OF_DAY, 1);
        spnKrajPreuzimanja.setValue(kalendar.getTime());
    }

    private void omoguciFormu(boolean omoguci) {
        txtNaziv.setEnabled(omoguci);
        cmbKategorija.setEnabled(omoguci);
        txtKolicina.setEnabled(omoguci);
        cmbJedinicaMere.setEnabled(omoguci);
        spnRokUpotrebe.setEnabled(omoguci);
        spnPocetakPreuzimanja.setEnabled(omoguci);
        spnKrajPreuzimanja.setEnabled(omoguci);
        txtGrad.setEnabled(omoguci);
        txtAdresaPreuzimanja.setEnabled(omoguci);
        txtUsloviCuvanja.setEnabled(omoguci);
        txtOpis.setEnabled(omoguci);
    }

    private void sacuvaj() {
        boolean izmena = idPonude > 0;

        if (izmena && !Sesija.jeAdmin()) {
            greska("Samo administrator može da menja ponudu.");
            return;
        }
        if (!izmena && !Sesija.jeDonator()) {
            greska("Samo donator može da kreira ponudu.");
            return;
        }
        if (!validirajFormu()) {
            return;
        }

        int indeksKategorije = cmbKategorija.getSelectedIndex();
        if (indeksKategorije < 0 || indeksKategorije >= idKategorija.size()) {
            greska("Izaberite kategoriju.");
            return;
        }

        String naziv = txtNaziv.getText().trim();
        int kategorijaId = idKategorija.get(indeksKategorije);
        BigDecimal kolicina = parsirajKolicinu(txtKolicina.getText());
        String jedinica = String.valueOf(cmbJedinicaMere.getSelectedItem());
        java.sql.Date rok = new java.sql.Date(((java.util.Date) spnRokUpotrebe.getValue()).getTime());
        java.sql.Timestamp pocetak = new java.sql.Timestamp(((java.util.Date) spnPocetakPreuzimanja.getValue()).getTime());
        java.sql.Timestamp kraj = new java.sql.Timestamp(((java.util.Date) spnKrajPreuzimanja.getValue()).getTime());
        String grad = txtGrad.getText().trim();
        String adresa = txtAdresaPreuzimanja.getText().trim();
        String uslovi = txtUsloviCuvanja.getText().trim();
        String opis = txtOpis.getText().trim();

        String sql;
        if (izmena) {
            sql = "UPDATE ponuda_hrane SET kategorija_hrane_id=?, naziv=?, opis=?, "
                    + "kolicina=?, jedinica_mere=?, rok_upotrebe=?, uslovi_cuvanja=?, "
                    + "grad=?, adresa_preuzimanja=?, pocetak_preuzimanja=?, "
                    + "kraj_preuzimanja=? WHERE ponuda_hrane_id=?";
        } else {
            sql = "INSERT INTO ponuda_hrane (donator_id, kategorija_hrane_id, naziv, "
                    + "opis, kolicina, jedinica_mere, rok_upotrebe, uslovi_cuvanja, "
                    + "grad, adresa_preuzimanja, pocetak_preuzimanja, kraj_preuzimanja) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (!izmena) {
                ps.setInt(i++, Sesija.getId());
            }
            ps.setInt(i++, kategorijaId);
            ps.setString(i++, naziv);
            ps.setString(i++, opis.isEmpty() ? null : opis);
            ps.setBigDecimal(i++, kolicina);
            ps.setString(i++, jedinica);
            ps.setDate(i++, rok);
            ps.setString(i++, uslovi.isEmpty() ? null : uslovi);
            ps.setString(i++, grad);
            ps.setString(i++, adresa);
            ps.setTimestamp(i++, pocetak);
            ps.setTimestamp(i++, kraj);
            if (izmena) {
                ps.setInt(i++, idPonude);
            }
            ps.executeUpdate();
        } catch (SQLException ex) {
            greska("Greška pri čuvanju ponude: " + ex.getMessage());
            return;
        }

        try {
            Evidencija.upisi("Ponuda", (izmena ? "Izmenjena" : "Dodata") + " ponuda: " + naziv);
        } catch (SQLException ex) {
        }

        sacuvano = true;
        poruka(izmena ? "Ponuda je izmenjena." : "Ponuda je sačuvana.");
        dispose();
    }

    private boolean validirajFormu() {
        String naziv = txtNaziv.getText().trim();
        if (naziv.isEmpty()) {
            greska("Unesite naziv ponude.");
            return false;
        }
        if (naziv.length() > 100) {
            greska("Naziv ponude može imati najviše 100 karaktera.");
            return false;
        }
        int indeksKategorije = cmbKategorija.getSelectedIndex();
        if (indeksKategorije < 0 || indeksKategorije >= idKategorija.size()) {
            greska("Izaberite kategoriju.");
            return false;
        }
        if (parsirajKolicinu(txtKolicina.getText()) == null) {
            greska("Količina mora biti broj veći od 0.");
            return false;
        }

        java.sql.Date rok = new java.sql.Date(((java.util.Date) spnRokUpotrebe.getValue()).getTime());
        java.sql.Timestamp pocetak = new java.sql.Timestamp(((java.util.Date) spnPocetakPreuzimanja.getValue()).getTime());
        java.sql.Timestamp kraj = new java.sql.Timestamp(((java.util.Date) spnKrajPreuzimanja.getValue()).getTime());

        if (!pocetak.before(kraj)) {
            greska("Kraj preuzimanja mora biti posle početka.");
            return false;
        }
        if (kraj.toLocalDateTime().isBefore(LocalDateTime.now())) {
            greska("Kraj preuzimanja mora biti u budućnosti.");
            return false;
        }
        if (kraj.toLocalDateTime().toLocalDate().isAfter(rok.toLocalDate())) {
            greska("Kraj preuzimanja ne može biti posle roka upotrebe.");
            return false;
        }
        if (txtGrad.getText().trim().isEmpty()) {
            greska("Unesite grad.");
            return false;
        }
        if (txtAdresaPreuzimanja.getText().trim().isEmpty()) {
            greska("Unesite adresu preuzimanja.");
            return false;
        }

        return true;
    }

    private BigDecimal parsirajKolicinu(String tekst) {
        String ocisceno = tekst.trim().replace(',', '.');
        if (!ocisceno.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }

        BigDecimal broj = new BigDecimal(ocisceno);
        return broj.compareTo(BigDecimal.ZERO) > 0 ? broj : null;
    }

    private void poruka(String tekst) {
        JOptionPane.showMessageDialog(this, tekst);
    }

    private void greska(String tekst) {
        JOptionPane.showMessageDialog(this, tekst, "Greška", JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtAdresaPreuzimanja = new javax.swing.JTextField();
        spnPocetakPreuzimanja = new javax.swing.JSpinner();
        lblJedinicaMere = new javax.swing.JLabel();
        spnKrajPreuzimanja = new javax.swing.JSpinner();
        txtKolicina = new javax.swing.JTextField();
        lblPocetakPreuzimanja = new javax.swing.JLabel();
        lblAdresaPreuzimanja = new javax.swing.JLabel();
        btnSacuvaj = new javax.swing.JButton();
        btnPonisti = new javax.swing.JButton();
        lblGrad = new javax.swing.JLabel();
        txtUsloviCuvanja = new javax.swing.JTextField();
        txtGrad = new javax.swing.JTextField();
        lblKrajPreuzimanja = new javax.swing.JLabel();
        scrOpis = new javax.swing.JScrollPane();
        txtOpis = new javax.swing.JTextArea();
        cmbJedinicaMere = new javax.swing.JComboBox<>();
        lblOpis = new javax.swing.JLabel();
        lblRokUpotrebe = new javax.swing.JLabel();
        txtNaziv = new javax.swing.JTextField();
        lblNaziv = new javax.swing.JLabel();
        spnRokUpotrebe = new javax.swing.JSpinner();
        lblKolicina = new javax.swing.JLabel();
        lblNaslovForme = new javax.swing.JLabel();
        lblKategorija = new javax.swing.JLabel();
        cmbKategorija = new javax.swing.JComboBox<>();
        lblUsloviCuvanja = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setLocationByPlatform(true);

        txtAdresaPreuzimanja.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        spnPocetakPreuzimanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N

        lblJedinicaMere.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblJedinicaMere.setText("Jedinica mere:");

        spnKrajPreuzimanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N

        txtKolicina.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        lblPocetakPreuzimanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblPocetakPreuzimanja.setText("Pocetak preuzimanja");

        lblAdresaPreuzimanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblAdresaPreuzimanja.setText("Adresa preuzimanja:");

        btnSacuvaj.setText("Sačuvaj");

        btnPonisti.setText("Poništi");

        lblGrad.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblGrad.setText("Grad");

        txtUsloviCuvanja.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        txtGrad.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        lblKrajPreuzimanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblKrajPreuzimanja.setText("Kraj preuzimanja");

        txtOpis.setColumns(20);
        txtOpis.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N
        txtOpis.setRows(5);
        scrOpis.setViewportView(txtOpis);

        cmbJedinicaMere.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        cmbJedinicaMere.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "kg", "l", "kom", "pakovanje" }));

        lblOpis.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblOpis.setText("Opis:");

        lblRokUpotrebe.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblRokUpotrebe.setText("Rok upotrebe:");

        txtNaziv.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        lblNaziv.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblNaziv.setText("Naziv:");

        spnRokUpotrebe.setFont(new java.awt.Font("Arial", 0, 11)); // NOI18N

        lblKolicina.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblKolicina.setText("Količina:");

        lblNaslovForme.setFont(new java.awt.Font("Perpetua", 2, 23)); // NOI18N
        lblNaslovForme.setText("Nova ponuda");

        lblKategorija.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblKategorija.setText("Kategorija:");

        cmbKategorija.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N

        lblUsloviCuvanja.setFont(new java.awt.Font("Yu Gothic Medium", 0, 13)); // NOI18N
        lblUsloviCuvanja.setText("Uslovi čuvanja:");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(85, 85, 85)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addComponent(btnSacuvaj, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPonisti, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(lblNaslovForme))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblPocetakPreuzimanja)
                                .addGap(18, 18, 18)
                                .addComponent(spnPocetakPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblAdresaPreuzimanja)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtAdresaPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblGrad)
                                .addGap(104, 104, 104)
                                .addComponent(txtGrad, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblOpis, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(83, 83, 83)
                                .addComponent(scrOpis, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblKategorija)
                                    .addComponent(lblKolicina)
                                    .addComponent(lblRokUpotrebe)
                                    .addComponent(lblNaziv))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(spnRokUpotrebe, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                            .addComponent(txtKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addGroup(layout.createSequentialGroup()
                                                    .addComponent(lblKrajPreuzimanja)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(spnKrajPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(layout.createSequentialGroup()
                                                    .addComponent(lblJedinicaMere)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addComponent(cmbJedinicaMere, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                            .addComponent(txtNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(313, 313, 313))
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(cmbKategorija, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblUsloviCuvanja)
                                .addGap(43, 43, 43)
                                .addComponent(txtUsloviCuvanja, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(8, 8, 8)))
                .addGap(22, 22, 22))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblNaslovForme)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNaziv)
                    .addComponent(txtNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKategorija)
                    .addComponent(cmbKategorija, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKolicina)
                    .addComponent(txtKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblJedinicaMere)
                    .addComponent(cmbJedinicaMere, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblRokUpotrebe)
                    .addComponent(spnRokUpotrebe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPocetakPreuzimanja)
                    .addComponent(spnPocetakPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKrajPreuzimanja)
                    .addComponent(spnKrajPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addComponent(lblGrad)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblAdresaPreuzimanja)
                            .addComponent(txtAdresaPreuzimanja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txtGrad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblOpis, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(77, 77, 77)
                        .addComponent(lblUsloviCuvanja)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(scrOpis, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtUsloviCuvanja, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPonisti, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnSacuvaj, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(33, 33, 33))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DlgPonuda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DlgPonuda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DlgPonuda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DlgPonuda.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DlgPonuda dialog = new DlgPonuda(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPonisti;
    private javax.swing.JButton btnSacuvaj;
    private javax.swing.JComboBox<String> cmbJedinicaMere;
    private javax.swing.JComboBox<String> cmbKategorija;
    private javax.swing.JLabel lblAdresaPreuzimanja;
    private javax.swing.JLabel lblGrad;
    private javax.swing.JLabel lblJedinicaMere;
    private javax.swing.JLabel lblKategorija;
    private javax.swing.JLabel lblKolicina;
    private javax.swing.JLabel lblKrajPreuzimanja;
    private javax.swing.JLabel lblNaslovForme;
    private javax.swing.JLabel lblNaziv;
    private javax.swing.JLabel lblOpis;
    private javax.swing.JLabel lblPocetakPreuzimanja;
    private javax.swing.JLabel lblRokUpotrebe;
    private javax.swing.JLabel lblUsloviCuvanja;
    private javax.swing.JScrollPane scrOpis;
    private javax.swing.JSpinner spnKrajPreuzimanja;
    private javax.swing.JSpinner spnPocetakPreuzimanja;
    private javax.swing.JSpinner spnRokUpotrebe;
    private javax.swing.JTextField txtAdresaPreuzimanja;
    private javax.swing.JTextField txtGrad;
    private javax.swing.JTextField txtKolicina;
    private javax.swing.JTextField txtNaziv;
    private javax.swing.JTextArea txtOpis;
    private javax.swing.JTextField txtUsloviCuvanja;
    // End of variables declaration//GEN-END:variables
}
