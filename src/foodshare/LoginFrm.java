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
        setTitle("FoodShare - Prijava");
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnPrijava);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblLogo = new javax.swing.JLabel();
        lblSlogan = new javax.swing.JLabel();
        lblNaslov = new javax.swing.JLabel();
        lblPodnaslov = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblLozinka = new javax.swing.JLabel();
        txtKorisnickoIme = new javax.swing.JTextField();
        txtLozinka = new javax.swing.JPasswordField();
        btnPrijava = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setPreferredSize(new java.awt.Dimension(800, 550));

        lblLogo.setFont(new java.awt.Font("Segoe UI Emoji", 0, 18));
        lblLogo.setText("FoodShare");

        lblSlogan.setText("DONIRAJ. PODELI. POMOZI.");

        lblNaslov.setFont(new java.awt.Font("Segoe UI", 0, 18));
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

        btnPrijava.setFont(new java.awt.Font("Segoe UI Historic", 0, 14));
        btnPrijava.setText("Prijavi se");
        btnPrijava.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrijavaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(layout.createSequentialGroup()
                            .addContainerGap()
                            .addComponent(lblNaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 174, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(263, 263, 263)
                                .addComponent(lblSlogan, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(282, 282, 282)
                                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(224, 224, 224)
                        .addComponent(lblPodnaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 239, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(51, 51, 51)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(0, 115, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, 467, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKorisnickoIme, javax.swing.GroupLayout.PREFERRED_SIZE, 463, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(121, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(215, 215, 215)
                .addComponent(btnPrijava, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSlogan)
                .addGap(18, 18, 18)
                .addComponent(lblNaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPodnaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblEmail)
                .addGap(8, 8, 8)
                .addComponent(txtKorisnickoIme, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblLozinka)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtLozinka, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnPrijava)
                .addContainerGap(11, Short.MAX_VALUE))
        );

        lblLogo.getAccessibleContext().setAccessibleName("FoodShare");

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
                    String poruka = get();
                    JOptionPane.showMessageDialog(LoginFrm.this, poruka,
                            "Prijava", JOptionPane.INFORMATION_MESSAGE);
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

    private String proveriPrijavu(String identifikator, char[] lozinka) throws Exception {
        String sql = "SELECT korisnik_id, ime, prezime, naziv_organizacije, lozinka_hash, status "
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
                if ("na_cekanju".equals(status)) {
                    throw new Exception("Vas nalog jos ceka odobrenje administratora.");
                }
                if ("blokiran".equals(status)) {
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
                return "Uspesna prijava. Dobrodosli, " + prikaz + ".";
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
    private javax.swing.JLabel lblNaslov;
    private javax.swing.JLabel lblPodnaslov;
    private javax.swing.JPasswordField txtLozinka;
    private javax.swing.JTextField txtKorisnickoIme;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblSlogan;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblLozinka;
    // End of variables declaration//GEN-END:variables
}
