package game;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ETHRONA — Chronicles of Ethiopia");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(true);

            GameScreen screen = new GameScreen();
            frame.add(screen);
            frame.pack();
            frame.setMinimumSize(new Dimension(640, 360));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            screen.requestFocusInWindow();
        });
    }
}
