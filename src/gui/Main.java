package gui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // if it fails, Swing just uses its default look
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
