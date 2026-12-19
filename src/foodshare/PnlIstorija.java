package foodshare;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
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
    private final JTable tblObavestenja = new JTable(modelObavestenja);
    private final JLabel lblNemaObavestenja = new JLabel("Nema obaveštenja");
    private final PilulaLabel bedzNeprocitanih = new PilulaLabel();
    private final JCheckBox chkSamoNeprocitana = new JCheckBox("Samo nepročitana");
    private final JButton btnOznaciProcitano = new JButton("Označi pročitano");
    private final JButton btnOznaciSveProcitano = new JButton("Označi sve pročitano");
    private final JButton btnObrisiObavestenje = new JButton("Obriši obaveštenje");

    private final DefaultTableModel modelAktivnosti = new DefaultTableModel(
            new Object[]{"Datum", "Korisnik", "Akcija", "Opis"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblAktivnosti = new JTable(modelAktivnosti);
    private final JLabel lblNemaAktivnosti = new JLabel("Nema aktivnosti");

    private final JButton btnOsvezi = new JButton("Osveži");
    private boolean greskaPrikazana;

    public PnlIstorija() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Boje.POZADINA);
        setBorder(UI.padding(18, 22, 18, 22));
        setPreferredSize(null);
        setMinimumSize(null);
        setMaximumSize(null);

        add(izgradiZaglavlje(), BorderLayout.NORTH);

        JPanel sadrzaj = new JPanel(new GridLayout(2, 1, 0, 14));
        sadrzaj.setOpaque(false);
        sadrzaj.add(izgradiObavestenja());
        sadrzaj.add(izgradiAktivnosti());
        add(sadrzaj, BorderLayout.CENTER);

        btnOsvezi.addActionListener(e -> refresh());
        chkSamoNeprocitana.addActionListener(e -> refresh());
        btnOznaciProcitano.addActionListener(e -> oznaciProcitano());
        btnOznaciSveProcitano.addActionListener(e -> oznaciSveProcitano());
        btnObrisiObavestenje.addActionListener(e -> obrisiObavestenje());
    }

    private JPanel izgradiZaglavlje() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);

        JPanel lijevo = new JPanel();
        lijevo.setOpaque(false);
        lijevo.setLayout(new javax.swing.BoxLayout(lijevo, javax.swing.BoxLayout.Y_AXIS));

        JLabel lblNaslov = new JLabel("Istorija");
        lblNaslov.setFont(UI.font(Font.BOLD, 24));
        lblNaslov.setForeground(Boje.TEKST);
        lblNaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPodnaslov = new JLabel("Obaveštenja i evidencija aktivnosti na platformi");
        lblPodnaslov.setFont(UI.font(Font.PLAIN, 13));
        lblPodnaslov.setForeground(Boje.TEKST_SLAB);
        lblPodnaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        lijevo.add(lblNaslov);
        lijevo.add(javax.swing.Box.createVerticalStrut(4));
        lijevo.add(lblPodnaslov);

        JPanel desno = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        desno.setOpaque(false);
        UI.stilDugme(btnOsvezi, UI.STIL_SEKUNDARNO);
        UI.visinaDugmeta(btnOsvezi, 34);
        desno.add(btnOsvezi);

        pnl.add(lijevo, BorderLayout.WEST);
        pnl.add(desno, BorderLayout.EAST);
        return pnl;
    }

    private ZaobljeniPanel izgradiObavestenja() {
        ZaobljeniPanel kartica = new ZaobljeniPanel(new BorderLayout(0, 8));
        kartica.setBorder(UI.padding(12, 16, 10, 16));

        JPanel zaglavlje = new JPanel(new BorderLayout(8, 0));
        zaglavlje.setOpaque(false);

        JPanel lijevo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lijevo.setOpaque(false);
        JLabel lblNaslov = new JLabel("Obaveštenja");
        lblNaslov.setFont(UI.font(Font.BOLD, 15));
        lblNaslov.setForeground(Boje.TEKST);
        bedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
        lijevo.add(lblNaslov);
        lijevo.add(bedzNeprocitanih);

        JPanel desno = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        desno.setOpaque(false);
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

        desno.add(chkSamoNeprocitana);
        desno.add(btnOznaciProcitano);
        desno.add(btnOznaciSveProcitano);
        desno.add(btnObrisiObavestenje);

        zaglavlje.add(lijevo, BorderLayout.WEST);
        zaglavlje.add(desno, BorderLayout.EAST);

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

        JScrollPane scr = new JScrollPane(tblObavestenja);
        UI.stilSkrol(scr);
        postaviPoruku(tblObavestenja, lblNemaObavestenja);

        kartica.add(zaglavlje, BorderLayout.NORTH);
        kartica.add(scr, BorderLayout.CENTER);
        return kartica;
    }

    private ZaobljeniPanel izgradiAktivnosti() {
        ZaobljeniPanel kartica = new ZaobljeniPanel(new BorderLayout(0, 8));
        kartica.setBorder(UI.padding(12, 16, 10, 16));

        JPanel zaglavlje = new JPanel(new BorderLayout(8, 0));
        zaglavlje.setOpaque(false);

        JLabel lblNaslov = new JLabel("Aktivnosti");
        lblNaslov.setFont(UI.font(Font.BOLD, 15));
        lblNaslov.setForeground(Boje.TEKST);

        JLabel lblInfo = new JLabel("Poslednjih 50 zapisa");
        lblInfo.setFont(UI.font(Font.PLAIN, 12));
        lblInfo.setForeground(Boje.TEKST_SLAB);

        zaglavlje.add(lblNaslov, BorderLayout.WEST);
        zaglavlje.add(lblInfo, BorderLayout.EAST);

        UI.stilTabela(tblAktivnosti);
        tblAktivnosti.setRowHeight(40);
        tblAktivnosti.setToolTipText("Dvoklik za detalje");
        int[] sirine = {150, 170, 150, 560};
        int[] minSirine = {130, 110, 110, 200};
        for (int i = 0; i < sirine.length; i++) {
            var kolona = tblAktivnosti.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirine[i]);
            kolona.setMinWidth(minSirine[i]);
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

        JScrollPane scr = new JScrollPane(tblAktivnosti);
        UI.stilSkrol(scr);
        postaviPoruku(tblAktivnosti, lblNemaAktivnosti);

        kartica.add(zaglavlje, BorderLayout.NORTH);
        kartica.add(scr, BorderLayout.CENTER);
        return kartica;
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
            bedzNeprocitanih.postavi(String.valueOf(neprocitanih), Boje.CRVENA_BG, Boje.CRVENA_TX);
            bedzNeprocitanih.setToolTipText("Broj nepročitanih obaveštenja");
        } else {
            bedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
            bedzNeprocitanih.setToolTipText("Nema nepročitanih obaveštenja");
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
        bedzNeprocitanih.postavi("0", Boje.SIVA_BG, Boje.SIVA_TX);
        lblNemaObavestenja.setVisible(true);
        lblNemaAktivnosti.setVisible(true);
    }
}
