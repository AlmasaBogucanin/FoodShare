package foodshare;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PnlPonude extends javax.swing.JPanel implements Refresh {

    private static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter FORMAT_DATUMA_VREME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private DefaultTableModel modelPonuda;
    private boolean ucitavamTabelu = false;
    private boolean ucitavamFiltere = false;
    private JLabel lblNemaPonuda;

    public PnlPonude() {
        initComponents();
        pripremiModel();
        izgradiUI();
        poveziDogadjaje();
        primeniUloge();
    }

    private void pripremiModel() {
        modelPonuda = new DefaultTableModel(
                new Object[]{"ID", "Naziv ponude", "Kategorija", "Količina",
                    "Rok trajanja", "Donator", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int red, int kolona) {
                return false;
            }
        };
        tblPonude.setModel(modelPonuda);
        tblPonude.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblPonude.setRowSelectionAllowed(true);

        UI.stilTabela(tblPonude);
        tblPonude.setRowHeight(44);
        tblPonude.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        tblPonude.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setText(value == null ? "" : "#" + value);
                setBorder(UI.padding(0, 12, 0, 12));
                setFont(UI.font(Font.BOLD, 12));
                if (!isSelected) {
                    setBackground(Boje.KARTICA);
                    setForeground(Boje.TEKST_SLAB);
                }
                return this;
            }
        });

        tblPonude.getColumnModel().getColumn(6).setCellRenderer(new BedzRenderer(this::badzStatusa));

        int[] sirine = {72, 300, 160, 115, 120, 210, 140};
        int[] minSirine = {64, 180, 120, 105, 105, 150, 120};
        for (int i = 0; i < sirine.length; i++) {
            var kolona = tblPonude.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirine[i]);
            kolona.setMinWidth(minSirine[i]);
        }
    }

    private void izgradiUI() {
        removeAll();
        setLayout(new BorderLayout(0, 16));
        setBackground(Boje.POZADINA);
        setBorder(UI.padding(22, 24, 24, 24));
        setPreferredSize(null);
        setMinimumSize(null);
        setMaximumSize(null);

        jLabel1.setText("Ponude hrane");
        jLabel1.setFont(UI.font(Font.BOLD, 24));
        jLabel1.setForeground(Boje.TEKST);
        jLabel2.setText("Upravljanje aktivnim ponudama i donacijama");
        jLabel2.setFont(UI.font(Font.PLAIN, 13));
        jLabel2.setForeground(Boje.TEKST_SLAB);

        JPanel pnlNaslov = new JPanel();
        pnlNaslov.setOpaque(false);
        pnlNaslov.setLayout(new BoxLayout(pnlNaslov, BoxLayout.Y_AXIS));
        jLabel1.setAlignmentX(Component.LEFT_ALIGNMENT);
        jLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlNaslov.add(jLabel1);
        pnlNaslov.add(Box.createVerticalStrut(4));
        pnlNaslov.add(jLabel2);

        JPanel pnlAkcije = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pnlAkcije.setOpaque(false);

        btnNovaPonuda.setText("+ Nova ponuda");
        btnIzmeni.setText("Izmeni");
        btnObrisi.setText("Obriši");
        btnOtkaziPonudu.setText("Otkaži ponudu");
        btnDetalji.setText("Detalji");
        btnOsvezi.setText("Osveži");

        UI.stilDugme(btnNovaPonuda, UI.STIL_PRIMARNO);
        UI.stilDugme(btnIzmeni, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnObrisi, UI.STIL_OPASNO);
        UI.stilDugme(btnOtkaziPonudu, UI.STIL_UPOZORENJE);
        UI.stilDugme(btnDetalji, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnOsvezi, UI.STIL_SEKUNDARNO);

        JButton[] akcije = {btnNovaPonuda, btnIzmeni, btnObrisi, btnOtkaziPonudu, btnDetalji, btnOsvezi};
        for (JButton dugme : akcije) {
            UI.visinaDugmeta(dugme, 36);
            pnlAkcije.add(dugme);
        }

        JPanel pnlHeader = new JPanel(new BorderLayout(16, 0));
        pnlHeader.setOpaque(false);
        pnlHeader.add(pnlNaslov, BorderLayout.WEST);
        pnlHeader.add(pnlAkcije, BorderLayout.EAST);

        ZaobljeniPanel pnlFilter = new ZaobljeniPanel(new GridBagLayout());
        pnlFilter.setBorder(UI.padding(12, 16, 12, 16));

        txtPretraga.setFont(UI.font(Font.PLAIN, 13));
        txtPretraga.putClientProperty("JTextField.placeholderText", "Pretraži po nazivu ili gradu...");
        txtPretraga.putClientProperty("JTextField.showClearButton", true);
        txtPretraga.setPreferredSize(new Dimension(280, 36));
        txtPretraga.setMinimumSize(new Dimension(200, 36));

        cmbFilterKategorija.setFont(UI.font(Font.PLAIN, 13));
        cmbFilterKategorija.setPreferredSize(new Dimension(190, 36));
        cmbFilterStatus.setFont(UI.font(Font.PLAIN, 13));
        cmbFilterStatus.setPreferredSize(new Dimension(160, 36));

        btnPretrazi.setText("Traži");
        UI.stilDugme(btnPretrazi, UI.STIL_PRIMARNO);
        UI.visinaDugmeta(btnPretrazi, 36);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 10);
        pnlFilter.add(txtPretraga, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0;
        gbc.insets = new Insets(0, 0, 0, 10);
        pnlFilter.add(cmbFilterKategorija, gbc);

        gbc.gridx = 2;
        gbc.insets = new Insets(0, 0, 0, 10);
        pnlFilter.add(cmbFilterStatus, gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        pnlFilter.add(btnPretrazi, gbc);

        ZaobljeniPanel pnlTabela = new ZaobljeniPanel(new BorderLayout(0, 10));
        pnlTabela.setBorder(UI.padding(14, 16, 12, 16));

        UI.stilSkrol(scrTabela);

        JPanel pnlPodnozje = new JPanel(new BorderLayout(10, 0));
        pnlPodnozje.setOpaque(false);
        lblPrikazano.setText("Prikazano 0 stavki");
        lblPrikazano.setFont(UI.font(Font.PLAIN, 12));
        lblPrikazano.setForeground(Boje.TEKST_SLAB);

        JLabel lblNapomena = new JLabel(Sesija.jeAdmin()
                ? "Dvoklik na red otvara izmenu"
                : "Dvoklik na red otvara detalje");
        lblNapomena.setFont(UI.font(Font.PLAIN, 12));
        lblNapomena.setForeground(Boje.TEKST_SLAB);
        pnlPodnozje.add(lblPrikazano, BorderLayout.WEST);
        pnlPodnozje.add(lblNapomena, BorderLayout.EAST);

        pnlTabela.add(scrTabela, BorderLayout.CENTER);
        pnlTabela.add(pnlPodnozje, BorderLayout.SOUTH);

        JPanel pnlSadrzaj = new JPanel(new BorderLayout(0, 16));
        pnlSadrzaj.setOpaque(false);
        pnlSadrzaj.add(pnlFilter, BorderLayout.NORTH);
        pnlSadrzaj.add(pnlTabela, BorderLayout.CENTER);

        add(pnlHeader, BorderLayout.NORTH);
        add(pnlSadrzaj, BorderLayout.CENTER);

        lblNemaPonuda = new JLabel("Nema ponuda za izabrane filtere.");
        lblNemaPonuda.setFont(UI.font(Font.PLAIN, 13));
        lblNemaPonuda.setForeground(Boje.TEKST_SLAB);
        lblNemaPonuda.setHorizontalAlignment(JLabel.CENTER);
        lblNemaPonuda.setVerticalAlignment(JLabel.TOP);
        lblNemaPonuda.setOpaque(false);
        lblNemaPonuda.setVisible(false);
        tblPonude.add(lblNemaPonuda);
        tblPonude.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                lblNemaPonuda.setBounds(0, 12, tblPonude.getWidth(), 22);
            }
        });
        lblNemaPonuda.setBounds(0, 12, tblPonude.getWidth(), 22);
    }

    private BedzRenderer.Bedz badzStatusa(Object vrednost) {
        String status = vrednost == null ? "" : String.valueOf(vrednost);
        return switch (status) {
            case "dostupna" -> new BedzRenderer.Bedz("Aktivno", Boje.ZELENA_BG, Boje.ZELENA_TX);
            case "rezervisana" -> new BedzRenderer.Bedz("Rezervisano", Boje.NARANDZ_BG, Boje.NARANDZ_TX);
            case "istice_uskoro" -> new BedzRenderer.Bedz("Ističe uskoro", Boje.CRVENA_BG, Boje.CRVENA_TX);
            case "preuzeta" -> new BedzRenderer.Bedz("Preuzeto", Boje.SIVA_BG, Boje.SIVA_TX);
            case "otkazana" -> new BedzRenderer.Bedz("Otkazano", Boje.SIVA_BG, Boje.SIVA_TX);
            case "istekla" -> new BedzRenderer.Bedz("Isteklo", Boje.CRVENA_BG, Boje.CRVENA_TX);
            default -> status.isEmpty() ? null : new BedzRenderer.Bedz(status, Boje.SIVA_BG, Boje.SIVA_TX);
        };
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrTabela = new javax.swing.JScrollPane();
        tblPonude = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        btnNovaPonuda = new javax.swing.JButton();
        btnObrisi = new javax.swing.JButton();
        btnIzmeni = new javax.swing.JButton();
        btnOtkaziPonudu = new javax.swing.JButton();
        btnDetalji = new javax.swing.JButton();
        btnOsvezi = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        lblPretraga = new javax.swing.JLabel();
        txtPretraga = new javax.swing.JTextField();
        lblFilterKategorija = new javax.swing.JLabel();
        cmbFilterKategorija = new javax.swing.JComboBox<>();
        lblFilterStatus = new javax.swing.JLabel();
        cmbFilterStatus = new javax.swing.JComboBox<>();
        btnPretrazi = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        lblPrikazano = new javax.swing.JLabel();

        setToolTipText("");
        setMaximumSize(new java.awt.Dimension(1000, 616));
        setMinimumSize(new java.awt.Dimension(1188, 616));
        setPreferredSize(new java.awt.Dimension(1350, 640));

        tblPonude.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Naziv", "Kategorija", "Količina", "Preostalo", "JM", "Rok", "Grad", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.Double.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblPonude.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        scrTabela.setViewportView(tblPonude);
        if (tblPonude.getColumnModel().getColumnCount() > 0) {
            tblPonude.getColumnModel().getColumn(0).setMinWidth(15);
            tblPonude.getColumnModel().getColumn(0).setPreferredWidth(20);
            tblPonude.getColumnModel().getColumn(0).setMaxWidth(20);
            tblPonude.getColumnModel().getColumn(2).setPreferredWidth(140);
        }

        btnNovaPonuda.setText("Nova ponuda");

        btnObrisi.setText("Obrisi");

        btnIzmeni.setText("Izmeni");

        btnOtkaziPonudu.setText("Otkazi ponudu");

        btnDetalji.setText("Detalji");

        btnOsvezi.setText("Osvezi");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(btnNovaPonuda)
                .addGap(18, 18, 18)
                .addComponent(btnIzmeni)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnObrisi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnOtkaziPonudu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDetalji)
                .addGap(18, 18, 18)
                .addComponent(btnOsvezi)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNovaPonuda)
                    .addComponent(btnObrisi)
                    .addComponent(btnIzmeni)
                    .addComponent(btnOtkaziPonudu)
                    .addComponent(btnDetalji)
                    .addComponent(btnOsvezi))
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setText("Ponude hrane");

        lblPretraga.setText("Pretraga (naziv ili grad):");

        lblFilterKategorija.setText("Kategorija:");

        lblFilterStatus.setText("Status:");

        cmbFilterStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Svi statusi", "dostupna", "rezervisana", "preuzeta", "otkazana", "istekla" }));

        btnPretrazi.setText("Traži");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(102, 102, 102));
        jLabel2.setText("Upravljanje aktivnim ponudama i donacijama");

        lblPrikazano.setText("Prikazano");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(22, 22, 22)
                                .addComponent(jLabel1))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(62, 62, 62)
                                .addComponent(lblPretraga)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtPretraga, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(54, 54, 54)
                                .addComponent(lblFilterKategorija)
                                .addGap(30, 30, 30)
                                .addComponent(cmbFilterKategorija, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(48, 48, 48)
                                .addComponent(lblFilterStatus)
                                .addGap(18, 18, 18)
                                .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnPretrazi))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(31, 31, 31)
                                .addComponent(jLabel2))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(114, 114, 114)
                                .addComponent(lblPrikazano)))
                        .addGap(0, 342, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(87, 87, 87)
                .addComponent(scrTabela, javax.swing.GroupLayout.PREFERRED_SIZE, 690, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addGap(26, 26, 26)
                .addComponent(jLabel2)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(1, 1, 1)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblPretraga)
                            .addComponent(txtPretraga, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblFilterKategorija)
                            .addComponent(cmbFilterKategorija, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblFilterStatus)
                        .addComponent(cmbFilterStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnPretrazi)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(scrTabela, javax.swing.GroupLayout.PREFERRED_SIZE, 386, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 60, Short.MAX_VALUE)
                .addComponent(lblPrikazano))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void poveziDogadjaje() {
        btnPretrazi.addActionListener(e -> ucitajPonude());
        txtPretraga.addActionListener(e -> ucitajPonude());
        cmbFilterKategorija.addActionListener(e -> {
            if (!ucitavamFiltere) {
                ucitajPonude();
            }
        });
        cmbFilterStatus.addActionListener(e -> {
            if (!ucitavamFiltere) {
                ucitajPonude();
            }
        });
        btnNovaPonuda.addActionListener(e -> novaPonuda());
        btnIzmeni.addActionListener(e -> izmeniPonudu());
        btnObrisi.addActionListener(e -> obrisi());
        btnOtkaziPonudu.addActionListener(e -> otkazi());
        btnDetalji.addActionListener(e -> prikaziDetalje());
        btnOsvezi.addActionListener(e -> refresh());

        tblPonude.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !ucitavamTabelu) {
                azurirajDugmad();
            }
        });

        tblPonude.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int red = tblPonude.rowAtPoint(e.getPoint());
                    if (red >= 0) {
                        tblPonude.setRowSelectionInterval(red, red);
                        if (Sesija.jeAdmin()) {
                            izmeniPonudu();
                        } else {
                            prikaziDetalje();
                        }
                    }
                }
            }
        });
    }

    @Override
    public void refresh() {
        if (Sesija.getId() == 0) {
            ocistiTabelu();
            primeniUloge();
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            ucitajKategorije(c);
            ucitajPonude(c);
            primeniUloge();
        } catch (SQLException ex) {
            ocistiTabelu();
            primeniUloge();
            greska("Greška pri učitavanju ponuda: " + ex.getMessage());
        }
    }

    private void ucitajKategorije(Connection c) throws SQLException {
        ucitavamFiltere = true;
        try {
            Object izabranaKategorija = cmbFilterKategorija.getSelectedItem();

            cmbFilterKategorija.removeAllItems();
            cmbFilterKategorija.addItem("Sve kategorije");

            String sql = "SELECT kategorija_hrane_id, naziv FROM kategorija_hrane "
                    + "WHERE aktivna = 1 ORDER BY naziv";

            try (PreparedStatement ps = c.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cmbFilterKategorija.addItem(rs.getString("naziv"));
                }
            }

            if (izabranaKategorija != null) {
                cmbFilterKategorija.setSelectedItem(izabranaKategorija);
            }
            if (cmbFilterKategorija.getSelectedIndex() < 0) {
                cmbFilterKategorija.setSelectedIndex(0);
            }
        } finally {
            ucitavamFiltere = false;
        }
    }

    private void ucitajPonude() {
        if (Sesija.getId() == 0) {
            ocistiTabelu();
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            ucitajPonude(c);
        } catch (SQLException ex) {
            ocistiTabelu();
            greska("Greška pri učitavanju ponuda: " + ex.getMessage());
        }
    }

    private void ucitajPonude(Connection c) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.ponuda_hrane_id, p.naziv, k.naziv AS kategorija, ")
                .append("p.kolicina, p.jedinica_mere, p.rok_upotrebe, ")
                .append("COALESCE(NULLIF(d.naziv_organizacije, ''), CONCAT(d.ime, ' ', d.prezime)) AS donator, ")
                .append("p.status ")
                .append("FROM ponuda_hrane p ")
                .append("JOIN kategorija_hrane k ON k.kategorija_hrane_id = p.kategorija_hrane_id ")
                .append("JOIN korisnik d ON d.korisnik_id = p.donator_id ")
                .append("WHERE 1=1 ");

        List<Object> parametri = new ArrayList<>();

        if (Sesija.jeAdmin()) {
            } else if (Sesija.jeDonator()) {
            sql.append("AND p.donator_id = ? ");
            parametri.add(Sesija.getId());
        } else if (Sesija.jePrimalac()) {
            sql.append("AND p.donator_id <> ? AND p.status = 'dostupna' ")
                    .append("AND p.preostala_kolicina > 0 AND p.kraj_preuzimanja > NOW() ");
            parametri.add(Sesija.getId());
        } else {
            sql.append("AND 1=0 ");
        }

        String pretraga = txtPretraga.getText().trim();
        if (!pretraga.isEmpty()) {
            sql.append("AND (p.naziv LIKE ? OR p.grad LIKE ?) ");
            parametri.add("%" + pretraga + "%");
            parametri.add("%" + pretraga + "%");
        }

        if (cmbFilterKategorija.getSelectedIndex() > 0) {
            sql.append("AND k.naziv = ? ");
            parametri.add(cmbFilterKategorija.getSelectedItem());
        }

        if (cmbFilterStatus.getSelectedIndex() > 0) {
            sql.append("AND p.status = ? ");
            parametri.add(cmbFilterStatus.getSelectedItem());
        }

        sql.append("ORDER BY p.datum_objave DESC, p.ponuda_hrane_id DESC");

        ucitavamTabelu = true;
        try {
            modelPonuda.setRowCount(0);

            try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
                for (int i = 0; i < parametri.size(); i++) {
                    ps.setObject(i + 1, parametri.get(i));
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        java.sql.Date rok = rs.getDate("rok_upotrebe");
                        String status = rs.getString("status");
                        String jedinica = vrednost(rs.getString("jedinica_mere"));
                        String kolicina = formatBroj(rs.getBigDecimal("kolicina"));

                        modelPonuda.addRow(new Object[]{
                            rs.getInt("ponuda_hrane_id"),
                            vrednost(rs.getString("naziv")),
                            vrednost(rs.getString("kategorija")),
                            jedinica.isEmpty() ? kolicina : kolicina + " " + jedinica,
                            formatDatum(rok),
                            vrednost(rs.getString("donator")),
                            prikazStatusa(status, rok)
                        });
                    }
                }
            }
        } finally {
            ucitavamTabelu = false;
        }

        tblPonude.clearSelection();
        lblPrikazano.setText("Prikazano " + modelPonuda.getRowCount() + " stavki");
        azurirajPraznoStanje();
        azurirajDugmad();
    }

    private String prikazStatusa(String status, java.sql.Date rok) {
        if ("dostupna".equals(status) && rok != null) {
            LocalDate danas = LocalDate.now();
            LocalDate rokDan = rok.toLocalDate();
            if (rokDan.isBefore(danas)) {
                return "istekla";
            }
            if (!rokDan.isAfter(danas.plusDays(2))) {
                return "istice_uskoro";
            }
        }
        return status == null ? "" : status;
    }

    private void azurirajPraznoStanje() {
        if (lblNemaPonuda != null) {
            lblNemaPonuda.setVisible(modelPonuda.getRowCount() == 0);
        }
    }

    private void novaPonuda() {
        if (!Sesija.jeDonator()) {
            greska("Samo donator može da kreira ponudu.");
            return;
        }
        otvoriDijalogPonude(null);
    }

    private void otvoriDijalogPonude(Integer id) {
        java.awt.Frame vlasnik = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
        DlgPonuda dlg = new DlgPonuda(vlasnik, true);
        dlg.postaviPonudu(id);
        dlg.setLocationRelativeTo(vlasnik);
        dlg.setVisible(true);
        if (dlg.jeSacuvano()) {
            refresh();
        }
    }

    private void izmeniPonudu() {
        if (!Sesija.jeAdmin()) {
            greska("Samo administrator može da menja ponudu.");
            return;
        }
        int id = izabraniId();
        if (id <= 0) {
            greska("Izaberite ponudu u tabeli.");
            return;
        }
        otvoriDijalogPonude(id);
    }

    private void prikaziDetalje() {
        int id = izabraniId();
        if (id <= 0) {
            greska("Izaberite ponudu u tabeli.");
            return;
        }

        String sql = "SELECT p.*, k.naziv AS kategorija, "
                + "COALESCE(NULLIF(d.naziv_organizacije, ''), CONCAT(d.ime, ' ', d.prezime)) AS donator "
                + "FROM ponuda_hrane p "
                + "JOIN kategorija_hrane k ON k.kategorija_hrane_id = p.kategorija_hrane_id "
                + "JOIN korisnik d ON d.korisnik_id = p.donator_id "
                + "WHERE p.ponuda_hrane_id = ?";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    greska("Ponuda nije pronađena.");
                    return;
                }

                String jedinica = vrednost(rs.getString("jedinica_mere"));
                StringBuilder tekst = new StringBuilder();
                tekst.append("Naziv: ").append(vrednost(rs.getString("naziv"))).append("\n");
                tekst.append("Kategorija: ").append(vrednost(rs.getString("kategorija"))).append("\n");
                tekst.append("Količina: ").append(formatBroj(rs.getBigDecimal("kolicina")))
                        .append(" ").append(jedinica).append("\n");
                tekst.append("Preostalo: ").append(formatBroj(rs.getBigDecimal("preostala_kolicina")))
                        .append(" ").append(jedinica).append("\n");
                tekst.append("Status: ").append(vrednost(rs.getString("status"))).append("\n");
                tekst.append("Donator: ").append(vrednost(rs.getString("donator"))).append("\n");
                tekst.append("Rok upotrebe: ").append(formatDatum(rs.getDate("rok_upotrebe"))).append("\n");
                tekst.append("Termin preuzimanja: ").append(formatTimestamp(rs.getTimestamp("pocetak_preuzimanja")))
                        .append(" - ").append(formatTimestamp(rs.getTimestamp("kraj_preuzimanja"))).append("\n");
                tekst.append("Grad: ").append(vrednost(rs.getString("grad"))).append("\n");
                tekst.append("Adresa preuzimanja: ").append(vrednost(rs.getString("adresa_preuzimanja"))).append("\n");
                tekst.append("Uslovi čuvanja: ").append(vrednost(rs.getString("uslovi_cuvanja"))).append("\n");
                tekst.append("Opis: ").append(vrednost(rs.getString("opis"))).append("\n");
                tekst.append("Datum objave: ").append(formatTimestamp(rs.getTimestamp("datum_objave")));

                java.awt.Frame vlasnik = (java.awt.Frame) SwingUtilities.getWindowAncestor(this);
                DlgDetalji dlg = new DlgDetalji(vlasnik, true);
                dlg.postaviDetalje("Ponuda #" + id, tekst.toString());
                dlg.setLocationRelativeTo(this);
                dlg.setVisible(true);
            }
        } catch (SQLException ex) {
            greska("Greška pri učitavanju detalja: " + ex.getMessage());
        }
    }

    private String formatBroj(java.math.BigDecimal broj) {
        return broj == null ? "" : broj.stripTrailingZeros().toPlainString();
    }

    private String formatTimestamp(Timestamp vreme) {
        return vreme == null ? "" : vreme.toLocalDateTime().format(FORMAT_DATUMA_VREME);
    }

    private String vrednost(String tekst) {
        return tekst == null ? "" : tekst;
    }

    private void primeniUloge() {
        boolean admin = Sesija.jeAdmin();
        boolean donator = Sesija.jeDonator();

        btnNovaPonuda.setVisible(donator);
        btnIzmeni.setVisible(admin);
        btnObrisi.setVisible(admin);
        btnOtkaziPonudu.setVisible(admin);

        azurirajDugmad();
    }

    private void azurirajDugmad() {
        boolean izabrano = tblPonude.getSelectedRow() >= 0;
        boolean admin = Sesija.jeAdmin();

        btnIzmeni.setEnabled(admin && izabrano);
        btnObrisi.setEnabled(admin && izabrano);
        btnOtkaziPonudu.setEnabled(admin && izabrano);
        btnDetalji.setEnabled(izabrano);
    }

    private void obrisi() {
        if (!Sesija.jeAdmin()) {
            return;
        }

        int id = izabraniId();
        if (id <= 0) {
            greska("Izaberite ponudu u tabeli.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Obrisati ponudu #" + id + "?",
                "Brisanje", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            if (upitBroj(c, "SELECT COUNT(*) FROM zahtev WHERE ponuda_hrane_id = ?", id) > 0) {
                poruka("Ponuda ima zahteve i ne može se obrisati.\n"
                        + "Koristi dugme \"Otkaži ponudu\".");
                return;
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM ponuda_hrane WHERE ponuda_hrane_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException ex) {
            greska("Greška pri brisanju: " + ex.getMessage());
            return;
        }

        try {
            Evidencija.upisi("Ponuda", "Obrisana ponuda #" + id);
        } catch (SQLException ex) {
        }

        poruka("Ponuda je obrisana.");
        refresh();
    }

    private void otkazi() {
        if (!Sesija.jeAdmin()) {
            return;
        }

        int id = izabraniId();
        if (id <= 0) {
            greska("Izaberite ponudu u tabeli.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Otkazati ponudu #" + id + "?",
                "Otkazivanje", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            String status = statusPonude(c, id);
            if (!"dostupna".equals(status) && !"rezervisana".equals(status)) {
                poruka("Ponuda je već otkazana, istekla ili preuzeta.");
                return;
            }

            if (upitBroj(c, "SELECT COUNT(*) FROM zahtev WHERE ponuda_hrane_id = ? "
                    + "AND status = 'prihvacen'", id) > 0) {
                poruka("Ponuda ima prihvaćene zahteve.");
                return;
            }

            try (CallableStatement cs = c.prepareCall("{call sp_otkazi_ponudu(?)}")) {
                cs.setInt(1, id);
                cs.execute();
            }
        } catch (SQLException ex) {
            greska("Greška pri otkazivanju: " + ex.getMessage());
            return;
        }

        try {
            Evidencija.upisi("Ponuda", "Otkazana ponuda #" + id);
        } catch (SQLException ex) {
        }

        poruka("Ponuda je otkazana.");
        refresh();
    }

    private String statusPonude(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT status FROM ponuda_hrane WHERE ponuda_hrane_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("status") : null;
            }
        }
    }

    private long upitBroj(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private int izabraniId() {
        int red = tblPonude.getSelectedRow();
        return red < 0 ? 0 : Integer.parseInt(String.valueOf(tblPonude.getValueAt(red, 0)));
    }

    private void ocistiTabelu() {
        ucitavamTabelu = true;
        try {
            modelPonuda.setRowCount(0);
        } finally {
            ucitavamTabelu = false;
        }
        lblPrikazano.setText("Prikazano 0 stavki");
        azurirajPraznoStanje();
        azurirajDugmad();
    }

    private String formatDatum(java.sql.Date datum) {
        return datum == null ? "" : datum.toLocalDate().format(FORMAT_DATUMA);
    }

    private void poruka(String tekst) {
        JOptionPane.showMessageDialog(this, tekst);
    }

    private void greska(String tekst) {
        JOptionPane.showMessageDialog(this, tekst, "Greška", JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDetalji;
    private javax.swing.JButton btnIzmeni;
    private javax.swing.JButton btnNovaPonuda;
    private javax.swing.JButton btnObrisi;
    private javax.swing.JButton btnOsvezi;
    private javax.swing.JButton btnOtkaziPonudu;
    private javax.swing.JButton btnPretrazi;
    private javax.swing.JComboBox<String> cmbFilterKategorija;
    private javax.swing.JComboBox<String> cmbFilterStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblFilterKategorija;
    private javax.swing.JLabel lblFilterStatus;
    private javax.swing.JLabel lblPretraga;
    private javax.swing.JLabel lblPrikazano;
    private javax.swing.JScrollPane scrTabela;
    private javax.swing.JTable tblPonude;
    private javax.swing.JTextField txtPretraga;
    // End of variables declaration//GEN-END:variables
}
