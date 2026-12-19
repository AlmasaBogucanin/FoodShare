package foodshare;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class FoodShare {

    public static void main(String[] args) {
        FlatLightLaf.setup();
        UIManager.put("defaultFont",
                new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));

        SwingUtilities.invokeLater(() -> new LoginFrm().setVisible(true));
    }

}
