package bibliotheque;

import bibliotheque.gui.MainFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Configurer le Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Lancer l'application dans le thread EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}