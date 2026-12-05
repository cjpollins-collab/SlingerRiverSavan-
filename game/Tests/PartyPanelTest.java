
package Tests;

import GUI.PartyPanel;
import Engine.GameEngine;
import Items.Weapon;
import Items.Armor;
import characters.Gunner;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PartyPanelTest {

    private void findComponents(
            Container container,
            Class<?> componentType,
            List<Component> results) {

        for (Component component : container.getComponents()) {
            if (componentType.isInstance(component)) {
                results.add(component);
            }

            if (component instanceof Container) {
                findComponents(
                        (Container) component,
                        componentType,
                        results
                );
            }
        }
    }

    private List<JLabel> getLabels(PartyPanel panel) {
        List<Component> components = new ArrayList<>();

        findComponents(panel, JLabel.class, components);

        List<JLabel> labels = new ArrayList<>();

        for (Component component : components) {
            labels.add((JLabel) component);
        }

        return labels;
    }

    private List<JProgressBar> getProgressBars(PartyPanel panel) {
        List<Component> components = new ArrayList<>();

        findComponents(panel, JProgressBar.class, components);

        List<JProgressBar> bars = new ArrayList<>();

        for (Component component : components) {
            bars.add((JProgressBar) component);
        }

        return bars;
    }

    private boolean containsLabel(
            PartyPanel panel,
            String expectedText) {

        for (JLabel label : getLabels(panel)) {
            if (label.getText().contains(expectedText)) {
                return true;
            }
        }

        return false;
    }

    @Test
    public void testPanelCreation() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        assertNotNull(panel);
        assertTrue(panel.getLayout() instanceof BorderLayout);
    }

    @Test
    public void testPartyTitleIsDisplayed() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "YOUR PARTY"));
    }

    @Test
    public void testGoldIsDisplayed() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(
                panel,
                "Gold: " + game.getParty().getGold()
        ));
    }

    @Test
    public void testInventoryButtonIsDisplayed() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        List<Component> components = new ArrayList<>();

        findComponents(panel, JButton.class, components);

        boolean found = false;

        for (Component component : components) {
            JButton button = (JButton) component;

            if (button.getText().equals("INVENTORY")) {
                found = true;
            }
        }

        assertTrue(found);
    }

    @Test
    public void testEmptyPartyDisplaysNoCharacterCards() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        assertTrue(getProgressBars(panel).isEmpty());
    }

    @Test
    public void testPartyMemberNameIsDisplayed() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Lucky"));
    }

    @Test
    public void testPartyMemberHealthIsDisplayed() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(
                panel,
                "HP: " + gunner.getHp() + " / " + gunner.getMaxhp()
        ));
    }

    @Test
    public void testHealthBarDisplaysCorrectHealth() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        gunner.takeDamageIgnoringDefense(40);

        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        List<JProgressBar> bars = getProgressBars(panel);

        assertEquals(1, bars.size());
        assertEquals(gunner.getHp(), bars.get(0).getValue());
        assertEquals(gunner.getMaxhp(), bars.get(0).getMaximum());
        assertTrue(bars.get(0).isStringPainted());
    }

    @Test
    public void testLivingCharacterDisplaysAliveStatus() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Alive"));
    }

    @Test
    public void testDefeatedCharacterDisplaysDownStatus() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        gunner.takeDamageIgnoringDefense(999);

        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Down"));
    }

    @Test
    public void testUnequippedCharacterDisplaysNoEquipment() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Weapon: None"));
        assertTrue(containsLabel(panel, "Armor: None"));
    }

    @Test
    public void testEquippedWeaponIsDisplayed() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");

        Weapon weapon = new Weapon(
                "Iron Rifle",
                "A reliable rifle.",
                50,
                15
        );

        gunner.getEquipment().equipWeapon(weapon);
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Iron Rifle"));
        assertTrue(containsLabel(panel, "Attack Bonus: +15"));
    }

    @Test
    public void testEquippedArmorIsDisplayed() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");

        Armor armor = new Armor(
                "Iron Armor",
                "Protective armor.",
                60,
                20
        );

        gunner.getEquipment().equipArmor(armor);
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Iron Armor"));
        assertTrue(containsLabel(panel, "Defense Bonus: +20"));
    }

    @Test
    public void testMultiplePartyMembersAreDisplayed() {
        GameEngine game = new GameEngine();

        Gunner first = new Gunner("Lucky");
        Gunner second = new Gunner("Rook");

        game.getParty().addMember(first);
        game.getParty().addMember(second);

        PartyPanel panel = new PartyPanel(game);

        assertTrue(containsLabel(panel, "Lucky"));
        assertTrue(containsLabel(panel, "Rook"));
        assertEquals(2, getProgressBars(panel).size());
    }

    @Test
    public void testRefreshPartyUpdatesGold() {
        GameEngine game = new GameEngine();

        PartyPanel panel = new PartyPanel(game);

        game.getParty().addGold(50);
        panel.refreshParty();

        assertTrue(containsLabel(
                panel,
                "Gold: " + game.getParty().getGold()
        ));
    }

    @Test
    public void testRefreshPartyUpdatesHealth() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        PartyPanel panel = new PartyPanel(game);

        gunner.takeDamageIgnoringDefense(30);
        panel.refreshParty();

        assertTrue(containsLabel(
                panel,
                "HP: " + gunner.getHp() + " / " + gunner.getMaxhp()
        ));

        assertEquals(
                gunner.getHp(),
                getProgressBars(panel).get(0).getValue()
        );
    }

    @Test
    public void testRefreshPartyDisplaysNewMember() {
        GameEngine game = new GameEngine();

        Gunner first = new Gunner("Lucky");
        game.getParty().addMember(first);

        PartyPanel panel = new PartyPanel(game);

        Gunner second = new Gunner("Rook");
        game.getParty().addMember(second);

        panel.refreshParty();

        assertTrue(containsLabel(panel, "Lucky"));
        assertTrue(containsLabel(panel, "Rook"));
        assertEquals(2, getProgressBars(panel).size());
    }
}
