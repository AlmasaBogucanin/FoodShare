package foodshare;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class PnlZahtevi extends javax.swing.JPanel implements Refresh {

    private static final DateTimeFormatter FORMAT_DATUMA = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private DefaultTableModel modelZahteva;
    private boolean ucitavamTabelu = false;
    private boolean ucitavamDetalje = false;

    private int izabraniZahtevId = 0;
    private int izabraniDonatorId = 0;
    private int izabraniPrimalacId = 0;
    private String izabraniStatus = "";
    private String izabranaPonuda = "";
    private boolean izabranPreuzet = false;
    private boolean izabranPotvrdioDonator = false;
    private boolean izabranPotvrdioPrimalac = false;

    public PnlZahtevi() {
        initComponents();
        pripremiTabelu();
        ukrasi();
        poveziDogadjaje();
        ocistiDetalje();
        primeniUloge();
    }

    private void pripremiTabelu() {
        Vector<String> kolone = new Vector<>();
        kolone.add("ID");
        kolone.add("Ponuda");
        kolone.add("Količina");
        kolone.add("Donator");
        kolone.add("Primalac");
        kolone.add("Status");

        modelZahteva = new DefaultTableModel(kolone, 0) {
            @Override
            public boolean isCellEditable(int red, int kolona) {
                return false;
            }
        };

        tblZahtevi.setModel(modelZahteva);
        tblZahtevi.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblZahtevi.setRowSelectionAllowed(true);
        UI.stilTabela(tblZahtevi);
        tblZahtevi.getColumnModel().getColumn(5).setCellRenderer(new BedzRenderer(this::badzStatusa));

        int[] sirine = {50, 190, 85, 130, 130, 110};
        int[] minSirine = {42, 100, 58, 70, 70, 78};
        for (int i = 0; i < sirine.length; i++) {
            var kolona = tblZahtevi.getColumnModel().getColumn(i);
            kolona.setPreferredWidth(sirine[i]);
            kolona.setMinWidth(minSirine[i]);
        }
    }

    private void ukrasi() {
        UI.stilDugme(btnNoviZahtev, UI.STIL_PRIMARNO);
        UI.stilDugme(btnOsvezi, UI.STIL_SEKUNDARNO);
        UI.stilDugme(btnPrihvati, UI.STIL_PRIMARNO);
        UI.stilDugme(btnOdbij, UI.STIL_OPASNO);
        UI.stilDugme(btnOtkaziZahtev, UI.STIL_UPOZORENJE);
        UI.stilSkrol(jScrollPane1);
    }

    private void poveziDogadjaje() {
        btnOsvezi.addActionListener(e -> {
            txtPretragaZahteva.setText("");
            refresh();
        });
        btnNoviZahtev.addActionListener(e -> noviZahtev());
        btnPrihvati.addActionListener(e -> promeniStatus("prihvacen"));
        btnOdbij.addActionListener(e -> promeniStatus("odbijen"));
        btnOtkaziZahtev.addActionListener(e -> otkaziZahtev());
        cmbStatusZahteva.addActionListener(e -> refresh());

        txtPretragaZahteva.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refresh();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refresh();
            }
        });

        tblZahtevi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !ucitavamTabelu) {
                int id = izabraniId();
                if (id > 0) {
                    ucitajDetalje(id);
                } else {
                    ocistiDetalje();
                }
                azurirajDugmad();
            }
        });

        chkPotvrdioDonator.addActionListener(e -> {
            if (ucitavamDetalje) {
                return;
            }
            if (chkPotvrdioDonator.isSelected()) {
                potvrdiPreuzimanje(true);
            } else if (izabraniZahtevId > 0) {
                ucitajDetalje(izabraniZahtevId);
            }
        });

        chkPotvrdioPrimalac.addActionListener(e -> {
            if (ucitavamDetalje) {
                return;
            }
            if (chkPotvrdioPrimalac.isSelected()) {
                potvrdiPreuzimanje(false);
            } else if (izabraniZahtevId > 0) {
                ucitajDetalje(izabraniZahtevId);
            }
        });
    }

    @Override
    public void refresh() {
        if (Sesija.getId() == 0) {
            ocistiTabelu();
            ocistiStatistiku();
            ocistiDetalje();
            primeniUloge();
            return;
        }

        try (Connection c = Konekcija.otvori()) {
            ucitajStatistiku(c);
            ucitajZahteve(c);
        } catch (SQLException ex) {
            ocistiTabelu();
            ocistiStatistiku();
            ocistiDetalje();
            greska("Greška pri učitavanju zahteva: " + ex.getMessage());
        }
        primeniUloge();
    }

    private void ucitajStatistiku(Connection c) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ")
                .append("COALESCE(SUM(CASE WHEN v.status = 'na_cekanju' THEN 1 ELSE 0 END), 0) AS na_cekanju, ")
                .append("COALESCE(SUM(CASE WHEN v.status = 'prihvacen' AND v.datum_preuzimanja IS NULL THEN 1 ELSE 0 END), 0) AS prihvaceno, ")
                .append("COALESCE(SUM(CASE WHEN v.datum_preuzimanja IS NOT NULL THEN 1 ELSE 0 END), 0) AS preuzeto ")
                .append("FROM v_zahtevi_pregled v WHERE 1=1 ");

        List<Object> parametri = new ArrayList<>();
        dodajVidljivost(sql, parametri);

        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametri.size(); i++) {
                ps.setObject(i + 1, parametri.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                int naCekanju = 0;
                int prihvaceno = 0;
                int preuzeto = 0;
                if (rs.next()) {
                    naCekanju = rs.getInt("na_cekanju");
                    prihvaceno = rs.getInt("prihvaceno");
                    preuzeto = rs.getInt("preuzeto");
                }
                lblBrojNaCekanju.setText("Na čekanju: " + naCekanju);
                lblBrojPrihvacenih.setText("Prihvaćeno: " + prihvaceno);
                lblBrojPreuzetih.setText("Preuzeto: " + preuzeto);
            }
        }
    }

    private void ucitajZahteve(Connection c) throws SQLException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT v.zahtev_id, v.ponuda, v.trazena_kolicina, v.jedinica_mere, ")
                .append("v.donator, v.primalac, v.datum_zahteva, v.status, v.datum_preuzimanja ")
                .append("FROM v_zahtevi_pregled v WHERE 1=1 ");

        List<Object> parametri = new ArrayList<>();
        dodajVidljivost(sql, parametri);

        String pretraga = txtPretragaZahteva.getText().trim();
        if (!pretraga.isEmpty()) {
            sql.append("AND (v.ponuda LIKE ? OR v.donator LIKE ? OR v.primalac LIKE ?) ");
            String uzorak = "%" + pretraga + "%";
            parametri.add(uzorak);
            parametri.add(uzorak);
            parametri.add(uzorak);
        }

        String status = izabraniStatusFilter();
        if (status != null) {
            sql.append("AND v.status = ? ");
            parametri.add(status);
        }

        sql.append("ORDER BY v.datum_zahteva DESC, v.zahtev_id DESC");

        ucitavamTabelu = true;
        try {
            modelZahteva.setRowCount(0);
            try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
                for (int i = 0; i < parametri.size(); i++) {
                    ps.setObject(i + 1, parametri.get(i));
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Vector<Object> red = new Vector<>();
                        red.add("#" + rs.getInt("zahtev_id"));
                        red.add(vrednost(rs.getString("ponuda")));
                        String jedinica = vrednost(rs.getString("jedinica_mere"));
                        String kolicina = formatBroj(rs.getBigDecimal("trazena_kolicina"));
                        red.add(jedinica.isEmpty() ? kolicina : kolicina + " " + jedinica);
                        red.add(vrednost(rs.getString("donator")));
                        red.add(vrednost(rs.getString("primalac")));
                        red.add(prikazStatusa(rs.getString("status"), rs.getTimestamp("datum_preuzimanja") != null));
                        modelZahteva.addRow(red);
                    }
                }
            }
            tblZahtevi.clearSelection();
        } finally {
            ucitavamTabelu = false;
        }

        lblBrojZahteva.setText("Broj zahteva: " + modelZahteva.getRowCount());
        lblNemaZahteva.setVisible(modelZahteva.getRowCount() == 0);
        ocistiDetalje();
        azurirajDugmad();
    }

    private void dodajVidljivost(StringBuilder sql, List<Object> parametri) {
        if (Sesija.jeAdmin()) {
            return;
        }

        List<String> uslovi = new ArrayList<>();
        if (Sesija.jeDonator()) {
            uslovi.add("v.donator_id = ?");
            parametri.add(Sesija.getId());
        }
        if (Sesija.jePrimalac()) {
            uslovi.add("v.primalac_id = ?");
            parametri.add(Sesija.getId());
        }

        if (uslovi.isEmpty()) {
            sql.append("AND 1=0 ");
        } else {
            sql.append("AND (").append(String.join(" OR ", uslovi)).append(") ");
        }
    }

    private String izabraniStatusFilter() {
        switch (cmbStatusZahteva.getSelectedIndex()) {
            case 1:
                return "na_cekanju";
            case 2:
                return "prihvacen";
            case 3:
                return "odbijen";
            case 4:
                return "otkazan";
            default:
                return null;
        }
    }

    private void ucitajDetalje(int id) {
        String sql = "SELECT z.status, z.trazena_kolicina, z.napomena, z.odgovor_donatora, "
                + "z.datum_zahteva, v.ponuda, v.donator_id, v.donator, v.primalac_id, v.primalac, "
                + "v.jedinica_mere, v.potvrdio_donator, v.potvrdio_primalac, v.datum_preuzimanja "
                + "FROM zahtev z "
                + "JOIN v_zahtevi_pregled v ON v.zahtev_id = z.zahtev_id "
                + "WHERE z.zahtev_id = ?";

        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    ocistiDetalje();
                    return;
                }

                ucitavamDetalje = true;
                try {
                    izabraniZahtevId = id;
                    izabraniStatus = vrednost(rs.getString("status"));
                    izabraniDonatorId = rs.getInt("donator_id");
                    izabraniPrimalacId = rs.getInt("primalac_id");
                    izabranaPonuda = vrednost(rs.getString("ponuda"));
                    izabranPotvrdioDonator = rs.getBoolean("potvrdio_donator");
                    izabranPotvrdioPrimalac = rs.getBoolean("potvrdio_primalac");

                    Timestamp datumPreuzimanja = rs.getTimestamp("datum_preuzimanja");
                    izabranPreuzet = datumPreuzimanja != null;

                    String jedinica = vrednost(rs.getString("jedinica_mere"));
                    String kolicina = formatBroj(rs.getBigDecimal("trazena_kolicina"));
                    String napomena = vrednost(rs.getString("napomena"));

                    lblDetaljPonuda.setText("Ponuda: " + izabranaPonuda);
                    lblDetaljStatus.setText("Status: " + prikazStatusa(izabraniStatus, izabranPreuzet));
                    lblDetaljDonator.setText("Donator: " + vrednost(rs.getString("donator")));
                    lblDetaljPrimalac.setText("Primalac: " + vrednost(rs.getString("primalac")));
                    lblDetaljKolicina.setText("Količina: " + kolicina + (jedinica.isEmpty() ? "" : " " + jedinica));
                    lblDetaljDatum.setText("Datum zahteva: " + formatDatum(rs.getTimestamp("datum_zahteva")));
                    lblDetaljNapomena.setText("Napomena: " + (napomena.isBlank() ? "-" : napomena));
                    txtOdgovorDonatora.setText(vrednost(rs.getString("odgovor_donatora")));
                    chkPotvrdioDonator.setSelected(izabranPotvrdioDonator);
                    chkPotvrdioPrimalac.setSelected(izabranPotvrdioPrimalac);
                    lblDatumPreuzimanja.setText("Datum preuzimanja: "
                            + (datumPreuzimanja == null ? "-" : formatDatum(datumPreuzimanja)));
                } finally {
                    ucitavamDetalje = false;
                }
            }
        } catch (SQLException ex) {
            ocistiDetalje();
            greska("Greška pri učitavanju detalja zahteva: " + ex.getMessage());
            return;
        }

        azurirajDugmad();
    }

    private void ocistiDetalje() {
        ucitavamDetalje = true;
        try {
            izabraniZahtevId = 0;
            izabraniDonatorId = 0;
            izabraniPrimalacId = 0;
            izabraniStatus = "";
            izabranaPonuda = "";
            izabranPreuzet = false;
            izabranPotvrdioDonator = false;
            izabranPotvrdioPrimalac = false;

            lblDetaljPonuda.setText("Ponuda: -");
            lblDetaljStatus.setText("Status: -");
            lblDetaljDonator.setText("Donator: -");
            lblDetaljPrimalac.setText("Primalac: -");
            lblDetaljKolicina.setText("Količina: -");
            lblDetaljDatum.setText("Datum zahteva: -");
            lblDetaljNapomena.setText("Napomena: -");
            txtOdgovorDonatora.setText("");
            txtOdgovorDonatora.setEditable(false);
            chkPotvrdioDonator.setSelected(false);
            chkPotvrdioPrimalac.setSelected(false);
            chkPotvrdioDonator.setEnabled(false);
            chkPotvrdioPrimalac.setEnabled(false);
            lblDatumPreuzimanja.setText("Datum preuzimanja: -");
        } finally {
            ucitavamDetalje = false;
        }
        azurirajDugmad();
    }

    private void primeniUloge() {
        btnNoviZahtev.setVisible(Sesija.jePrimalac());
        btnPrihvati.setVisible(Sesija.jeDonator() || Sesija.jeAdmin());
        btnOdbij.setVisible(Sesija.jeDonator() || Sesija.jeAdmin());
        btnOtkaziZahtev.setVisible(Sesija.jePrimalac() || Sesija.jeAdmin());
        azurirajDugmad();
    }

    private void azurirajDugmad() {
        boolean izabrano = izabraniZahtevId > 0;
        boolean admin = Sesija.jeAdmin();
        boolean donorVlasnik = izabrano && Sesija.jeDonator() && izabraniDonatorId == Sesija.getId();
        boolean primalacVlasnik = izabrano && Sesija.jePrimalac() && izabraniPrimalacId == Sesija.getId();
        boolean cekanje = "na_cekanju".equals(izabraniStatus);
        boolean prihvacen = "prihvacen".equals(izabraniStatus);

        boolean mozeOdgovor = izabrano && cekanje && (donorVlasnik || admin);
        btnPrihvati.setEnabled(mozeOdgovor);
        btnOdbij.setEnabled(mozeOdgovor);
        txtOdgovorDonatora.setEditable(mozeOdgovor);

        btnOtkaziZahtev.setEnabled(izabrano && !izabranPreuzet
                && (cekanje || prihvacen) && (primalacVlasnik || admin));

        chkPotvrdioDonator.setEnabled(izabrano && prihvacen && !izabranPreuzet
                && !izabranPotvrdioDonator && donorVlasnik);
        chkPotvrdioPrimalac.setEnabled(izabrano && prihvacen && !izabranPreuzet
                && !izabranPotvrdioPrimalac && primalacVlasnik);
    }

    private void promeniStatus(String noviStatus) {
        if (izabraniZahtevId <= 0) {
            greska("Izaberite zahtev u tabeli.");
            return;
        }

        boolean donorVlasnik = Sesija.jeDonator() && izabraniDonatorId == Sesija.getId();
        if (!donorVlasnik && !Sesija.jeAdmin()) {
            greska("Samo donator može da prihvati ili odbije zahtev.");
            return;
        }
        if (!"na_cekanju".equals(izabraniStatus)) {
            poruka("Zahtev više nije na čekanju.");
            return;
        }

        boolean prihvatanje = "prihvacen".equals(noviStatus);
        String pitanje = (prihvatanje ? "Prihvatiti zahtev #" : "Odbiti zahtev #") + izabraniZahtevId + "?";
        if (JOptionPane.showConfirmDialog(this, pitanje, "Zahtev", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }

        int id = izabraniZahtevId;
        int primalacId = izabraniPrimalacId;
        String ponuda = izabranaPonuda;
        String odgovor = txtOdgovorDonatora.getText().trim();

        String sql = "UPDATE zahtev SET status = ?, odgovor_donatora = ? "
                + "WHERE zahtev_id = ? AND status = 'na_cekanju'";
        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, noviStatus);
            ps.setString(2, odgovor.isEmpty() ? null : odgovor);
            ps.setInt(3, id);
            if (ps.executeUpdate() == 0) {
                poruka("Zahtev je već obrađen.");
                refresh();
                return;
            }
        } catch (SQLException ex) {
            greska("Greška pri izmeni zahteva: " + ex.getMessage());
            return;
        }

        try {
            String tekst = "Zahtev za ponudu \"" + ponuda + "\" je "
                    + (prihvatanje ? "prihvaćen." : "odbijen.");
            if (!odgovor.isEmpty()) {
                tekst += " Odgovor: " + odgovor;
            }
            Obavestenja.upisi(primalacId, tekst);
        } catch (SQLException ex) {
        }
        try {
            Evidencija.upisi("Zahtev", (prihvatanje ? "Prihvaćen" : "Odbijen") + " zahtev #" + id);
        } catch (SQLException ex) {
        }

        poruka(prihvatanje ? "Zahtev je prihvaćen." : "Zahtev je odbijen.");
        osveziIPonovoIzaberi(id);
    }

    private void otkaziZahtev() {
        if (izabraniZahtevId <= 0) {
            greska("Izaberite zahtev u tabeli.");
            return;
        }

        boolean primalacVlasnik = Sesija.jePrimalac() && izabraniPrimalacId == Sesija.getId();
        if (!primalacVlasnik && !Sesija.jeAdmin()) {
            greska("Samo primalac ili administrator može da otkaže zahtev.");
            return;
        }
        if (izabranPreuzet) {
            poruka("Preuzimanje je već realizovano, zahtev se ne može otkazati.");
            return;
        }
        if (!"na_cekanju".equals(izabraniStatus) && !"prihvacen".equals(izabraniStatus)) {
            poruka("Zahtev se ne može otkazati.");
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "Otkazati zahtev #" + izabraniZahtevId + "?",
                "Otkazivanje", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }

        int id = izabraniZahtevId;
        int donatorId = izabraniDonatorId;
        int primalacId = izabraniPrimalacId;
        String ponuda = izabranaPonuda;

        String sql = "UPDATE zahtev SET status = 'otkazan' "
                + "WHERE zahtev_id = ? AND status IN ('na_cekanju', 'prihvacen')";
        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                poruka("Zahtev je već obrađen.");
                refresh();
                return;
            }
        } catch (SQLException ex) {
            greska("Greška pri otkazivanju zahteva: " + ex.getMessage());
            return;
        }

        try {
            if (donatorId != Sesija.getId()) {
                Obavestenja.upisi(donatorId, "Zahtev za ponudu \"" + ponuda + "\" je otkazan.");
            }
            if (primalacId != Sesija.getId()) {
                Obavestenja.upisi(primalacId, "Zahtev za ponudu \"" + ponuda + "\" je otkazan.");
            }
        } catch (SQLException ex) {
        }
        try {
            Evidencija.upisi("Zahtev", "Otkazan zahtev #" + id);
        } catch (SQLException ex) {
        }

        poruka("Zahtev je otkazan.");
        osveziIPonovoIzaberi(id);
    }

    private void potvrdiPreuzimanje(boolean donator) {
        if (izabraniZahtevId <= 0) {
            return;
        }

        boolean dozvoljeno = donator
                ? Sesija.jeDonator() && izabraniDonatorId == Sesija.getId()
                : Sesija.jePrimalac() && izabraniPrimalacId == Sesija.getId();
        if (!dozvoljeno) {
            greska(donator ? "Samo donator može da potvrdi preuzimanje."
                    : "Samo primalac može da potvrdi preuzimanje.");
            ucitajDetalje(izabraniZahtevId);
            return;
        }
        if (!"prihvacen".equals(izabraniStatus) || izabranPreuzet) {
            poruka("Preuzimanje se može potvrditi samo za prihvaćen zahtev.");
            ucitajDetalje(izabraniZahtevId);
            return;
        }

        int id = izabraniZahtevId;
        String sql = donator
                ? "UPDATE preuzimanje SET potvrdio_donator = 1 WHERE zahtev_id = ?"
                : "UPDATE preuzimanje SET potvrdio_primalac = 1 WHERE zahtev_id = ?";
        try (Connection c = Konekcija.otvori();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                poruka("Preuzimanje nije pronađeno.");
                ucitajDetalje(id);
                return;
            }
        } catch (SQLException ex) {
            greska("Greška pri potvrdi preuzimanja: " + ex.getMessage());
            ucitajDetalje(id);
            return;
        }

        try {
            Evidencija.upisi("Preuzimanje", "Potvrđeno preuzimanje za zahtev #" + id);
        } catch (SQLException ex) {
        }

        poruka("Preuzimanje je potvrđeno.");
        osveziIPonovoIzaberi(id);
    }

    private void noviZahtev() {
        if (!Sesija.jePrimalac()) {
            greska("Samo primalac može da pošalje novi zahtev.");
            return;
        }
        java.awt.Frame vlasnik = (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
        DlgZahtev dlg = new DlgZahtev(vlasnik, true);
        if (!dlg.pripremi()) {
            return;
        }
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
        if (dlg.jePoslat()) {
            refresh();
        }
    }

    private void osveziIPonovoIzaberi(int id) {
        refresh();
        String oznaka = "#" + id;
        for (int i = 0; i < tblZahtevi.getRowCount(); i++) {
            if (oznaka.equals(String.valueOf(tblZahtevi.getValueAt(i, 0)))) {
                tblZahtevi.setRowSelectionInterval(i, i);
                tblZahtevi.scrollRectToVisible(tblZahtevi.getCellRect(i, 0, true));
                return;
            }
        }
    }

    private int izabraniId() {
        int red = tblZahtevi.getSelectedRow();
        if (red < 0) {
            return 0;
        }
        Object vrednost = tblZahtevi.getValueAt(red, 0);
        try {
            return Integer.parseInt(String.valueOf(vrednost).replace("#", ""));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void ocistiTabelu() {
        ucitavamTabelu = true;
        try {
            if (modelZahteva != null) {
                modelZahteva.setRowCount(0);
            }
        } finally {
            ucitavamTabelu = false;
        }
        lblBrojZahteva.setText("Broj zahteva: 0");
        lblNemaZahteva.setVisible(true);
    }

    private void ocistiStatistiku() {
        lblBrojNaCekanju.setText("Na čekanju: 0");
        lblBrojPrihvacenih.setText("Prihvaćeno: 0");
        lblBrojPreuzetih.setText("Preuzeto: 0");
    }

    private String prikazStatusa(String status, boolean preuzeto) {
        if ("prihvacen".equals(status) && preuzeto) {
            return "Preuzeto";
        }
        if ("na_cekanju".equals(status)) {
            return "Na čekanju";
        }
        if ("prihvacen".equals(status)) {
            return "Prihvaćen";
        }
        if ("odbijen".equals(status)) {
            return "Odbijen";
        }
        if ("otkazan".equals(status)) {
            return "Otkazan";
        }
        return vrednost(status);
    }

    private BedzRenderer.Bedz badzStatusa(Object vrednost) {
        String status = vrednost == null ? "" : String.valueOf(vrednost);
        return switch (status) {
            case "Na čekanju" -> new BedzRenderer.Bedz(status, Boje.NARANDZ_BG, Boje.NARANDZ_TX);
            case "Prihvaćen" -> new BedzRenderer.Bedz(status, Boje.ZELENA_BG, Boje.ZELENA_TX);
            case "Preuzeto" -> new BedzRenderer.Bedz(status, Boje.PLAVA_BG, Boje.PLAVA_TX);
            case "Odbijen" -> new BedzRenderer.Bedz(status, Boje.CRVENA_BG, Boje.CRVENA_TX);
            case "Otkazan" -> new BedzRenderer.Bedz(status, Boje.SIVA_BG, Boje.SIVA_TX);
            default -> status.isEmpty() ? null : new BedzRenderer.Bedz(status, Boje.SIVA_BG, Boje.SIVA_TX);
        };
    }

    private String formatBroj(BigDecimal broj) {
        return broj == null ? "" : broj.stripTrailingZeros().toPlainString();
    }

    private String formatDatum(Timestamp vreme) {
        return vreme == null ? "" : vreme.toLocalDateTime().format(FORMAT_DATUMA);
    }

    private String vrednost(String tekst) {
        return tekst == null ? "" : tekst;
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

        jPanel1 = new javax.swing.JPanel();
        lblNaslov = new javax.swing.JLabel();
        lblPodnaslov = new javax.swing.JLabel();
        btnNoviZahtev = new javax.swing.JButton();
        btnOsvezi = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        txtPretragaZahteva = new javax.swing.JTextField();
        cmbStatusZahteva = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblZahtevi = new javax.swing.JTable();
        lblBrojZahteva = new javax.swing.JLabel();
        lblNemaZahteva = new javax.swing.JLabel();
        pnlPreuzimanje = new javax.swing.JPanel();
        chkPotvrdioDonator = new javax.swing.JCheckBox();
        chkPotvrdioPrimalac = new javax.swing.JCheckBox();
        lblDatumPreuzimanja = new javax.swing.JLabel();
        txtOdgovorDonatora = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        btnPrihvati = new javax.swing.JButton();
        btnOdbij = new javax.swing.JButton();
        btnOtkaziZahtev = new javax.swing.JButton();
        pnlDetaljiZahteva = new javax.swing.JPanel();
        lblDetaljPonuda = new javax.swing.JLabel();
        lblDetaljStatus = new javax.swing.JLabel();
        lblDetaljDonator = new javax.swing.JLabel();
        lblDetaljPrimalac = new javax.swing.JLabel();
        lblDetaljKolicina = new javax.swing.JLabel();
        lblDetaljDatum = new javax.swing.JLabel();
        lblDetaljNapomena = new javax.swing.JLabel();
        lblBrojNaCekanju = new javax.swing.JLabel();
        lblBrojPrihvacenih = new javax.swing.JLabel();
        lblBrojPreuzetih = new javax.swing.JLabel();

        lblNaslov.setFont(new java.awt.Font("Yu Gothic UI Light", 1, 24)); // NOI18N
        lblNaslov.setText("Zahtevi");

        lblPodnaslov.setFont(new java.awt.Font("Yu Gothic UI Semilight", 0, 16)); // NOI18N
        lblPodnaslov.setForeground(new java.awt.Color(102, 102, 102));
        lblPodnaslov.setText("Pristigli i poslati zahtevi za donacije ");

        btnNoviZahtev.setText("+ Novi zahtev");

        btnOsvezi.setText("Osveži");

        jSeparator1.setBackground(new java.awt.Color(0, 51, 51));
        jSeparator1.setForeground(new java.awt.Color(51, 51, 51));
        jSeparator1.setAlignmentX(1.0F);
        jSeparator1.setAlignmentY(1.0F);
        jSeparator1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        jSeparator2.setBackground(new java.awt.Color(0, 51, 51));
        jSeparator2.setForeground(new java.awt.Color(51, 51, 51));
        jSeparator2.setAlignmentX(1.0F);
        jSeparator2.setAlignmentY(1.0F);
        jSeparator2.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N

        cmbStatusZahteva.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Svi", "Na čekanju", "Prihvaćen", "Odbijen", "Otkazan" }));

        jLabel1.setText("Status:");

        jScrollPane1.setPreferredSize(new java.awt.Dimension(550, 300));

        tblZahtevi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(tblZahtevi);

        lblBrojZahteva.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrojZahteva.setForeground(new java.awt.Color(31, 41, 55));
        lblBrojZahteva.setText("Broj zahteva");

        lblNemaZahteva.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNemaZahteva.setForeground(new java.awt.Color(31, 41, 55));
        lblNemaZahteva.setText("Nema zahteva");

        chkPotvrdioDonator.setText("Donator potvrdio");
        chkPotvrdioDonator.setFocusPainted(false);

        chkPotvrdioPrimalac.setText("Primalac potvrdio");
        chkPotvrdioPrimalac.setFocusPainted(false);

        lblDatumPreuzimanja.setForeground(new java.awt.Color(107, 114, 128));
        lblDatumPreuzimanja.setText("Datum preuzimanja");

        txtOdgovorDonatora.setPreferredSize(new java.awt.Dimension(150, 35));

        jLabel2.setForeground(new java.awt.Color(107, 114, 128));
        jLabel2.setText("Odgovor donatora: ");

        btnPrihvati.setText("Prihvati");

        btnOdbij.setText("Odbij");

        btnOtkaziZahtev.setText("Otkaži zahtev");

        lblDetaljPonuda.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDetaljPonuda.setForeground(new java.awt.Color(31, 41, 55));
        lblDetaljPonuda.setText("Ponuda: ");

        lblDetaljStatus.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDetaljStatus.setForeground(new java.awt.Color(31, 41, 55));
        lblDetaljStatus.setText("Status: ");

        lblDetaljDonator.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDetaljDonator.setForeground(new java.awt.Color(31, 41, 55));
        lblDetaljDonator.setText("Donator: ");

        lblDetaljPrimalac.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDetaljPrimalac.setForeground(new java.awt.Color(31, 41, 55));
        lblDetaljPrimalac.setText("Primalac: ");

        lblDetaljKolicina.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblDetaljKolicina.setForeground(new java.awt.Color(31, 41, 55));
        lblDetaljKolicina.setText("Kolicina: ");

        lblDetaljDatum.setFont(new java.awt.Font("Segoe UI Emoji", 0, 13)); // NOI18N
        lblDetaljDatum.setText("Datum zahteva: ");

        lblDetaljNapomena.setFont(new java.awt.Font("Segoe UI Emoji", 0, 13)); // NOI18N
        lblDetaljNapomena.setText("Napomena: ");

        javax.swing.GroupLayout pnlDetaljiZahtevaLayout = new javax.swing.GroupLayout(pnlDetaljiZahteva);
        pnlDetaljiZahteva.setLayout(pnlDetaljiZahtevaLayout);
        pnlDetaljiZahtevaLayout.setHorizontalGroup(
            pnlDetaljiZahtevaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetaljiZahtevaLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlDetaljiZahtevaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDetaljNapomena)
                    .addComponent(lblDetaljKolicina)
                    .addComponent(lblDetaljPrimalac)
                    .addComponent(lblDetaljDonator)
                    .addComponent(lblDetaljStatus)
                    .addComponent(lblDetaljPonuda)
                    .addComponent(lblDetaljDatum))
                .addContainerGap(187, Short.MAX_VALUE))
        );
        pnlDetaljiZahtevaLayout.setVerticalGroup(
            pnlDetaljiZahtevaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDetaljiZahtevaLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblDetaljPonuda)
                .addGap(18, 18, 18)
                .addComponent(lblDetaljStatus)
                .addGap(18, 18, 18)
                .addComponent(lblDetaljDonator)
                .addGap(15, 15, 15)
                .addComponent(lblDetaljPrimalac)
                .addGap(18, 18, 18)
                .addComponent(lblDetaljKolicina)
                .addGap(18, 18, 18)
                .addComponent(lblDetaljDatum)
                .addGap(30, 30, 30)
                .addComponent(lblDetaljNapomena)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlPreuzimanjeLayout = new javax.swing.GroupLayout(pnlPreuzimanje);
        pnlPreuzimanje.setLayout(pnlPreuzimanjeLayout);
        pnlPreuzimanjeLayout.setHorizontalGroup(
            pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                                        .addComponent(chkPotvrdioDonator)
                                        .addGap(30, 30, 30))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPreuzimanjeLayout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addGap(18, 18, 18)))
                                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(chkPotvrdioPrimalac)
                                    .addComponent(txtOdgovorDonatora, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                                .addComponent(btnPrihvati)
                                .addGap(29, 29, 29)
                                .addComponent(btnOdbij)
                                .addGap(28, 28, 28)
                                .addComponent(btnOtkaziZahtev))
                            .addComponent(pnlDetaljiZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addComponent(lblDatumPreuzimanja)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlPreuzimanjeLayout.setVerticalGroup(
            pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPreuzimanjeLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(pnlDetaljiZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkPotvrdioDonator)
                    .addComponent(chkPotvrdioPrimalac))
                .addGap(18, 18, 18)
                .addComponent(lblDatumPreuzimanja)
                .addGap(18, 18, 18)
                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtOdgovorDonatora, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 19, Short.MAX_VALUE)
                .addGroup(pnlPreuzimanjeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrihvati)
                    .addComponent(btnOdbij)
                    .addComponent(btnOtkaziZahtev))
                .addGap(24, 24, 24))
        );

        lblBrojNaCekanju.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrojNaCekanju.setForeground(new java.awt.Color(31, 41, 55));
        lblBrojNaCekanju.setText("Na čekanju: 0");

        lblBrojPrihvacenih.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrojPrihvacenih.setForeground(new java.awt.Color(31, 41, 55));
        lblBrojPrihvacenih.setText("Prihvaćeno: 0");

        lblBrojPreuzetih.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBrojPreuzetih.setForeground(new java.awt.Color(31, 41, 55));
        lblBrojPreuzetih.setText("Preuzeto: 0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblNaslov)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnNoviZahtev)
                        .addGap(83, 83, 83)
                        .addComponent(btnOsvezi)
                        .addGap(237, 237, 237))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblPodnaslov)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(81, 81, 81)
                .addComponent(lblBrojNaCekanju)
                .addGap(187, 187, 187)
                .addComponent(lblBrojPrihvacenih)
                .addGap(198, 198, 198)
                .addComponent(lblBrojPreuzetih)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 773, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(21, 21, 21)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(lblNemaZahteva)
                                            .addComponent(lblBrojZahteva)))
                                    .addComponent(jScrollPane1, 300, 535, Short.MAX_VALUE))
                                .addGap(25, 25, 25)
                                .addComponent(pnlPreuzimanje, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 773, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtPretragaZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, 245, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(57, 57, 57)
                                        .addComponent(jLabel1)
                                        .addGap(26, 26, 26)
                                        .addComponent(cmbStatusZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(46, 46, 46))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNaslov)
                    .addComponent(btnNoviZahtev)
                    .addComponent(btnOsvezi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPodnaslov)
                .addGap(18, 18, 18)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 3, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBrojNaCekanju)
                    .addComponent(lblBrojPrihvacenih)
                    .addComponent(lblBrojPreuzetih))
                .addGap(14, 14, 14)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtPretragaZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbStatusZahteva, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGap(36, 36, 36)
                        .addComponent(jScrollPane1, 180, 398, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblBrojZahteva)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblNemaZahteva)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 14, Short.MAX_VALUE)
                        .addComponent(pnlPreuzimanje, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(34, 34, 34))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNoviZahtev;
    private javax.swing.JButton btnOdbij;
    private javax.swing.JButton btnOsvezi;
    private javax.swing.JButton btnOtkaziZahtev;
    private javax.swing.JButton btnPrihvati;
    private javax.swing.JCheckBox chkPotvrdioDonator;
    private javax.swing.JCheckBox chkPotvrdioPrimalac;
    private javax.swing.JComboBox<String> cmbStatusZahteva;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblBrojNaCekanju;
    private javax.swing.JLabel lblBrojPreuzetih;
    private javax.swing.JLabel lblBrojPrihvacenih;
    private javax.swing.JLabel lblBrojZahteva;
    private javax.swing.JLabel lblDatumPreuzimanja;
    private javax.swing.JLabel lblDetaljDatum;
    private javax.swing.JLabel lblDetaljDonator;
    private javax.swing.JLabel lblDetaljKolicina;
    private javax.swing.JLabel lblDetaljNapomena;
    private javax.swing.JLabel lblDetaljPonuda;
    private javax.swing.JLabel lblDetaljPrimalac;
    private javax.swing.JLabel lblDetaljStatus;
    private javax.swing.JLabel lblNaslov;
    private javax.swing.JLabel lblNemaZahteva;
    private javax.swing.JLabel lblPodnaslov;
    private javax.swing.JPanel pnlDetaljiZahteva;
    private javax.swing.JPanel pnlPreuzimanje;
    private javax.swing.JTable tblZahtevi;
    private javax.swing.JTextField txtOdgovorDonatora;
    private javax.swing.JTextField txtPretragaZahteva;
    // End of variables declaration//GEN-END:variables
}
