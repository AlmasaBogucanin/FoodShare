package foodshare;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Konekcija {

    private static final String URL = System.getenv().getOrDefault(
            "FOODSHARE_DB_URL",
            "jdbc:mysql://localhost:3306/foodshare"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Europe/Belgrade"
            + "&characterEncoding=UTF-8");

    private static final String KORISNIK = System.getenv().getOrDefault("FOODSHARE_DB_USER", "root");
    private static final String LOZINKA = System.getenv().getOrDefault("FOODSHARE_DB_PASS", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC drajver nije na classpath-u.");
        }
    }

    private Konekcija() {
    }

    public static Connection otvori() throws SQLException {
        return DriverManager.getConnection(URL, KORISNIK, LOZINKA);
    }

    public static void testiraj() throws SQLException {
        try (Connection c = otvori()) {
            if (!c.isValid(3)) {
                throw new SQLException("Konekcija nije validna.");
            }
        }
    }
}
