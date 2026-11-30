package foodshare;

public class Sesija {
    private static int id;
    private static String korisnickoIme, naziv;
    private static boolean admin, donator, primalac;

    public static void prijavi(int id, String korisnickoIme, String naziv,
                               boolean admin, boolean donator, boolean primalac) {
        Sesija.id = id; Sesija.korisnickoIme = korisnickoIme; Sesija.naziv = naziv;
        Sesija.admin = admin; Sesija.donator = donator; Sesija.primalac = primalac;
    }

    public static void odjavi() {
        id = 0; korisnickoIme = null; naziv = null;
        admin = false; donator = false; primalac = false;
    }

    public static int getId() { return id; }
    public static String getKorisnickoIme() { return korisnickoIme; }
    public static String getNaziv() { return naziv; }
    public static boolean jeAdmin() { return admin; }
    public static boolean jeDonator() { return donator; }
    public static boolean jePrimalac() { return primalac; }
}
