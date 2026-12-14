package game;

import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("ETHRONA — Chronicles of Ethiopia");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(true);

            GameScreen screen = new GameScreen();
            GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            screen.setFullScreenToggle(() -> {
                toggleFullScreen(frame, device);
                SwingUtilities.invokeLater(screen::requestFocusInWindow);
            });
            frame.add(screen);
            frame.pack();
            frame.setMinimumSize(new Dimension(640, 360));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            screen.requestFocusInWindow();
        });
    }

    private static void toggleFullScreen(JFrame frame, GraphicsDevice device) {
        if (frame.isUndecorated()) {
            device.setFullScreenWindow(null);
            frame.dispose();
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            frame.setSize(960, 540);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            return;
        }

        frame.dispose();
        frame.setUndecorated(true);
        frame.setVisible(true);
        if (device.isFullScreenSupported()) {
            device.setFullScreenWindow(frame);
        } else {
            frame.setBounds(device.getDefaultConfiguration().getBounds());
        }
    }
}
