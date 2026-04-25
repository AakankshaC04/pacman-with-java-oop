package game;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import utilities.InvalidMapException;

public class PacManGame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                GameController controller = new GameController();
                controller.start();
            } catch (InvalidMapException e) { // specific checked exception
                JOptionPane.showMessageDialog(null, "Failed to load map: " + e.getMessage());
            }
        });
    }
}
