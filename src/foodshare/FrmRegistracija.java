
package foodshare;
import javax.swing.JOptionPane;
import java.sql.*;



public class FrmRegistracija extends javax.swing.JFrame {

    public FrmRegistracija() {
        initComponents();
        setLocationRelativeTo(null); 
        javax.swing.JTextField[] polja = {txtImePrezime, txtNaziv, txtPIB, txtMaticni, txtAdresa,
                                      txtGrad, txtTelefon, txtEmail, txtUsername};
        for (javax.swing.JTextField p : polja) p.setText("");
        txtPassword.setText("");
        txtPotvrda.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNaslov = new javax.swing.JLabel();
        lblImePrezime = new javax.swing.JLabel();
        lblNaziv = new javax.swing.JLabel();
        lblPIB = new javax.swing.JLabel();
        lblAdresa = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtImePrezime = new javax.swing.JTextField();
        txtNaziv = new javax.swing.JTextField();
        txtPIB = new javax.swing.JTextField();
        txtAdresa = new javax.swing.JTextField();
        txtTelefon = new javax.swing.JTextField();
        txtGrad = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        txtUsername = new javax.swing.JTextField();
        txtMaticni = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        btnRegistracija = new javax.swing.JButton();
        btnNazad = new javax.swing.JButton();
        cmbUloga = new javax.swing.JComboBox<>();
        txtPassword = new javax.swing.JPasswordField();
        txtPotvrda = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(150, 30));

        lblNaslov.setFont(new java.awt.Font("Microsoft YaHei UI Light", 1, 24)); // NOI18N
        lblNaslov.setText("Registracija");

        lblImePrezime.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblImePrezime.setText("Ime i prezime");

        lblNaziv.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblNaziv.setText("Naziv organizacije");

        lblPIB.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblPIB.setText("PIB");

        lblAdresa.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        lblAdresa.setText("Adresa");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel5.setText("Grad");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel6.setText("Telefon");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel7.setText("Email");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel8.setText("ULOGA");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel9.setText("Korisničko ime");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel10.setText("Lozinka");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel11.setText("Potvrdi lozinku");

        txtImePrezime.setText("jTextField1");
        txtImePrezime.setMinimumSize(new java.awt.Dimension(150, 30));
        txtImePrezime.setPreferredSize(new java.awt.Dimension(100, 22));
        txtImePrezime.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtImePrezimeActionPerformed(evt);
            }
        });

        txtNaziv.setText("jTextField1");
        txtNaziv.setMinimumSize(new java.awt.Dimension(150, 30));
        txtNaziv.setPreferredSize(new java.awt.Dimension(100, 22));

        txtPIB.setText("jTextField1");
        txtPIB.setMinimumSize(new java.awt.Dimension(150, 30));
        txtPIB.setPreferredSize(new java.awt.Dimension(100, 22));
        txtPIB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPIBActionPerformed(evt);
            }
        });

        txtAdresa.setText("jTextField1");
        txtAdresa.setMinimumSize(new java.awt.Dimension(150, 30));
        txtAdresa.setPreferredSize(new java.awt.Dimension(100, 22));

        txtTelefon.setText("jTextField1");
        txtTelefon.setMinimumSize(new java.awt.Dimension(150, 30));
        txtTelefon.setPreferredSize(new java.awt.Dimension(100, 22));

        txtGrad.setText("jTextField1");
        txtGrad.setMinimumSize(new java.awt.Dimension(150, 30));
        txtGrad.setPreferredSize(new java.awt.Dimension(100, 22));

        txtEmail.setText("jTextField1");
        txtEmail.setMinimumSize(new java.awt.Dimension(150, 30));
        txtEmail.setPreferredSize(new java.awt.Dimension(100, 22));

        txtUsername.setText("jTextField1");
        txtUsername.setMinimumSize(new java.awt.Dimension(150, 30));
        txtUsername.setPreferredSize(new java.awt.Dimension(100, 22));

        txtMaticni.setText("jTextField1");
        txtMaticni.setMinimumSize(new java.awt.Dimension(150, 30));
        txtMaticni.setPreferredSize(new java.awt.Dimension(100, 22));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel1.setText("Maticni broj");

        btnRegistracija.setText("Registruj se");
        btnRegistracija.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistracijaActionPerformed(evt);
            }
        });

        btnNazad.setText("<--  Nazad");
        btnNazad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNazadActionPerformed(evt);
            }
        });

        cmbUloga.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Donator", "Primalac", "Oboje" }));

        txtPassword.setText("jPasswordField1");

        txtPotvrda.setText("jPasswordField2");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(btnNazad)
                .addGap(253, 253, 253)
                .addComponent(lblNaslov)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnRegistracija)
                .addGap(371, 371, 371))
            .addGroup(layout.createSequentialGroup()
                .addGap(62, 62, 62)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblPIB, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNaziv, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblImePrezime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel1)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblAdresa, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtAdresa, javax.swing.GroupLayout.DEFAULT_SIZE, 150, Short.MAX_VALUE)
                    .addComponent(txtGrad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtMaticni, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtEmail, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTelefon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNaziv, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPIB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtImePrezime, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 174, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel9)
                                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(18, 18, 18)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtPotvrda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(223, 223, 223))
                    .addComponent(cmbUloga, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNaslov, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNazad))
                .addGap(48, 48, 48)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblImePrezime, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtImePrezime, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNaziv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblPIB)
                            .addComponent(txtPIB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtMaticni, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE))
                        .addGap(5, 5, 5)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblAdresa)
                            .addComponent(txtAdresa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtGrad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTelefon, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 55, Short.MAX_VALUE)
                        .addComponent(btnRegistracija)
                        .addGap(47, 47, 47))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(txtPotvrda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(cmbUloga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtImePrezimeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtImePrezimeActionPerformed
    }//GEN-LAST:event_txtImePrezimeActionPerformed

    private void btnRegistracijaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistracijaActionPerformed
    String imePrezime = txtImePrezime.getText().trim();
    String naziv = txtNaziv.getText().trim();
    String pib = txtPIB.getText().trim();
    String maticni = txtMaticni.getText().trim();
    String adresa = txtAdresa.getText().trim();
    String grad = txtGrad.getText().trim();
    String telefon = txtTelefon.getText().trim();
    String email = txtEmail.getText().trim();
    String username = txtUsername.getText().trim();
    String lozinka = new String(txtPassword.getPassword());
    String potvrda = new String(txtPotvrda.getPassword());
    String uloga = cmbUloga.getSelectedItem().toString();

    if (imePrezime.isEmpty() || naziv.isEmpty() || adresa.isEmpty() || grad.isEmpty()
            || email.isEmpty() || username.isEmpty() || lozinka.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Popunite sva obavezna polja.");
        return;
    }
    int razmak = imePrezime.indexOf(' ');
    if (razmak < 1) {
        JOptionPane.showMessageDialog(this, "Unesite i ime i prezime.");
        return;
    }
    String ime = imePrezime.substring(0, razmak).trim();
    String prezime = imePrezime.substring(razmak + 1).trim();

    if (!pib.isEmpty() && !pib.matches("\\d{9}")) {
        JOptionPane.showMessageDialog(this, "PIB mora imati 9 cifara.");
        return;
    }
    if (!maticni.isEmpty() && !maticni.matches("\\d{8}")) {
        JOptionPane.showMessageDialog(this, "Matični broj mora imati 8 cifara.");
        return;
    }
    if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
        JOptionPane.showMessageDialog(this, "Email adresa nije ispravna.");
        return;
    }
    if (lozinka.length() < 6) {
        JOptionPane.showMessageDialog(this, "Lozinka mora imati najmanje 6 karaktera.");
        return;
    }
    if (!lozinka.equals(potvrda)) {
        JOptionPane.showMessageDialog(this, "Lozinke se ne poklapaju.");
        return;
    }

    boolean jeDonator = uloga.equals("Donator") || uloga.equals("Oboje");
    boolean jePrimalac = uloga.equals("Primalac") || uloga.equals("Oboje");

    String sql = "INSERT INTO korisnik (korisnicko_ime, email, lozinka_hash, ime, prezime, "
            + "uloga, je_donator, je_primalac, naziv_organizacije, pib, maticni_broj, "
            + "telefon, adresa, grad, status) "
            + "VALUES (?,?,?,?,?,'organizacija',?,?,?,?,?,?,?,?,'na_cekanju')";

    try (Connection con = Konekcija.otvori();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, username);
        ps.setString(2, email);
        ps.setString(3, Lozinka.hesuj(lozinka));
        ps.setString(4, ime);
        ps.setString(5, prezime);
        ps.setBoolean(6, jeDonator);
        ps.setBoolean(7, jePrimalac);
        ps.setString(8, naziv);
        ps.setString(9, pib.isEmpty() ? null : pib);
        ps.setString(10, maticni.isEmpty() ? null : maticni);
        ps.setString(11, telefon.isEmpty() ? null : telefon);
        ps.setString(12, adresa);
        ps.setString(13, grad);
        ps.executeUpdate();
        
        try (PreparedStatement ob = con.prepareStatement(
                "INSERT INTO obavestenje (korisnik_id, poruka) "
              + "SELECT korisnik_id, ? FROM korisnik WHERE uloga = 'administrator' AND status = 'aktivan'")) {
            ob.setString(1, "Nova registracija: " + naziv + " (" + uloga + ") čeka odobrenje.");
            ob.executeUpdate();
        }

        JOptionPane.showMessageDialog(this,
                "Registracija uspešna. Sačekajte odobrenje administratora.");
        new LoginFrm().setVisible(true);
        this.dispose();

    } catch (SQLIntegrityConstraintViolationException ex) {
        String m = String.valueOf(ex.getMessage());
        String poruka;
        if (m.contains("uq_korisnik_korisnicko_ime")) poruka = "Korisničko ime je već zauzeto.";
        else if (m.contains("uq_korisnik_email")) poruka = "Email adresa je već registrovana.";
        else if (m.contains("uq_korisnik_pib")) poruka = "PIB je već registrovan.";
        else if (m.contains("uq_korisnik_maticni")) poruka = "Matični broj je već registrovan.";
        else poruka = "Podaci nisu ispravni: " + m;
        JOptionPane.showMessageDialog(this, poruka);
    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this, "Greška: " + ex.getMessage());
    }


    }//GEN-LAST:event_btnRegistracijaActionPerformed

    private void btnNazadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNazadActionPerformed
   
    }//GEN-LAST:event_btnNazadActionPerformed

    private void txtPIBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPIBActionPerformed

    }//GEN-LAST:event_txtPIBActionPerformed


    public static void main(String args[]) {
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmRegistracija.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmRegistracija.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmRegistracija.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmRegistracija.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

            java.awt.EventQueue.invokeLater(() -> {
                new FrmRegistracija().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNazad;
    private javax.swing.JButton btnRegistracija;
    private javax.swing.JComboBox<String> cmbUloga;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblAdresa;
    private javax.swing.JLabel lblImePrezime;
    private javax.swing.JLabel lblNaslov;
    private javax.swing.JLabel lblNaziv;
    private javax.swing.JLabel lblPIB;
    private javax.swing.JTextField txtAdresa;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGrad;
    private javax.swing.JTextField txtImePrezime;
    private javax.swing.JTextField txtMaticni;
    private javax.swing.JTextField txtNaziv;
    private javax.swing.JTextField txtPIB;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JPasswordField txtPotvrda;
    private javax.swing.JTextField txtTelefon;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
