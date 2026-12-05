
package GUI;

import Engine.GameEngine;
import characters.GameCharacter;

import javax.swing.*;
import java.awt.*;

public class GamePanel extends JPanel {

    private final GameEngine game;
    private final JTextArea gameStatus;

    private final JButton bountyButton;
    private final JButton restButton;
    private final JButton shopButton;

    public GamePanel(
            GameEngine game,
            Runnable onParty,
            Runnable onMap,
            Runnable onMenu,
            Runnable onBounty,
            Runnable onRest,
            Runnable onShop) {

        this.game = game;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(40, 35, 30));

        setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel("YOUR JOURNEY BEGINS");

        heading.setFont(new Font("Serif", Font.BOLD, 32));
        heading.setForeground(new Color(220, 175, 100));

        add(heading, BorderLayout.NORTH);

        gameStatus = new JTextArea();

        gameStatus.setEditable(false);
        gameStatus.setFont(new Font("Monospaced", Font.PLAIN, 18));
        gameStatus.setBackground(new Color(30, 25, 20));
        gameStatus.setForeground(Color.WHITE);
        gameStatus.setMargin(new Insets(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(gameStatus);

        add(scrollPane, BorderLayout.CENTER);

        JButton partyButton = new JButton("VIEW PARTY");
        JButton mapButton = new JButton("WORLD MAP");
        JButton menuButton = new JButton("MAIN MENU");

        bountyButton = new JButton("BOUNTY BOARD");
        restButton = new JButton("REST");
        shopButton = new JButton("VISIT SHOP");
        JButton saveButton = new JButton("SAVE GAME");

        styleButton(partyButton);
        styleButton(mapButton);
        styleButton(menuButton);
        styleButton(bountyButton);
        styleButton(restButton);
        styleButton(shopButton);
        styleButton(saveButton);

        JPanel bottomPanel = new JPanel(
                new GridLayout(2, 4, 10, 10)
        );

        bottomPanel.setBackground(new Color(40, 35, 30));

        bottomPanel.add(partyButton);
        bottomPanel.add(mapButton);
        bottomPanel.add(menuButton);
        bottomPanel.add(bountyButton);
        bottomPanel.add(restButton);
        bottomPanel.add(shopButton);
        bottomPanel.add(saveButton);

        add(bottomPanel, BorderLayout.SOUTH);

        partyButton.addActionListener(e -> onParty.run());
        mapButton.addActionListener(e -> onMap.run());
        menuButton.addActionListener(e -> onMenu.run());
        bountyButton.addActionListener(e -> onBounty.run());
        restButton.addActionListener(e -> onRest.run());
        shopButton.addActionListener(e -> onShop.run());

        saveButton.addActionListener(e -> {

            if (game.saveGame()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Your adventure has been saved successfully!",
                        "Game Saved",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save your adventure.",
                        "Save Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        refreshGameScreen();
    }

    public void refreshGameScreen() {

        StringBuilder status = new StringBuilder();

        status.append("========== CURRENT LOCATION ==========\n");

        if (game.getCurrentLocation() != null) {

            status.append(
                    game.getCurrentLocation().getName()
            ).append("\n");

        } else {

            status.append("Unknown Location\n");
        }

        status.append("\n========== PARTY MEMBERS ==========\n");

        for (GameCharacter member : game.getParty().getMembers()) {

            status.append("\n")
                    .append(member.getName())
                    .append("\nHP: ")
                    .append(member.getHp())
                    .append("/")
                    .append(member.getMaxhp())
                    .append("\n");
        }

        status.append("\n====================================");

        gameStatus.setText(status.toString());

        updateLocationButtons();
    }

    private void updateLocationButtons() {

        if (game.getCurrentLocation() == null) {

            bountyButton.setVisible(false);
            restButton.setVisible(false);
            shopButton.setVisible(false);

            return;
        }

        boolean safeZone = game.getCurrentLocation().isSafeZone();

        bountyButton.setVisible(!safeZone);
        restButton.setVisible(safeZone);
        shopButton.setVisible(safeZone);
    }

    private void styleButton(JButton button) {

        button.setFont(new Font("Serif", Font.BOLD, 18));
        button.setBackground(new Color(120, 75, 40));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(220, 50));
    }
}
