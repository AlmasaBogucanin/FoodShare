package foodshare;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class PnlPocetna extends javax.swing.JPanel implements Refresh {

    private static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String[] MJESECI = {
        "jan", "feb", "mar", "apr", "maj", "jun",
        "jul", "avg", "sep", "okt", "nov", "dec"
    };

    private final JLabel lblAktivne = new JLabel("0");
    private final JLabel lblSpaseno = new JLabel("0 kg");
    private final JLabel lblDonacije = new JLabel("0");
    private final JLabel lblPartneri = new JLabel("0");
    private final PilulaLabel lblDatum = new PilulaLabel();
    private final JButton btnOsvezi = new JButton("Osveži");
    private final JButton btnSve = new JButton("Pregledaj sve");
    private final JTextField txtPretraga = new JTextField();
    private final JLabel lblBrojPonuda = new JLabel("0 ponuda");
    private final JLabel lblPrazno = new JLabel("Nema ponuda za prikaz");
    private final DefaultTableModel modelPonuda = new DefaultTableModel(
            new Object[]{"Naziv ponude", "Kategorija", "Količina", "Donator", "Lokacija", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelPonuda);
    private final Grafikoni.Stupci grafikStupci = new Grafikoni.Stupci();
    private final Grafikoni.Prsten grafikPrsten = new Grafikoni.Prsten();
    private boolean greskaPrikazana;

    public PnlPocetna() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Boje.POZADINA);
        setBorder(UI.padding(18, 22, 18, 22));
        setPreferredSize(null);
        setMinimumSize(null);
        setMaximumSize(null);

        add(izgradiZaglavlje(), BorderLayout.NORTH);
        add(izgradiSadrzaj(), BorderLayout.CENTER);

        btnOsvezi.addActionListener(e -> refresh());
        txtPretraga.addActionListener(e -> refresh());
        btnSve.addActionListener(e -> prikaziPonude());
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && e.getButton() == MouseEvent.BUTTON1
                        && tabela.rowAtPoint(e.getPoint()) >= 0) {
                    prikaziPonude();
                }
            }
        });
    }

    private JPanel izgradiZaglavlje() {
        JPanel pnl = new JPanel(new BorderLayout(12, 0));
        pnl.setOpaque(false);

        JPanel lijevo = new JPanel();
        lijevo.setOpaque(false);
        lijevo.setLayout(new BoxLayout(lijevo, BoxLayout.Y_AXIS));

        JLabel lblNaslov = new JLabel("Početna");
        lblNaslov.setFont(UI.font(Font.BOLD, 24));
        lblNaslov.setForeground(Boje.TEKST);
        lblNaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        String naziv = Sesija.getNaziv();
        String pozdrav = naziv == null || naziv.isBlank()
                ? "Dobrodošli • Pregled aktivnosti platforme"
                : "Dobrodošli, " + naziv;
        JLabel lblPodnaslov = new JLabel(pozdrav);
        lblPodnaslov.setFont(UI.font(Font.PLAIN, 13));
        lblPodnaslov.setForeground(Boje.TEKST_SLAB);
        lblPodnaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        lijevo.add(lblNaslov);
        lijevo.add(Box.createVerticalStrut(4));
        lijevo.add(lblPodnaslov);

        JPanel desno = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        desno.setOpaque(false);

        lblDatum.postavi("Danas: " + LocalDate.now().format(FORMAT_DATUMA),
                Boje.KARTICA, Boje.TEKST_SLAB);
        lblDatum.setFont(UI.font(Font.PLAIN, 12));
        lblDatum.setBorder(UI.padding(7, 12, 7, 12));

        UI.stilDugme(btnOsvezi, UI.STIL_SEKUNDARNO);
        UI.visinaDugmeta(btnOsvezi, 34);

        desno.add(lblDatum);
        desno.add(btnOsvezi);

        pnl.add(lijevo, BorderLayout.WEST);
        pnl.add(desno, BorderLayout.EAST);
        return pnl;
    }

    private JPanel izgradiSadrzaj() {
        JPanel pnl = new JPanel(new BorderLayout(0, 12));
        pnl.setOpaque(false);

        JPanel pnlGore = new JPanel(new BorderLayout(0, 12));
        pnlGore.setOpaque(false);
        pnlGore.add(izgradiKartice(), BorderLayout.NORTH);
        pnlGore.add(izgradiGrafikone(), BorderLayout.CENTER);

        pnl.add(pnlGore, BorderLayout.NORTH);
        pnl.add(izgradiTabelu(), BorderLayout.CENTER);
        return pnl;
    }

    private JPanel izgradiKartice() {
        JPanel pnl = new JPanel(new GridLayout(1, 4, 14, 0));
        pnl.setOpaque(false);
        pnl.add(karticaStatistike("Aktivne ponude", lblAktivne, Boje.PRIMARNA));
        pnl.add(karticaStatistike("Spašeno hrane", lblSpaseno, Boje.ZELENA_TX));
        pnl.add(karticaStatistike("Preuzete donacije", lblDonacije, Boje.NARANDZ_TX));
        pnl.add(karticaStatistike("Aktivni partneri", lblPartneri, Boje.TIRKIZ_TX));
        lblSpaseno.setToolTipText("Ukupno preuzeta hrana u kilogramima");
        return pnl;
    }

    private ZaobljeniPanel karticaStatistike(String naslov, JLabel lblVrednost, Color akcenat) {
        ZaobljeniPanel kartica = new ZaobljeniPanel(new BorderLayout(12, 0));
        kartica.setBorder(UI.padding(12, 16, 12, 16));

        JPanel linija = new JPanel();
        linija.setBackground(akcenat);
        linija.setPreferredSize(new Dimension(4, 0));
        linija.setOpaque(true);

        JPanel tekst = new JPanel();
        tekst.setOpaque(false);
        tekst.setLayout(new BoxLayout(tekst, BoxLayout.Y_AXIS));

        JLabel lblNaslov = new JLabel(naslov);
        lblNaslov.setFont(UI.font(Font.PLAIN, 12));
        lblNaslov.setForeground(Boje.TEKST_SLAB);
        lblNaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblVrednost.setFont(UI.font(Font.BOLD, 24));
        lblVrednost.setForeground(akcenat);
        lblVrednost.setAlignmentX(Component.LEFT_ALIGNMENT);

        tekst.add(lblNaslov);
        tekst.add(Box.createVerticalStrut(2));
        tekst.add(lblVrednost);

        kartica.add(linija, BorderLayout.WEST);
        kartica.add(tekst, BorderLayout.CENTER);
        return kartica;
    }

    private JPanel izgradiGrafikone() {
        JPanel pnl = new JPanel(new GridLayout(1, 2, 14, 0));
        pnl.setOpaque(false);
        pnl.setPreferredSize(new Dimension(0, 200));
        pnl.add(karticaGrafika("Mesečne donacije (kg)",
                "Preuzeta hrana u poslednjih 6 meseci", grafikStupci));
        pnl.add(karticaGrafika("Kategorije hrane",
                "Udeo ponuda po kategorijama", grafikPrsten));
        return pnl;
    }

    private ZaobljeniPanel karticaGrafika(String naslov, String podnaslov, JPanel grafik) {
        ZaobljeniPanel kartica = new ZaobljeniPanel(new BorderLayout(0, 2));
        kartica.setBorder(UI.padding(10, 16, 8, 14));

        JPanel zaglavlje = new JPanel();
        zaglavlje.setOpaque(false);
        zaglavlje.setLayout(new BoxLayout(zaglavlje, BoxLayout.Y_AXIS));

        JLabel lblNaslov = new JLabel(naslov);
        lblNaslov.setFont(UI.font(Font.BOLD, 15));
        lblNaslov.setForeground(Boje.TEKST);
        lblNaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPodnaslov = new JLabel(podnaslov);
        lblPodnaslov.setFont(UI.font(Font.PLAIN, 12));
        lblPodnaslov.setForeground(Boje.TEKST_SLAB);
        lblPodnaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        zaglavlje.add(lblNaslov);
        zaglavlje.add(lblPodnaslov);

        kartica.add(zaglavlje, BorderLayout.NORTH);
        kartica.add(grafik, BorderLayout.CENTER);
        return kartica;
    }

    private ZaobljeniPanel izgradiTabelu() {
        ZaobljeniPanel kartica = new ZaobljeniPanel(new BorderLayout(0, 8));
        kartica.setBorder(UI.padding(12, 16, 10, 16));

        JPanel zaglavlje = new JPanel(new BorderLayout(10, 0));
        zaglavlje.setOpaque(false);

        JPanel naslovi = new JPanel();
        naslovi.setOpaque(false);
        naslovi.setLayout(new BoxLayout(naslovi, BoxLayout.Y_AXIS));

        JLabel lblNaslov = new JLabel("Nedavne ponude hrane");
        lblNaslov.setFont(UI.font(Font.BOLD, 15));
        lblNaslov.setForeground(Boje.TEKST);
        lblNaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPodnaslov = new JLabel("Najnovije objavljene ponude i njihov status");
        lblPodnaslov.setFont(UI.font(Font.PLAIN, 12));
        lblPodnaslov.setForeground(Boje.TEKST_SLAB);
        lblPodnaslov.setAlignmentX(Component.LEFT_ALIGNMENT);

        naslovi.add(lblNaslov);
        naslovi.add(lblPodnaslov);

        JPanel akcije = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        akcije.setOpaque(false);

        txtPretraga.setFont(UI.font(Font.PLAIN, 13));
        txtPretraga.putClientProperty("JTextField.placeholderText", "Pretraži naziv, kategoriju ili grad...");
        txtPretraga.putClientProperty("JTextField.showClearButton", true);
        txtPretraga.setPreferredSize(new Dimension(250, 34));

        UI.stilDugme(btnSve, UI.STIL_SEKUNDARNO);
        UI.visinaDugmeta(btnSve, 34);

        akcije.add(txtPretraga);
        akcije.add(btnSve);
        zaglavlje.add(naslovi, BorderLayout.WEST);
        zaglavlje.add(akcije, BorderLayout.EAST);

        UI.stilTabela(tabela);
        tabela.setRowHeight(40);
        tabela.setToolTipText("Dvoklik otvara panel Ponude");

        int[] sirine = {240, 160, 110, 160, 130, 140};
        int[] minSirine = {170, 120, 90, 120, 100, 120};
        for (int i = 0; i < sirine.length; i++) {
            var kolona = tabela.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirine[i]);
            kolona.setMinWidth(minSirine[i]);
        }
        tabela.getColumnModel().getColumn(5).setCellRenderer(new BedzRenderer(this::badzStatusa));

        JScrollPane scr = new JScrollPane(tabela);
        UI.stilSkrol(scr);

        lblPrazno.setHorizontalAlignment(JLabel.CENTER);
        lblPrazno.setVerticalAlignment(JLabel.TOP);
        lblPrazno.setFont(UI.font(Font.PLAIN, 13));
        lblPrazno.setForeground(Boje.TEKST_SLAB);
        lblPrazno.setOpaque(false);
        tabela.add(lblPrazno);
        tabela.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                azurirajPrazno();
            }
        });

        lblBrojPonuda.setFont(UI.font(Font.PLAIN, 12));
        lblBrojPonuda.setForeground(Boje.TEKST_SLAB);

        kartica.add(zaglavlje, BorderLayout.NORTH);
        kartica.add(scr, BorderLayout.CENTER);
        kartica.add(lblBrojPonuda, BorderLayout.SOUTH);
        return kartica;
    }

    private void azurirajPrazno() {
        lblPrazno.setVisible(modelPonuda.getRowCount() == 0);
        lblPrazno.setBounds(0, 14, tabela.getWidth(), 22);
    }

    private void prikaziPonude() {
        if (SwingUtilities.getWindowAncestor(this) instanceof FrmMain frm) {
            frm.prikaziPonude();
        }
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

    @Override
    public void refresh() {
        if (Sesija.getId() == 0) {
            ocisti();
            return;
        }

        lblDatum.postavi("Danas: " + LocalDate.now().format(FORMAT_DATUMA),
                Boje.KARTICA, Boje.TEKST_SLAB);
        try (Connection c = Konekcija.otvori()) {
            ucitajKartice(c);
            ucitajGrafikStupce(c);
            ucitajGrafikPrsten(c);
            ucitajTabelu(c);
            greskaPrikazana = false;
        } catch (SQLException ex) {
            ocisti();
            if (!greskaPrikazana) {
                greskaPrikazana = true;
                JOptionPane.showMessageDialog(this,
                        "Greška pri učitavanju početne: " + ex.getMessage(),
                        "Greška", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void ucitajKartice(Connection c) throws SQLException {
        lblAktivne.setText(String.valueOf(brojAktivnihPonuda(c)));
        ucitajPreuzeto(c);
        lblPartneri.setText(String.valueOf(upit(c,
                "SELECT COUNT(*) FROM korisnik "
                + "WHERE uloga <> 'administrator' AND status = 'aktivan'")));
    }

    private long brojAktivnihPonuda(Connection c) throws SQLException {
        if (Sesija.jeAdmin()) {
            return upit(c, "SELECT COUNT(*) FROM ponuda_hrane "
                    + "WHERE status IN ('dostupna','rezervisana') AND kraj_preuzimanja > NOW()");
        }
        if (Sesija.jeDonator()) {
            return upit(c, "SELECT COUNT(*) FROM ponuda_hrane "
                    + "WHERE donator_id = ? AND status IN ('dostupna','rezervisana') "
                    + "AND kraj_preuzimanja > NOW()", Sesija.getId());
        }
        return upit(c, "SELECT COUNT(*) FROM v_dostupne_ponude");
    }

    private void ucitajPreuzeto(Connection c) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        String uslov = uslovPonuda("p", "z", parametri);
        String sql = "SELECT COALESCE(SUM(CASE WHEN p.jedinica_mere = 'kg' "
                + "THEN z.trazena_kolicina ELSE 0 END), 0) AS kg, COUNT(*) AS broj "
                + "FROM preuzimanje pr "
                + "JOIN zahtev z ON z.zahtev_id = pr.zahtev_id "
                + "JOIN ponuda_hrane p ON p.ponuda_hrane_id = z.ponuda_hrane_id "
                + "WHERE pr.datum_preuzimanja IS NOT NULL " + uslov;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblSpaseno.setText(Grafikoni.formatBroj(rs.getDouble("kg")) + " kg");
                    lblDonacije.setText(String.valueOf(rs.getLong("broj")));
                }
            }
        }
    }

    private String uslovPonuda(String p, String z, List<Object> parametri) {
        if (Sesija.jeAdmin()) {
            return "";
        }
        parametri.add(Sesija.getId());
        parametri.add(Sesija.getId());
        return " AND (" + p + ".donator_id = ? OR " + z + ".primalac_id = ?)";
    }

    private void ucitajGrafikStupce(Connection c) throws SQLException {
        YearMonth sada = YearMonth.now();
        Map<YearMonth, Double> mapa = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            mapa.put(sada.minusMonths(i), 0.0);
        }

        List<Object> parametri = new ArrayList<>();
        Timestamp pocetak = Timestamp.valueOf(sada.minusMonths(5).atDay(1).atStartOfDay());
        parametri.add(pocetak);

        String sql = "SELECT DATE_FORMAT(pr.datum_preuzimanja, '%Y-%m') AS m, "
                + "SUM(CASE WHEN p.jedinica_mere = 'kg' THEN z.trazena_kolicina ELSE 0 END) AS kg "
                + "FROM preuzimanje pr "
                + "JOIN zahtev z ON z.zahtev_id = pr.zahtev_id "
                + "JOIN ponuda_hrane p ON p.ponuda_hrane_id = z.ponuda_hrane_id "
                + "WHERE pr.datum_preuzimanja IS NOT NULL AND pr.datum_preuzimanja >= ? "
                + uslovPonuda("p", "z", parametri)
                + " GROUP BY m";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    YearMonth mjesec = YearMonth.parse(rs.getString("m"));
                    if (mapa.containsKey(mjesec)) {
                        mapa.put(mjesec, rs.getDouble("kg"));
                    }
                }
            }
        }

        String[] oznake = new String[mapa.size()];
        double[] vrednosti = new double[mapa.size()];
        int i = 0;
        for (Map.Entry<YearMonth, Double> e : mapa.entrySet()) {
            oznake[i] = MJESECI[e.getKey().getMonthValue() - 1];
            vrednosti[i] = e.getValue();
            i++;
        }
        grafikStupci.postavi(oznake, vrednosti);
    }

    private void ucitajGrafikPrsten(Connection c) throws SQLException {
        List<Object> parametri = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT k.naziv, COUNT(*) AS broj "
                + "FROM ponuda_hrane p "
                + "JOIN kategorija_hrane k ON k.kategorija_hrane_id = p.kategorija_hrane_id ");

        if (!Sesija.jeAdmin()) {
            if (Sesija.jeDonator()) {
                sql.append("WHERE p.donator_id = ? ");
                parametri.add(Sesija.getId());
            } else {
                sql.append("WHERE p.status = 'dostupna' AND p.kraj_preuzimanja > NOW() ");
            }
        }
        sql.append("GROUP BY k.kategorija_hrane_id, k.naziv ORDER BY broj DESC, k.naziv");

        List<String> nazivi = new ArrayList<>();
        List<Double> vrednosti = new ArrayList<>();
        double ostalo = 0;
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    double broj = rs.getDouble("broj");
                    if (nazivi.size() < 4) {
                        nazivi.add(rs.getString("naziv"));
                        vrednosti.add(broj);
                    } else {
                        ostalo += broj;
                    }
                }
            }
        }
        if (ostalo > 0) {
            nazivi.add("Ostalo");
            vrednosti.add(ostalo);
        }

        String[] oznake = nazivi.toArray(String[]::new);
        double[] brojevi = vrednosti.stream().mapToDouble(Double::doubleValue).toArray();
        grafikPrsten.postavi(oznake, brojevi);
    }

    private void ucitajTabelu(Connection c) throws SQLException {
        modelPonuda.setRowCount(0);
        List<Object> parametri = new ArrayList<>();
        List<String> uslovi = new ArrayList<>();

        if (!Sesija.jeAdmin()) {
            if (Sesija.jeDonator()) {
                uslovi.add("p.donator_id = ?");
                parametri.add(Sesija.getId());
            } else if (Sesija.jePrimalac()) {
                uslovi.add("p.status = 'dostupna' AND p.kraj_preuzimanja > NOW()");
            }
        }

        String pretraga = txtPretraga.getText().trim();
        if (!pretraga.isEmpty()) {
            uslovi.add("(p.naziv LIKE ? OR k.naziv LIKE ? OR p.grad LIKE ? "
                    + "OR d.naziv_organizacije LIKE ?)");
            String upit = "%" + pretraga + "%";
            parametri.add(upit);
            parametri.add(upit);
            parametri.add(upit);
            parametri.add(upit);
        }

        StringBuilder sql = new StringBuilder(
                "SELECT p.naziv, k.naziv AS kategorija, p.kolicina, p.jedinica_mere, "
                + "COALESCE(NULLIF(d.naziv_organizacije, ''), CONCAT(d.ime, ' ', d.prezime)) AS donator, "
                + "p.grad, p.status, p.kraj_preuzimanja "
                + "FROM ponuda_hrane p "
                + "JOIN kategorija_hrane k ON k.kategorija_hrane_id = p.kategorija_hrane_id "
                + "JOIN korisnik d ON d.korisnik_id = p.donator_id ");
        if (!uslovi.isEmpty()) {
            sql.append("WHERE ").append(String.join(" AND ", uslovi)).append(' ');
        }
        sql.append("ORDER BY p.datum_objave DESC, p.ponuda_hrane_id DESC LIMIT 20");

        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            postaviParametre(ps, parametri);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String kolicina = Grafikoni.formatBroj(rs.getDouble("kolicina"))
                            + " " + rs.getString("jedinica_mere");
                    String status = statusPrikaz(rs.getString("status"),
                            rs.getTimestamp("kraj_preuzimanja"));
                    modelPonuda.addRow(new Object[]{
                        rs.getString("naziv"),
                        rs.getString("kategorija"),
                        kolicina,
                        rs.getString("donator"),
                        rs.getString("grad"),
                        status
                    });
                }
            }
        }

        lblBrojPonuda.setText(modelPonuda.getRowCount() + " ponuda");
        lblPrazno.setText(pretraga.isEmpty()
                ? "Nema ponuda za prikaz"
                : "Nema rezultata za pretragu");
        azurirajPrazno();
    }

    private String statusPrikaz(String status, Timestamp kraj) {
        if ("dostupna".equals(status) && kraj != null) {
            long sati = Duration.between(LocalDateTime.now(), kraj.toLocalDateTime()).toHours();
            if (sati >= 0 && sati <= 48) {
                return "istice_uskoro";
            }
        }
        return status == null ? "" : status;
    }

    private void postaviParametre(PreparedStatement ps, List<Object> parametri) throws SQLException {
        for (int i = 0; i < parametri.size(); i++) {
            ps.setObject(i + 1, parametri.get(i));
        }
    }

    private long upit(Connection c, String sql, Object... parametri) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            postaviParametre(ps, java.util.Arrays.asList(parametri));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private void ocisti() {
        modelPonuda.setRowCount(0);
        lblAktivne.setText("0");
        lblSpaseno.setText("0 kg");
        lblDonacije.setText("0");
        lblPartneri.setText("0");
        lblBrojPonuda.setText("0 ponuda");
        lblPrazno.setText("Nema ponuda za prikaz");
        grafikStupci.postavi(new String[0], new double[0]);
        grafikPrsten.postavi(new String[0], new double[0]);
        azurirajPrazno();
    }
}
