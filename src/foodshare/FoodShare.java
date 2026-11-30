package foodshare;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class FoodShare {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
        }
        SwingUtilities.invokeLater(() -> new LoginFrm().setVisible(true));
        
        
    }
    
}
