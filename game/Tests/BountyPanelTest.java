
package Tests;

import GUI.BountyPanel;
import Engine.GameEngine;
import World.Bounty;
import World.Chapter;
import World.Location;

import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class BountyPanelTest {

    private void addLocation(GameEngine game, String name) {
        game.getGameMap().addLocation(
                new Location(name, "A test location.", true)
        );
    }

    private Chapter createChapterWithBounties() {
        Chapter chapter = new Chapter(
                1,
                "The Beginning",
                "Darkness threatens the kingdom."
        );

        chapter.addBounty(new Bounty(
                "Bandit Hunt",
                "Defeat the bandits.",
                3,
                100,
                50,
                2
        ));

        chapter.addBounty(new Bounty(
                "Bandit Leader",
                "Defeat the bandit leader.",
                1,
                150,
                75,
                2
        ));

        return chapter;
    }

    private void addChapter(GameEngine game, Chapter chapter) {
        game.addChapter(chapter);
    }

    private void findComponents(
            Container container,
            Class<?> componentType,
            java.util.List<Component> results) {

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

    private java.util.List<JButton> getButtons(BountyPanel panel) {
        java.util.List<Component> components =
                new java.util.ArrayList<>();

        findComponents(panel, JButton.class, components);

        java.util.List<JButton> buttons =
                new java.util.ArrayList<>();

        for (Component component : components) {
            buttons.add((JButton) component);
        }

        return buttons;
    }

    private java.util.List<JLabel> getLabels(BountyPanel panel) {
        java.util.List<Component> components =
                new java.util.ArrayList<>();

        findComponents(panel, JLabel.class, components);

        java.util.List<JLabel> labels =
                new java.util.ArrayList<>();

        for (Component component : components) {
            labels.add((JLabel) component);
        }

        return labels;
    }

    private java.util.List<JProgressBar> getProgressBars(
            BountyPanel panel) {

        java.util.List<Component> components =
                new java.util.ArrayList<>();

        findComponents(panel, JProgressBar.class, components);

        java.util.List<JProgressBar> bars =
                new java.util.ArrayList<>();

        for (Component component : components) {
            bars.add((JProgressBar) component);
        }

        return bars;
    }

    private boolean containsLabel(
            BountyPanel panel,
            String expectedText) {

        for (JLabel label : getLabels(panel)) {
            if (label.getText().contains(expectedText)) {
                return true;
            }
        }

        return false;
    }

    private JButton findButton(
            BountyPanel panel,
            String buttonText) {

        for (JButton button : getButtons(panel)) {
            if (button.getText().equals(buttonText)) {
                return button;
            }
        }

        return null;
    }

    @Test
    public void testPanelCreation() {
        GameEngine game = new GameEngine();

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertNotNull(panel);
        assertTrue(panel.getLayout() instanceof BorderLayout);
    }

    @Test
    public void testNoLocationDisplaysMessage() {
        GameEngine game = new GameEngine();

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertTrue(containsLabel(
                panel,
                "Choose a location first."
        ));
    }

    @Test
    public void testLocationWithoutBountyBoardDisplaysMessage() {
        GameEngine game = new GameEngine();

        addLocation(game, "Eldoria Village");

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertTrue(containsLabel(
                panel,
                "There is no bounty board at this location."
        ));
    }

    @Test
    public void testMissingChapterDisplaysMessage() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertTrue(containsLabel(
                panel,
                "This chapter has not been unlocked yet."
        ));
    }

    @Test
    public void testChapterTitleAndStoryAreDisplayed() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertTrue(containsLabel(
                panel,
                "CHAPTER 1: The Beginning"
        ));

        assertTrue(containsLabel(
                panel,
                "Darkness threatens the kingdom."
        ));
    }

    @Test
    public void testBountyNamesAreDisplayed() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertTrue(containsLabel(panel, "Bandit Hunt"));
        assertTrue(containsLabel(panel, "Bandit Leader"));
    }

    @Test
    public void testBountyProgressAndRewardsAreDisplayed() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        Bounty bounty = chapter.getBounty().get(0);
        bounty.addProgress(1);

        BountyPanel panel = new BountyPanel(game, selected -> {});

        assertTrue(containsLabel(panel, "Progress: 1 / 3"));
        assertTrue(containsLabel(panel, "Reward: 100 XP | 50 Gold"));
    }

    @Test
    public void testProgressBarDisplaysBountyProgress() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        chapter.getBounty().get(0).addProgress(2);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        java.util.List<JProgressBar> bars =
                getProgressBars(panel);

        assertEquals(2, bars.size());
        assertEquals(2, bars.get(0).getValue());
        assertEquals(3, bars.get(0).getMaximum());
    }

    @Test
    public void testUnlockedBountyDisplaysHuntButton() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        assertNotNull(findButton(panel, "HUNT BOUNTY"));
    }

    @Test
    public void testHuntButtonCallsCallback() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        AtomicReference<Bounty> selectedBounty =
                new AtomicReference<>();

        BountyPanel panel = new BountyPanel(
                game,
                selectedBounty::set
        );

        JButton huntButton = findButton(panel, "HUNT BOUNTY");

        assertNotNull(huntButton);

        huntButton.doClick();

        assertEquals(
                chapter.getBounty().get(0),
                selectedBounty.get()
        );
    }

    @Test
    public void testLockedBountyDoesNotDisplayHuntButton() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        // The first bounty is unlocked automatically.
        // The second bounty remains locked.
        assertEquals(2, chapter.getBounty().size());
        assertTrue(chapter.getBounty().get(0).isUnlocked());
        assertFalse(chapter.getBounty().get(1).isUnlocked());

        // Only one Hunt Bounty button should appear.
        long huntButtonCount = getButtons(panel).stream()
                .filter(button ->
                        button.getText().equals("HUNT BOUNTY"))
                .count();

        assertEquals(1, huntButtonCount);
    }

    @Test
    public void testRefreshBountiesUpdatesDisplayedProgress() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        chapter.getBounty().get(0).addProgress(2);

        panel.refreshBounties();

        assertTrue(containsLabel(panel, "Progress: 2 / 3"));
    }

    @Test
    public void testCompletedBountyDisplaysCompletedStatus() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        Bounty bounty = chapter.getBounty().get(0);
        bounty.addProgress(3);

        BountyPanel panel = new BountyPanel(game, selected -> {});

        assertTrue(containsLabel(
                panel,
                "COMPLETED - REWARDS AVAILABLE"
        ));
    }

    @Test
    public void testCompletedBountyDoesNotDisplayHuntButton() {
        GameEngine game = new GameEngine();

        addLocation(game, "Dusted Deserts");

        Chapter chapter = createChapterWithBounties();
        addChapter(game, chapter);

        chapter.getBounty().get(0).addProgress(3);

        BountyPanel panel = new BountyPanel(game, bounty -> {});

        // The first bounty is completed, so only the second
        // bounty should have a Hunt Bounty button if unlocked.
        assertEquals(
                0,
                getButtons(panel).stream()
                        .filter(button ->
                                button.getText().equals("HUNT BOUNTY"))
                        .count()
        );
    }
}
