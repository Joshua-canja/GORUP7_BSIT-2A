package main;

import javax.swing.UIManager;
import view.Login;

/**
 * The main entry point for the application.
 * This class will launch the Login window.
 */
public class Main {

    public static void main(String[] args) {
        try {
            // Set the Nimbus look and feel for a more modern appearance
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // If Nimbus is not available, just use the default
            e.printStackTrace();
        }

        // Run the Login GUI
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Login().setVisible(true);
            }
        });
    }
}