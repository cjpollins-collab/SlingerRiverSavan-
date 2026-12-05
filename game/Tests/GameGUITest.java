
package Tests;

import GUI.GameGUI;
import GUI.BattlePanel;
import Engine.GameEngine;
import World.Location;
import characters.Gunner;
import characters.Bandit;
import characters.Enemy;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameGUITest {

    private GameEngine createGame() {
        GameEngine game = new GameEngine();
        game.getParty().addMember(new Gunner("Sasha"));
        return game;
    }

    private void setField(
            Object object,
            String fieldName,
            Object value) throws Exception {

        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    private Object invokeMethod(
            Object object,
            String methodName,
            Class<?>[] parameterTypes,
            Object... arguments) throws Exception {

        Method method = object.getClass().getDeclaredMethod(
                methodName,
                parameterTypes
        );

        method.setAccessible(true);

        return method.invoke(object, arguments);
    }

    @Test
    public void testGameGUIConstructor() {

        GameGUI gui = new GameGUI(createGame());

        assertNotNull(gui);
    }

    @Test
    public void testGameGUIConstructorAcceptsGameEngine() {

        GameEngine game = createGame();

        GameGUI gui = new GameGUI(game);

        assertNotNull(gui);
    }

    @Test
    public void testHasLivingPartyMemberReturnsTrue()
            throws Exception {

        GameGUI gui = new GameGUI(createGame());

        boolean result = (boolean) invokeMethod(
                gui,
                "hasLivingPartyMember",
                new Class<?>[]{}
        );

        assertTrue(result);
    }

    @Test
    public void testHasLivingPartyMemberReturnsFalseWhenPartyIsEmpty()
            throws Exception {

        GameEngine game = new GameEngine();

        GameGUI gui = new GameGUI(game);

        boolean result = (boolean) invokeMethod(
                gui,
                "hasLivingPartyMember",
                new Class<?>[]{}
        );

        assertFalse(result);
    }

    @Test
    public void testHasLivingPartyMemberReturnsFalseWhenAllMembersAreDown()
            throws Exception {

        GameEngine game = createGame();

        Gunner gunner = (Gunner) game.getParty()
                .getMembers().get(0);

        gunner.takeDamageIgnoringDefense(gunner.getHp());

        GameGUI gui = new GameGUI(game);

        boolean result = (boolean) invokeMethod(
                gui,
                "hasLivingPartyMember",
                new Class<?>[]{}
        );

        assertFalse(result);
    }

    @Test
    public void testUpdateLocationButtonsWhenNoLocation()
            throws Exception {

        GameEngine game = new GameEngine();

        GameGUI gui = new GameGUI(game);

        JButton bountyButton = new JButton();
        JButton restButton = new JButton();
        JButton shopButton = new JButton();

        setField(gui, "bountyButton", bountyButton);
        setField(gui, "restButton", restButton);
        setField(gui, "shopButton", shopButton);

        invokeMethod(
                gui,
                "updateLocationButtons",
                new Class<?>[]{}
        );

        assertFalse(bountyButton.isVisible());
        assertFalse(restButton.isVisible());
        assertFalse(shopButton.isVisible());
    }

    @Test
    public void testUpdateLocationButtonsInSafeZone()
            throws Exception {

        GameEngine game = createGame();

        game.getGameMap().addLocation(
                new Location(
                        "Oasis Town",
                        "A peaceful settlement.",
                        true
                )
        );

        GameGUI gui = new GameGUI(game);

        JButton bountyButton = new JButton();
        JButton restButton = new JButton();
        JButton shopButton = new JButton();

        setField(gui, "bountyButton", bountyButton);
        setField(gui, "restButton", restButton);
        setField(gui, "shopButton", shopButton);

        invokeMethod(
                gui,
                "updateLocationButtons",
                new Class<?>[]{}
        );

        assertFalse(bountyButton.isVisible());
        assertTrue(restButton.isVisible());
        assertTrue(shopButton.isVisible());
    }

    @Test
    public void testUpdateLocationButtonsOutsideSafeZone()
            throws Exception {

        GameEngine game = createGame();

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dangerous desert.",
                        false
                )
        );

        GameGUI gui = new GameGUI(game);

        JButton bountyButton = new JButton();
        JButton restButton = new JButton();
        JButton shopButton = new JButton();

        setField(gui, "bountyButton", bountyButton);
        setField(gui, "restButton", restButton);
        setField(gui, "shopButton", shopButton);

        invokeMethod(
                gui,
                "updateLocationButtons",
                new Class<?>[]{}
        );

        assertTrue(bountyButton.isVisible());
        assertFalse(restButton.isVisible());
        assertFalse(shopButton.isVisible());
    }

    @Test
    public void testStartBattleCreatesBattlePanel()
            throws Exception {

        GameEngine game = createGame();

        GameGUI gui = new GameGUI(game);

        JPanel mainPanel = new JPanel(new CardLayout());
        CardLayout cardLayout = (CardLayout) mainPanel.getLayout();

        setField(gui, "mainPanel", mainPanel);
        setField(gui, "cardLayout", cardLayout);

        List<Enemy> enemies = new ArrayList<>();
        enemies.add(new Bandit());

        invokeMethod(
                gui,
                "startBattle",
                new Class<?>[]{
                        List.class,
                        String.class,
                        String.class
                },
                enemies,
                "MAP",
                null
        );

        assertEquals(1, mainPanel.getComponentCount());

        assertTrue(
                mainPanel.getComponent(0) instanceof BattlePanel
        );
    }

    @Test
    public void testStartBattleDisplaysBattleScreen()
            throws Exception {

        GameEngine game = createGame();

        GameGUI gui = new GameGUI(game);

        JPanel mainPanel = new JPanel(new CardLayout());
        CardLayout cardLayout = (CardLayout) mainPanel.getLayout();

        setField(gui, "mainPanel", mainPanel);
        setField(gui, "cardLayout", cardLayout);

        List<Enemy> enemies = new ArrayList<>();
        enemies.add(new Bandit());

        invokeMethod(
                gui,
                "startBattle",
                new Class<?>[]{
                        List.class,
                        String.class,
                        String.class
                },
                enemies,
                "MAP",
                null
        );

        BattlePanel battlePanel =
                (BattlePanel) mainPanel.getComponent(0);

        assertNotNull(battlePanel);
        assertEquals(1, mainPanel.getComponentCount());
        assertTrue(battlePanel.isVisible());
    }
}
