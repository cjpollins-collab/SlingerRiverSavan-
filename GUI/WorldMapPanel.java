
package GUI;

import Engine.GameEngine;
import World.Location;
import java.util.function.Consumer;
import javax.swing.*;
import java.awt.*;

public class WorldMapPanel extends JPanel {

    private final GameEngine game;

    private final JPanel locationPanel;
    private final JLabel currentLocationLabel;
    private final JTextArea descriptionArea;
    private final Consumer<Location> onStartBattle;

    public WorldMapPanel(
            GameEngine game,
            Consumer<Location> onStartBattle) {

        this.game = game;
        this.onStartBattle = onStartBattle;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(35, 25, 20));

        setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Screen title
        JLabel title = new JLabel(
                "WORLD MAP",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Serif", Font.BOLD, 34));
        title.setForeground(new Color(220, 175, 100));

        add(title, BorderLayout.NORTH);

        // Location selection panel
        locationPanel = new JPanel();
        locationPanel.setLayout(
                new GridLayout(0, 1, 10, 10)
        );
        locationPanel.setBackground(new Color(35, 25, 20));

        JScrollPane scrollPane = new JScrollPane(locationPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(
                new Color(35, 25, 20)
        );

        add(scrollPane, BorderLayout.WEST);

        // Location information panel
        JPanel informationPanel = new JPanel(
                new BorderLayout(10, 10)
        );

        informationPanel.setBackground(new Color(45, 35, 28));
        informationPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        currentLocationLabel = new JLabel(
                "Select a location"
        );

        currentLocationLabel.setFont(
                new Font("Serif", Font.BOLD, 24)
        );

        currentLocationLabel.setForeground(
                new Color(220, 175, 100)
        );

        informationPanel.add(
                currentLocationLabel,
                BorderLayout.NORTH
        );

        descriptionArea = new JTextArea();

        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setFont(
                new Font("Serif", Font.PLAIN, 18)
        );

        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setBackground(new Color(45, 35, 28));
        descriptionArea.setMargin(new Insets(10, 10, 10, 10));

        informationPanel.add(
                descriptionArea,
                BorderLayout.CENTER
        );

        add(informationPanel, BorderLayout.CENTER);



        refreshMap();
    }

    // Display all available locations.

    public void refreshMap() {

        locationPanel.removeAll();

        for (Location location :
                game.getGameMap().getLocations()) {

            JButton locationButton = new JButton(
                    location.getName()
            );

            locationButton.setFont(
                    new Font("Serif", Font.BOLD, 17)
            );

            locationButton.setFocusPainted(false);

            // Locked locations cannot be selected.
            if (!location.isUnlocked()) {

                locationButton.setText(
                        location.getName() + " (LOCKED)"
                );

                locationButton.setBackground(
                        new Color(65, 55, 50)
                );

                locationButton.setForeground(Color.LIGHT_GRAY);
                locationButton.setEnabled(false);

            } else {

                locationButton.setBackground(
                        new Color(120, 75, 40)
                );

                locationButton.setForeground(Color.WHITE);

                // Display current location.
                if (location == game.getCurrentLocation()) {

                    locationButton.setText(
                            location.getName() + " (CURRENT)"
                    );

                } else if (!location.isDiscovered()) {

                    locationButton.setText(
                            location.getName() + " (NEW)"
                    );
                }

                locationButton.addActionListener(e -> {

                    boolean success = game.travelTo(
                            location.getName()
                    );

                    if (success) {
                        showLocationInfo(location);
                        refreshMap();
                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Unable to travel to this location."
                        );
                    }
                });
            }

            locationPanel.add(locationButton);
        }

        // Show current location information.
        Location current = game.getCurrentLocation();

        if (current != null) {
            showLocationInfo(current);
        }

        locationPanel.revalidate();
        locationPanel.repaint();
    }


    // Display information about a selected location.
    private void showLocationInfo(Location location) {

        currentLocationLabel.setText(
                location.getName()
        );

        StringBuilder information = new StringBuilder();

        information.append(location.getDescription());

        information.append("\n\n");

        information.append("Safe Zone: ");

        information.append(
                location.isSafeZone() ? "Yes" : "No"
        );

        information.append("\n");

        information.append("Discovered: ");

        information.append(
                location.isDiscovered() ? "Yes" : "No"
        );


        information.append("\n");
        information.append("Status: ");
        information.append(
                location.isUnlocked() ? "Unlocked" : "Locked"
        );
        descriptionArea.setText(information.toString());
    }
}
