
package Tests;

import GUI.WorldMapPanel;
import Engine.GameEngine;
import World.Location;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class WorldMapPanelTest {

    private JButton findButton(WorldMapPanel panel, String text) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JScrollPane) {
                JScrollPane scrollPane = (JScrollPane) component;
                JPanel locationPanel =
                        (JPanel) scrollPane.getViewport().getView();

                for (Component button : locationPanel.getComponents()) {
                    if (button instanceof JButton) {
                        JButton locationButton = (JButton) button;

                        if (locationButton.getText().equals(text)) {
                            return locationButton;
                        }
                    }
                }
            }
        }

        return null;
    }

    private JLabel findLocationLabel(WorldMapPanel panel) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JPanel) {
                JPanel informationPanel = (JPanel) component;

                for (Component child : informationPanel.getComponents()) {
                    if (child instanceof JLabel) {
                        return (JLabel) child;
                    }
                }
            }
        }

        return null;
    }

    private JTextArea findDescriptionArea(WorldMapPanel panel) {
        for (Component component : panel.getComponents()) {
            if (component instanceof JPanel) {
                JPanel informationPanel = (JPanel) component;

                for (Component child : informationPanel.getComponents()) {
                    if (child instanceof JTextArea) {
                        return (JTextArea) child;
                    }
                }
            }
        }

        return null;
    }

    @Test
    public void testPanelCreation() {
        GameEngine game = new GameEngine();

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        assertNotNull(panel);
        assertTrue(panel.getLayout() instanceof BorderLayout);
    }

    @Test
    public void testInitialLocationIsDisplayed() {
        GameEngine game = new GameEngine();

        Location village = new Location(
                "Eldoria Village",
                "A peaceful village.",
                true
        );

        game.getGameMap().addLocation(village);

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        JLabel label = findLocationLabel(panel);

        assertNotNull(label);
        assertEquals("Eldoria Village", label.getText());
    }

    @Test
    public void testLocationButtonsAreDisplayed() {
        GameEngine game = new GameEngine();

        game.getGameMap().addLocation(
                new Location("Eldoria Village", "A village.", true)
        );

        game.getGameMap().addLocation(
                new Location("Blighted Forest", "A forest.", false)
        );

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        assertNotNull(findButton(panel, "Eldoria Village (CURRENT)"));
        assertNotNull(findButton(panel, "Blighted Forest (NEW)"));
    }

    @Test
    public void testClickingLocationButtonChangesLocation() {
        GameEngine game = new GameEngine();

        Location village = new Location(
                "Eldoria Village", "A peaceful village.", true
        );

        Location forest = new Location(
                "Blighted Forest", "A corrupted forest.", false
        );

        game.getGameMap().addLocation(village);
        game.getGameMap().addLocation(forest);

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        JButton forestButton = findButton(panel, "Blighted Forest (NEW)");

        assertNotNull(forestButton);

        forestButton.doClick();

        assertEquals(forest, game.getCurrentLocation());
        assertTrue(forest.isDiscovered());
    }

    @Test
    public void testClickingLocationUpdatesDisplayedInformation() {
        GameEngine game = new GameEngine();

        game.getGameMap().addLocation(
                new Location("Eldoria Village", "A peaceful village.", true)
        );

        Location forest = new Location(
                "Blighted Forest",
                "A corrupted forest.",
                false
        );

        game.getGameMap().addLocation(forest);

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        JButton forestButton = findButton(panel, "Blighted Forest (NEW)");

        assertNotNull(forestButton);
        forestButton.doClick();

        JLabel label = findLocationLabel(panel);
        JTextArea description = findDescriptionArea(panel);

        assertEquals("Blighted Forest", label.getText());
        assertTrue(description.getText().contains("A corrupted forest."));
        assertTrue(description.getText().contains("Safe Zone: No"));
        assertTrue(description.getText().contains("Discovered: Yes"));
    }

    @Test
    public void testRefreshMapUpdatesLocationButtons() {
        GameEngine game = new GameEngine();

        game.getGameMap().addLocation(
                new Location("Eldoria Village", "A village.", true)
        );

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        game.getGameMap().addLocation(
                new Location("Blighted Forest", "A forest.", false)
        );

        panel.refreshMap();

        assertNotNull(findButton(panel, "Blighted Forest (NEW)"));
    }

    @Test
    public void testDescriptionAreaIsNotEditable() {
        GameEngine game = new GameEngine();

        game.getGameMap().addLocation(
                new Location("Eldoria Village", "A village.", true)
        );

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        JTextArea description = findDescriptionArea(panel);

        assertNotNull(description);
        assertFalse(description.isEditable());
    }

    @Test
    public void testLocationButtonShowsCurrentAfterTravel() {
        GameEngine game = new GameEngine();

        game.getGameMap().addLocation(
                new Location("Eldoria Village", "A village.", true)
        );

        game.getGameMap().addLocation(
                new Location("Blighted Forest", "A forest.", false)
        );

        WorldMapPanel panel = new WorldMapPanel(game, location -> {});

        JButton forestButton = findButton(panel, "Blighted Forest (NEW)");

        assertNotNull(forestButton);
        forestButton.doClick();

        JButton updatedButton = findButton(
                panel,
                "Blighted Forest (CURRENT)"
        );

        assertNotNull(updatedButton);
    }
}
