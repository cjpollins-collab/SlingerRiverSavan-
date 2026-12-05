
package Tests;

import GUI.GamePanel;
import Engine.GameEngine;
import World.Location;
import characters.Gunner;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class GamePanelTest {

    private GameEngine createGame() {
        GameEngine game = new GameEngine();
        game.getParty().addMember(new Gunner("Sasha"));
        return game;
    }

    private JButton findButton(
            GamePanel panel,
            String buttonText) {

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JButton) {

                JButton button = (JButton) component;

                if (button.getText().equals(buttonText)) {
                    return button;
                }
            }
        }

        return null;
    }

    private JTextArea findTextArea(GamePanel panel) {

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JTextArea) {
                return (JTextArea) component;
            }
        }

        return null;
    }

    private java.util.List<Component> getAllComponents(
            Container container) {

        java.util.List<Component> components =
                new java.util.ArrayList<>();

        for (Component component : container.getComponents()) {

            components.add(component);

            if (component instanceof Container) {
                components.addAll(
                        getAllComponents((Container) component)
                );
            }
        }

        return components;
    }

    private GamePanel createPanel(GameEngine game) {

        return new GamePanel(
                game,
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> {}
        );
    }

    @Test
    public void testGamePanelCreation() {

        GamePanel panel = createPanel(createGame());

        assertNotNull(panel);
    }

    @Test
    public void testGamePanelUsesBorderLayout() {

        GamePanel panel = createPanel(createGame());

        assertTrue(
                panel.getLayout() instanceof BorderLayout
        );
    }

    @Test
    public void testGamePanelBackgroundColor() {

        GamePanel panel = createPanel(createGame());

        assertEquals(
                new Color(40, 35, 30),
                panel.getBackground()
        );
    }

    @Test
    public void testJourneyHeadingIsDisplayed() {

        GamePanel panel = createPanel(createGame());

        boolean found = false;

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JLabel) {

                JLabel label = (JLabel) component;

                if (label.getText().equals("YOUR JOURNEY BEGINS")) {
                    found = true;
                }
            }
        }

        assertTrue(found);
    }

    @Test
    public void testStatusAreaExists() {

        GamePanel panel = createPanel(createGame());

        assertNotNull(findTextArea(panel));
    }

    @Test
    public void testStatusAreaIsNotEditable() {

        GamePanel panel = createPanel(createGame());

        JTextArea area = findTextArea(panel);

        assertFalse(area.isEditable());
    }

    @Test
    public void testUnknownLocationIsDisplayed() {

        GameEngine game = createGame();

        GamePanel panel = createPanel(game);

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains("Unknown Location")
        );
    }

    @Test
    public void testPartyMemberIsDisplayed() {

        GamePanel panel = createPanel(createGame());

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains("Sasha")
        );
    }

    @Test
    public void testPartyHealthIsDisplayed() {

        GameEngine game = createGame();

        GamePanel panel = createPanel(game);

        Gunner gunner = (Gunner) game.getParty()
                .getMembers().get(0);

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains(
                        "HP: " + gunner.getHp()
                                + "/" + gunner.getMaxhp()
                )
        );
    }

    @Test
    public void testLocationNameIsDisplayed() {

        GameEngine game = createGame();

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dangerous desert.",
                        false
                )
        );

        GamePanel panel = createPanel(game);

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains("Dusted Deserts")
        );
    }

    @Test
    public void testAllNavigationButtonsExist() {

        GamePanel panel = createPanel(createGame());

        assertNotNull(findButton(panel, "VIEW PARTY"));
        assertNotNull(findButton(panel, "WORLD MAP"));
        assertNotNull(findButton(panel, "MAIN MENU"));
        assertNotNull(findButton(panel, "BOUNTY BOARD"));
        assertNotNull(findButton(panel, "REST"));
        assertNotNull(findButton(panel, "VISIT SHOP"));
    }

    @Test
    public void testLocationButtonsHiddenWithoutLocation() {

        GamePanel panel = createPanel(createGame());

        assertFalse(
                findButton(panel, "BOUNTY BOARD").isVisible()
        );

        assertFalse(
                findButton(panel, "REST").isVisible()
        );

        assertFalse(
                findButton(panel, "VISIT SHOP").isVisible()
        );
    }

    @Test
    public void testSafeZoneShowsRestAndShopButtons() {

        GameEngine game = createGame();

        game.getGameMap().addLocation(
                new Location(
                        "Oasis Town",
                        "A peaceful settlement.",
                        true
                )
        );

        GamePanel panel = createPanel(game);

        assertFalse(
                findButton(panel, "BOUNTY BOARD").isVisible()
        );

        assertTrue(
                findButton(panel, "REST").isVisible()
        );

        assertTrue(
                findButton(panel, "VISIT SHOP").isVisible()
        );
    }

    @Test
    public void testDangerousLocationShowsBountyButton() {

        GameEngine game = createGame();

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dangerous desert.",
                        false
                )
        );

        GamePanel panel = createPanel(game);

        assertTrue(
                findButton(panel, "BOUNTY BOARD").isVisible()
        );

        assertFalse(
                findButton(panel, "REST").isVisible()
        );

        assertFalse(
                findButton(panel, "VISIT SHOP").isVisible()
        );
    }

    @Test
    public void testPartyButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> called.set(true),
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> {}
        );

        findButton(panel, "VIEW PARTY").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testMapButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> {},
                () -> called.set(true),
                () -> {},
                () -> {},
                () -> {},
                () -> {}
        );

        findButton(panel, "WORLD MAP").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testMenuButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> {},
                () -> {},
                () -> called.set(true),
                () -> {},
                () -> {},
                () -> {}
        );

        findButton(panel, "MAIN MENU").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testBountyButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> {},
                () -> {},
                () -> {},
                () -> called.set(true),
                () -> {},
                () -> {}
        );

        findButton(panel, "BOUNTY BOARD").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testRestButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> called.set(true),
                () -> {}
        );

        findButton(panel, "REST").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testShopButtonRunsCallback() {

        AtomicBoolean called = new AtomicBoolean(false);

        GamePanel panel = new GamePanel(
                createGame(),
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> {},
                () -> called.set(true)
        );

        findButton(panel, "VISIT SHOP").doClick();

        assertTrue(called.get());
    }

    @Test
    public void testRefreshUpdatesPartyHealth() {

        GameEngine game = createGame();

        GamePanel panel = createPanel(game);

        Gunner gunner = (Gunner) game.getParty()
                .getMembers().get(0);

        gunner.takeDamageIgnoringDefense(30);

        panel.refreshGameScreen();

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains(
                        "HP: " + gunner.getHp()
                                + "/" + gunner.getMaxhp()
                )
        );
    }

    @Test
    public void testRefreshUpdatesLocation() {

        GameEngine game = createGame();

        GamePanel panel = createPanel(game);

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dangerous desert.",
                        false
                )
        );

        panel.refreshGameScreen();

        JTextArea area = findTextArea(panel);

        assertTrue(
                area.getText().contains("Dusted Deserts")
        );
    }
}
