package foodshare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class Obavestenja {

    private Obavestenja() {
    }

    public static void upisi(Connection c, int korisnikId, String poruka) throws SQLException {
        String sql = "INSERT INTO obavestenje (korisnik_id, poruka) VALUES (?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, korisnikId);
            ps.setString(2, poruka);
            ps.executeUpdate();
        }
    }

    public static void upisi(int korisnikId, String poruka) throws SQLException {
        try (Connection c = Konekcija.otvori()) {
            upisi(c, korisnikId, poruka);
        }
    }

    public static void upisiAdminima(Connection c, String poruka) throws SQLException {
        String sql = "INSERT INTO obavestenje (korisnik_id, poruka) "
                + "SELECT korisnik_id, ? FROM korisnik "
                + "WHERE uloga = 'administrator' AND status = 'aktivan'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, poruka);
            ps.executeUpdate();
        }
    }

    public static void upisiAdminima(String poruka) throws SQLException {
        try (Connection c = Konekcija.otvori()) {
            upisiAdminima(c, poruka);
        }
    }
}
