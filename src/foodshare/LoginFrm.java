package foodshare;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.ExecutionException;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

public class LoginFrm extends javax.swing.JFrame {

    private boolean prijavaUToku;

    public LoginFrm() {
        initComponents();
        setLocationRelativeTo(null);


    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JLabel();
        lbl1 = new javax.swing.JLabel();
        lblNaslov = new javax.swing.JLabel();
        lblPodnaslov = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblLozinka = new javax.swing.JLabel();
        txtKorisnickoIme = new javax.swing.JTextField();
        txtLozinka = new javax.swing.JPasswordField();
        btnPrijava = new javax.swing.JButton();
        btnRegistracija = new javax.swing.JButton();
        chkPrikazi = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(800, 550));

        lblLogo.setFont(new java.awt.Font("Segoe UI Emoji", 0, 18)); // NOI18N
        lblLogo.setText("FoodShare");

        lbl1.setText("DONIRAJ. PODELI. POMOZI.");

        lblNaslov.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblNaslov.setText("Prijava na sistem");

        lblPodnaslov.setText("Prijava za registrovane korisnike");

        lblEmail.setText("Korisnicko ime ili email");

        lblLozinka.setText("Lozinka");

        txtKorisnickoIme.setToolTipText("Unesite korisnicko ime ili email");
        txtKorisnickoIme.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txtKorisnickoIme.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtKorisnickoImeActionPerformed(evt);
            }
        });

        txtLozinka.setToolTipText("Unesite lozinku");
        txtLozinka.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtLozinkaActionPerformed(evt);
            }
        });

        btnPrijava.setFont(new java.awt.Font("Segoe UI Historic", 0, 14)); // NOI18N
        btnPrijava.setText("Prijavi se");
        btnPrijava.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrijavaActionPerformed(evt);
            }
        });

        btnRegistracija.setText("Nemate nalog? Registrujte se");
        btnRegistracija.setToolTipText("");
        btnRegistracija.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistracijaActionPerformed(evt);
            }
        });

        chkPrikazi.setText("Prikazi sifru");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(206, 206, 206)
                        .addComponent(lblPodnaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(51, 51, 51)
                        .addComponent(lblLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(258, 258, 258)
                        .addComponent(lbl1, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(243, 243, 243)
                        .addComponent(lblNaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(69, 69, 69)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtKorisnickoIme, javax.swing.GroupLayout.PREFERRED_SIZE, 463, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblEmail)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(79, 79, 79)
                        .addComponent(txtLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(chkPrikazi))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(298, 298, 298)
                        .addComponent(lblLogo)))
                .addContainerGap(62, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(215, 215, 215)
                .addComponent(btnPrijava, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRegistracija, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(43, 43, 43))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbl1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 24, Short.MAX_VALUE)
                .addComponent(lblNaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPodnaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(lblEmail)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKorisnickoIme, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(lblLozinka)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkPrikazi))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrijava)
                    .addComponent(btnRegistracija))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtKorisnickoImeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtKorisnickoImeActionPerformed
        txtLozinka.requestFocusInWindow();
    }//GEN-LAST:event_txtKorisnickoImeActionPerformed

    private void txtLozinkaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtLozinkaActionPerformed
        prijaviSe();
    }//GEN-LAST:event_txtLozinkaActionPerformed

    private void btnPrijavaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrijavaActionPerformed
        prijaviSe();
    }//GEN-LAST:event_btnPrijavaActionPerformed

    private void btnRegistracijaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistracijaActionPerformed
        new FrmRegistracija().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_btnRegistracijaActionPerformed

    private void prijaviSe() {
        if (prijavaUToku) {
            return;
        }

        String identifikator = txtKorisnickoIme.getText().trim();
        char[] lozinka = txtLozinka.getPassword();

        if (identifikator.isEmpty() || lozinka.length == 0) {
            JOptionPane.showMessageDialog(this,
                    "Unesite korisnicko ime ili email i lozinku.",
                    "Prijava", JOptionPane.WARNING_MESSAGE);
            Arrays.fill(lozinka, '\0');
            return;
        }

        prijavaUToku = true;
        postaviZauzeto(true);

        SwingWorker<String, Void> zadatak = new SwingWorker<>() {
            @Override
            protected String doInBackground() throws Exception {
                return proveriPrijavu(identifikator, lozinka);
            }

            @Override
            protected void done() {
                prijavaUToku = false;
                postaviZauzeto(false);
                txtLozinka.setText("");
                Arrays.fill(lozinka, '\0');
                try {
                    get();
                    otvoriPocetnu();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Throwable uzrok = ex.getCause();
                    String poruka = uzrok.getMessage();
                    if (poruka == null || poruka.isBlank()) {
                        poruka = "Greska pri radu sa bazom podataka.";
                    }
                    JOptionPane.showMessageDialog(LoginFrm.this, poruka,
                            "Prijava nije uspela", JOptionPane.ERROR_MESSAGE);
                    txtLozinka.requestFocusInWindow();
                }
            }
        };
        zadatak.execute();
    }
    private void otvoriPocetnu() {
        new FrmMain().setVisible(true);
        this.dispose();
    }

    private String proveriPrijavu(String identifikator, char[] lozinka) throws Exception {
    String sql = "SELECT korisnik_id, korisnicko_ime, ime, prezime, naziv_organizacije, lozinka_hash, "
            + "status, uloga, je_donator, je_primalac "
            + "FROM korisnik WHERE korisnicko_ime = ? OR email = ? LIMIT 1";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, identifikator);
            ps.setString(2, identifikator);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !proveriLozinku(lozinka, rs.getString("lozinka_hash"))) {
                    throw new Exception("Pogresno korisnicko ime ili lozinka.");
                }

                String status = rs.getString("status");
                    if (!"aktivan".equals(status)) {
                    if ("na_cekanju".equals(status)) throw new Exception("Vas nalog jos ceka odobrenje administratora.");
                    if ("odbijen".equals(status))    throw new Exception("Vas zahtev za registraciju je odbijen.");
                    throw new Exception("Vas nalog je blokiran. Obratite se administratoru.");
                }

                int id = rs.getInt("korisnik_id");
                String ime = rs.getString("ime");
                String prezime = rs.getString("prezime");
                String naziv = rs.getString("naziv_organizacije");

                try (PreparedStatement ps2 = c.prepareStatement(
                        "UPDATE korisnik SET datum_poslednje_prijave = NOW() WHERE korisnik_id = ?")) {
                    ps2.setInt(1, id);
                    ps2.executeUpdate();
                }

                String prikaz = (naziv != null && !naziv.isBlank()) ? naziv : ime + " " + prezime;

                Sesija.prijavi(id, rs.getString("korisnicko_ime"), prikaz,
                        "administrator".equals(rs.getString("uloga")),
                        rs.getBoolean("je_donator"), rs.getBoolean("je_primalac"));

                return prikaz;
            }
        } catch (SQLException ex) {
            throw new Exception("Greska pri radu sa bazom podataka. Proverite da li je MySQL pokrenut.", ex);
        }
    }

    private boolean proveriLozinku(char[] lozinka, String sacuvano) {
        if (lozinka == null || sacuvano == null) {
            return false;
        }

        String[] delovi = sacuvano.split("\\$");
        if (delovi.length != 4 || !"PBKDF2".equals(delovi[0])) {
            return false;
        }

        try {
            int iteracije = Integer.parseInt(delovi[1]);
            byte[] salt = Base64.getDecoder().decode(delovi[2]);
            byte[] ocekivani = Base64.getDecoder().decode(delovi[3]);
            PBEKeySpec spec = new PBEKeySpec(lozinka, salt, iteracije, ocekivani.length * 8);
            byte[] dobijeni;
            try {
                dobijeni = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
            } finally {
                spec.clearPassword();
            }
            return MessageDigest.isEqual(ocekivani, dobijeni);
        } catch (IllegalArgumentException | GeneralSecurityException ex) {
            return false;
        }
    }

    private void postaviZauzeto(boolean zauzeto) {
        txtKorisnickoIme.setEnabled(!zauzeto);
        txtLozinka.setEnabled(!zauzeto);
        btnPrijava.setEnabled(!zauzeto);
        btnPrijava.setText(zauzeto ? "Prijava..." : "Prijavi se");
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnPrijava;
    private javax.swing.JButton btnRegistracija;
    private javax.swing.JCheckBox chkPrikazi;
    private javax.swing.JLabel lbl1;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblLozinka;
    private javax.swing.JLabel lblNaslov;
    private javax.swing.JLabel lblPodnaslov;
    private javax.swing.JTextField txtKorisnickoIme;
    private javax.swing.JPasswordField txtLozinka;
    // End of variables declaration//GEN-END:variables
}
