package foodshare;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public final class Evidencija {

    private Evidencija() {
    }

    public static void upisi(Connection c, Integer korisnikId, String akcija, String opis) throws SQLException {
        String sql = "INSERT INTO evidencija_aktivnosti (korisnik_id, akcija, opis) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (korisnikId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, korisnikId);
            }
            ps.setString(2, akcija);
            ps.setString(3, opis);
            ps.executeUpdate();
        }
    }

    public static void upisi(Integer korisnikId, String akcija, String opis) throws SQLException {
        try (Connection c = Konekcija.otvori()) {
            upisi(c, korisnikId, akcija, opis);
        }
    }

    public static void upisi(String akcija, String opis) throws SQLException {
        int id = Sesija.getId();
        upisi(id == 0 ? null : id, akcija, opis);
    }
}
