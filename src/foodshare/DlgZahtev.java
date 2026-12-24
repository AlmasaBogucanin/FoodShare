/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package foodshare;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Admin
 */
public class DlgZahtev extends javax.swing.JDialog {

    private final List<Ponuda> ponude = new ArrayList<>();
    private boolean poslat;

    private record Ponuda(int id, int donatorId, String naziv, BigDecimal preostalo,
            String jedinica, String donator) {

        String prikaz() {
            return naziv + " (" + formatBroj(preostalo)
                    + (jedinica.isEmpty() ? "" : " " + jedinica)
                    + ", " + donator + ")";
        }
    }

    /**
     * Creates new form DlgZahtev
     */
    public DlgZahtev(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        ukrasi();
        getRootPane().setDefaultButton(btnPosalji);
        btnOtkazi.addActionListener(e -> dispose());
        btnPosalji.addActionListener(e -> posalji());
    }

    private void ukrasi() {
        UI.stilDugme(btnOtkazi, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnPosalji, UI.STIL_PRIMARNO);
    }

    boolean pripremi() {
        String sql = "SELECT v.ponuda_hrane_id, v.naziv, v.preostala_kolicina, v.jedinica_mere, "
                + "v.donator_id, v.donator FROM v_dostupne_ponude v "
                + "WHERE v.donator_id <> ? "
                + "AND NOT EXISTS (SELECT 1 FROM zahtev z WHERE z.ponuda_hrane_id = v.ponuda_hrane_id "
                + "AND z.primalac_id = ? AND z.status IN ('na_cekanju', 'prihvacen')) "
                + "ORDER BY v.naziv";
        try (Connection c = Konekcija.otvori(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Sesija.getId());
            ps.setInt(2, Sesija.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ponude.add(new Ponuda(rs.getInt("ponuda_hrane_id"), rs.getInt("donator_id"),
                            vrednost(rs.getString("naziv")), rs.getBigDecimal("preostala_kolicina"),
                            vrednost(rs.getString("jedinica_mere")), vrednost(rs.getString("donator"))));
                }
            }
        } catch (SQLException ex) {
            poruka("Greška pri učitavanju dostupnih ponuda: " + ex.getMessage());
            return false;
        }
        if (ponude.isEmpty()) {
            poruka("Nema dostupnih ponuda za novi zahtev.");
            return false;
        }
        for (Ponuda p : ponude) {
            cmbPonuda.addItem(p.prikaz());
        }
        cmbPonuda.addActionListener(e -> azurirajInfo());
        azurirajInfo();
        return true;
    }

    boolean jePoslat() {
        return poslat;
    }

    private void azurirajInfo() {
        int i = cmbPonuda.getSelectedIndex();
        if (i < 0 || i >= ponude.size()) {
            lblJedinicaMere.setText("-");
            lblInfoPonude.setText("Izaberite ponudu za prikaz dostupne količine i donatora.");
            return;
        }
        Ponuda p = ponude.get(i);
        String jedinica = p.jedinica().isEmpty() ? "" : " " + p.jedinica();
        lblJedinicaMere.setText(p.jedinica().isEmpty() ? "-" : p.jedinica());
        lblInfoPonude.setText("Dostupno: " + formatBroj(p.preostalo()) + jedinica
                + "  |  Donator: " + p.donator());
    }

    private void posalji() {
        int i = cmbPonuda.getSelectedIndex();
        if (i < 0) {
            poruka("Izaberite ponudu.");
            return;
        }
        BigDecimal kolicina = parsirajKolicinu(txtKolicina.getText());
        if (kolicina == null) {
            poruka("Količina mora biti broj veći od 0.");
            return;
        }
        Ponuda p = ponude.get(i);
        if (kolicina.compareTo(p.preostalo()) > 0) {
            poruka("Tražena količina je veća od preostale količine.");
            return;
        }
        String napomena = txtNapomena.getText().trim();
        String insert = "INSERT INTO zahtev (ponuda_hrane_id, primalac_id, trazena_kolicina, napomena) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection c = Konekcija.otvori(); PreparedStatement ps = c.prepareStatement(insert)) {
            ps.setInt(1, p.id());
            ps.setInt(2, Sesija.getId());
            ps.setBigDecimal(3, kolicina);
            ps.setString(4, napomena.isEmpty() ? null : napomena);
            ps.executeUpdate();
        } catch (SQLException ex) {
            poruka("Greška pri slanju zahteva: " + ex.getMessage());
            return;
        }
        try {
            Evidencija.upisi("Zahtev", "Poslat zahtev za ponudu #" + p.id());
        } catch (SQLException ex) {
        }
        try {
            Obavestenja.upisi(p.donatorId(), "Novi zahtev za ponudu \"" + p.naziv()
                    + "\" od " + Sesija.getNaziv() + ".");
        } catch (SQLException ex) {
        }
        poslat = true;
        poruka("Zahtev je poslat.");
        dispose();
    }

    private BigDecimal parsirajKolicinu(String tekst) {
        String ocisceno = tekst.trim().replace(',', '.');
        if (!ocisceno.matches("\\d+(\\.\\d{1,2})?")) {
            return null;
        }
        BigDecimal broj = new BigDecimal(ocisceno);
        return broj.compareTo(BigDecimal.ZERO) > 0 ? broj : null;
    }

    private static String formatBroj(BigDecimal broj) {
        return broj == null ? "" : broj.stripTrailingZeros().toPlainString();
    }

    private static String vrednost(String tekst) {
        return tekst == null ? "" : tekst;
    }

    private void poruka(String tekst) {
        JOptionPane.showMessageDialog(isShowing() ? this : getOwner(), tekst);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNaslovForme = new javax.swing.JLabel();
        lblPodnaslov = new javax.swing.JLabel();
        pnlForma = new javax.swing.JPanel();
        lblPonuda = new javax.swing.JLabel();
        cmbPonuda = new javax.swing.JComboBox<>();
        lblInfoPonude = new javax.swing.JLabel();
        lblKolicina = new javax.swing.JLabel();
        pnlKolicina = new javax.swing.JPanel();
        txtKolicina = new javax.swing.JTextField();
        lblJedinicaMere = new javax.swing.JLabel();
        lblNapomena = new javax.swing.JLabel();
        scrNapomena = new javax.swing.JScrollPane();
        txtNapomena = new javax.swing.JTextArea();
        pnlDugmad = new javax.swing.JPanel();
        btnOtkazi = new javax.swing.JButton();
        btnPosalji = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Novi zahtev");
        setPreferredSize(new java.awt.Dimension(580, 560));
        setResizable(false);

        lblNaslovForme.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        lblNaslovForme.setForeground(new java.awt.Color(31, 41, 55));
        lblNaslovForme.setText("Novi zahtev");

        lblPodnaslov.setForeground(new java.awt.Color(107, 114, 128));
        lblPodnaslov.setText("Pošalji zahtev za dostupnu ponudu");

        lblPonuda.setText("Ponuda:");

        lblInfoPonude.setText("Izaberite ponudu za prikaz dostupne količine i donatora.");

        lblKolicina.setText("Tražena količina: ");

        pnlKolicina.setOpaque(false);

        txtKolicina.setToolTipText("Unesite broj veći od 0 (5 ili 2,5...)");

        lblJedinicaMere.setText("-");

        javax.swing.GroupLayout pnlKolicinaLayout = new javax.swing.GroupLayout(pnlKolicina);
        pnlKolicina.setLayout(pnlKolicinaLayout);
        pnlKolicinaLayout.setHorizontalGroup(
            pnlKolicinaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKolicinaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(txtKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblJedinicaMere, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(91, Short.MAX_VALUE))
        );
        pnlKolicinaLayout.setVerticalGroup(
            pnlKolicinaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKolicinaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJedinicaMere, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE))
            .addComponent(txtKolicina)
        );

        lblNapomena.setText("Napomena (opciono): ");

        txtNapomena.setColumns(20);
        txtNapomena.setLineWrap(true);
        txtNapomena.setRows(3);
        txtNapomena.setWrapStyleWord(true);

        scrNapomena.setViewportView(txtNapomena);

        javax.swing.GroupLayout pnlFormaLayout = new javax.swing.GroupLayout(pnlForma);
        pnlForma.setLayout(pnlFormaLayout);
        pnlFormaLayout.setHorizontalGroup(
            pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormaLayout.createSequentialGroup()
                .addGroup(pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlFormaLayout.createSequentialGroup()
                        .addContainerGap(22, Short.MAX_VALUE)
                        .addGroup(pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblKolicina)
                            .addComponent(lblNapomena)
                            .addComponent(scrNapomena, javax.swing.GroupLayout.PREFERRED_SIZE, 469, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(35, 35, 35))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlFormaLayout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addGroup(pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlFormaLayout.createSequentialGroup()
                                .addComponent(lblPonuda)
                                .addGap(27, 27, 27)
                                .addComponent(cmbPonuda, javax.swing.GroupLayout.PREFERRED_SIZE, 226, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(lblInfoPonude))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlFormaLayout.setVerticalGroup(
            pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormaLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addGroup(pnlFormaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPonuda)
                    .addComponent(cmbPonuda, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblInfoPonude)
                .addGap(31, 31, 31)
                .addComponent(lblKolicina)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlKolicina, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(lblNapomena)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrNapomena, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        btnOtkazi.setText("Otkaži");

        btnPosalji.setText("Pošalji zahtev");
        btnPosalji.setActionCommand(" ");

        javax.swing.GroupLayout pnlDugmadLayout = new javax.swing.GroupLayout(pnlDugmad);
        pnlDugmad.setLayout(pnlDugmadLayout);
        pnlDugmadLayout.setHorizontalGroup(
            pnlDugmadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDugmadLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(btnOtkazi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 29, Short.MAX_VALUE)
                .addComponent(btnPosalji, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(25, 25, 25))
        );
        pnlDugmadLayout.setVerticalGroup(
            pnlDugmadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDugmadLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addGroup(pnlDugmadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnOtkazi)
                    .addComponent(btnPosalji))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlForma, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPodnaslov)
                    .addComponent(lblNaslovForme, javax.swing.GroupLayout.PREFERRED_SIZE, 126, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(33, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(pnlDugmad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblNaslovForme)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPodnaslov)
                .addGap(18, 18, 18)
                .addComponent(pnlForma, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlDugmad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(44, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(DlgZahtev.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DlgZahtev.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DlgZahtev.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DlgZahtev.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                DlgZahtev dialog = new DlgZahtev(new javax.swing.JFrame(), true);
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
    private javax.swing.JButton btnOtkazi;
    private javax.swing.JButton btnPosalji;
    private javax.swing.JComboBox<String> cmbPonuda;
    private javax.swing.JLabel lblInfoPonude;
    private javax.swing.JLabel lblJedinicaMere;
    private javax.swing.JLabel lblKolicina;
    private javax.swing.JLabel lblNapomena;
    private javax.swing.JLabel lblNaslovForme;
    private javax.swing.JLabel lblPodnaslov;
    private javax.swing.JLabel lblPonuda;
    private javax.swing.JPanel pnlDugmad;
    private javax.swing.JPanel pnlForma;
    private javax.swing.JPanel pnlKolicina;
    private javax.swing.JScrollPane scrNapomena;
    private javax.swing.JTextArea txtNapomena;
    private javax.swing.JTextField txtKolicina;
    // End of variables declaration//GEN-END:variables
}
