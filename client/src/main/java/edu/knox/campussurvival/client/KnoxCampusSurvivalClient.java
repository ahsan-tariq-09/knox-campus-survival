package edu.knox.campussurvival.client;

import edu.knox.campussurvival.client.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class KnoxCampusSurvivalClient {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Swing falls back to the default look and feel.
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
