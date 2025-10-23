import javax.swing.*;
import java.awt.*;

public class App {
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            JFrame frame = new JFrame("Space Invaders");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            SpaceInvaders spaceInvaders = new SpaceInvaders();
            frame.add(spaceInvaders);
            frame.pack(); // Uses SpaceInvaders panel's preferred size
            frame.setLocationRelativeTo(null);
            spaceInvaders.requestFocusInWindow();
            frame.setVisible(true);
        });
    }
}
