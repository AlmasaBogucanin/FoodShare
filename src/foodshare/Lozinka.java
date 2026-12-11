package foodshare;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Lozinka {

    public static String hesuj(String lozinka) {
        try {
            byte[] sol = new byte[16];
            new SecureRandom().nextBytes(sol);
            int iteracije = 600000;
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(lozinka.toCharArray(), sol, iteracije, 256))
                .getEncoded();
            Base64.Encoder b64 = Base64.getEncoder();
            return "PBKDF2$" + iteracije + "$" + b64.encodeToString(sol) + "$" + b64.encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean proveri(String lozinka, String sacuvano) {
        try {
            String[] d = sacuvano.split("\\$");
            if (d.length != 4 || !d[0].equals("PBKDF2")) return false;
            int iteracije = Integer.parseInt(d[1]);
            byte[] sol = Base64.getDecoder().decode(d[2]);
            byte[] ocekivani = Base64.getDecoder().decode(d[3]);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(lozinka.toCharArray(), sol, iteracije, ocekivani.length * 8))
                .getEncoded();
            return MessageDigest.isEqual(hash, ocekivani);
        } catch (Exception e) {
            return false;
        }
    }
}
