
package Tests;

import GUI.BattlePanel;
import Engine.GameEngine;
import characters.Gunner;
import characters.Bandit;
import characters.Enemy;
import characters.GameCharacter;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BattlePanelTest {

    private GameEngine createGame() {
        GameEngine game = new GameEngine();

        game.getParty().addMember(
                new Gunner("Sasha")
        );

        return game;
    }

    private List<Enemy> createEnemies() {
        List<Enemy> enemies = new ArrayList<>();

        enemies.add(new Bandit());

        return enemies;
    }

    private List<Component> getAllComponents(
            Container container) {

        List<Component> components = new ArrayList<>();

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

    private JButton findButton(
            BattlePanel panel,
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

    private boolean containsLabel(
            BattlePanel panel,
            String expectedText) {

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JLabel) {

                JLabel label = (JLabel) component;

                if (label.getText() != null
                        && label.getText().contains(expectedText)) {
                    return true;
                }
            }
        }

        return false;
    }

    private List<JComboBox> getComboBoxes(
            BattlePanel panel) {

        List<JComboBox> boxes = new ArrayList<>();

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JComboBox) {
                boxes.add((JComboBox) component);
            }
        }

        return boxes;
    }

    private JTextArea findBattleLog(BattlePanel panel) {

        for (Component component : getAllComponents(panel)) {

            if (component instanceof JTextArea) {
                return (JTextArea) component;
            }
        }

        return null;
    }

    @Test
    public void testBattlePanelCreation() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertNotNull(panel);
    }

    @Test
    public void testBattlePanelUsesBorderLayout() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                panel.getLayout() instanceof BorderLayout
        );
    }

    @Test
    public void testBattleTitleIsDisplayed() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                containsLabel(panel, "BATTLE")
        );
    }

    @Test
    public void testInitialRoundIsDisplayed() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                containsLabel(panel, "Round 1")
        );
    }

    @Test
    public void testCurrentActorIsDisplayed() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                containsLabel(panel, "Current Turn: Sasha")
        );
    }

    @Test
    public void testPartyMemberIsDisplayed() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                containsLabel(panel, "Sasha")
        );
    }

    @Test
    public void testEnemyIsDisplayed() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        assertTrue(
                containsLabel(panel, "Bandit")
        );
    }

    @Test
    public void testEnemyAndAllySelectorsExist() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        List<JComboBox> boxes = getComboBoxes(panel);

        assertEquals(2, boxes.size());
    }

    @Test
    public void testEnemySelectorContainsEnemy() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        List<JComboBox> boxes = getComboBoxes(panel);

        JComboBox enemySelector = boxes.get(0);

        assertEquals(1, enemySelector.getItemCount());
        assertTrue(
                enemySelector.getSelectedItem() instanceof Bandit
        );
    }

    @Test
    public void testAllySelectorContainsLivingPartyMember() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        List<JComboBox> boxes = getComboBoxes(panel);

        JComboBox allySelector = boxes.get(1);

        assertEquals(1, allySelector.getItemCount());
        assertTrue(
                allySelector.getSelectedItem() instanceof Gunner
        );
    }

    @Test
    public void testShootButtonExistsAndIsEnabled() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Shoot");

        assertNotNull(button);
        assertTrue(button.isEnabled());
    }

    @Test
    public void testAbilityButtonShowsGunnerAbility() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Rapid Fire");

        assertNotNull(button);
        assertTrue(button.isEnabled());
    }

    @Test
    public void testReloadButtonShowsGunnerReload() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Reload");

        assertNotNull(button);
        assertTrue(button.isEnabled());
    }

    @Test
    public void testRecoverButtonIsDisabledForGunner() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Recover Meds");

        assertNotNull(button);
        assertFalse(button.isEnabled());
    }

    @Test
    public void testDodgeButtonExistsAndIsEnabled() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Dodge");

        assertNotNull(button);
        assertTrue(button.isEnabled());
    }

    @Test
    public void testPotionButtonExistsAndIsEnabled() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Use Potion");

        assertNotNull(button);
        assertTrue(button.isEnabled());
    }

    @Test
    public void testBattleLogExists() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JTextArea log = findBattleLog(panel);

        assertNotNull(log);
        assertFalse(log.isEditable());
    }

    @Test
    public void testBattleLogContainsBattleStart() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JTextArea log = findBattleLog(panel);

        assertTrue(
                log.getText().contains("A battle begins!")
        );

        assertTrue(
                log.getText().contains("Round 1 - Party Turn")
        );
    }

    @Test
    public void testDodgeButtonPerformsAction() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Dodge");

        button.doClick();

        JTextArea log = findBattleLog(panel);

        assertTrue(
                log.getText().contains("Sasha prepares to dodge.")
        );

        assertTrue(
                log.getText().contains("Enemy Turn")
        );
    }

    @Test
    public void testBattleAdvancesToNextRound() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Dodge");

        button.doClick();

        assertTrue(
                containsLabel(panel, "Round 2")
        );
    }

    @Test
    public void testBattleLogUpdatesAfterAction() {

        BattlePanel panel = new BattlePanel(
                createGame(),
                createEnemies(),
                null
        );

        JButton button = findButton(panel, "Dodge");

        button.doClick();

        JTextArea log = findBattleLog(panel);

        assertTrue(
                log.getText().contains("Sasha prepares to dodge.")
        );

        assertTrue(
                log.getText().contains("attacks Sasha")
        );
    }
}
