
package GUI;

import javax.swing.*;
import java.awt.*;

public class MainMenuPanel extends JPanel {

    public MainMenuPanel(
            Runnable onNewGame,
            Runnable onLoadGame,
            Runnable onExit) {

        setLayout(new GridBagLayout());
        setBackground(new Color(35, 25, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(15, 10, 15, 10);

        JLabel title = new JLabel("SLINGER RIVER SAVAN");

        title.setFont(new Font("Serif", Font.BOLD, 48));
        title.setForeground(new Color(220, 175, 100));

        gbc.gridy = 0;
        add(title, gbc);

        JLabel subtitle = new JLabel(
                "Corruption plagues this land."
        );

        subtitle.setFont(new Font("Serif", Font.ITALIC, 22));
        subtitle.setForeground(Color.WHITE);

        gbc.gridy = 1;
        add(subtitle, gbc);

        JButton newGameButton = new JButton("NEW GAME");
        JButton loadGameButton = new JButton("LOAD GAME");
        JButton exitButton = new JButton("EXIT");

        styleButton(newGameButton);
        styleButton(loadGameButton);
        styleButton(exitButton);

        gbc.gridy = 2;
        add(newGameButton, gbc);

        gbc.gridy = 3;
        add(loadGameButton, gbc);

        gbc.gridy = 4;
        add(exitButton, gbc);

        newGameButton.addActionListener(e -> onNewGame.run());
        loadGameButton.addActionListener(e -> onLoadGame.run());
        exitButton.addActionListener(e -> onExit.run());
    }

    private void styleButton(JButton button) {

        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(new Color(120, 75, 40));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(220, 50));
    }
}
