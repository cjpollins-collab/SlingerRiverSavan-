
package Tests;

import Engine.GameEngine;
import characters.Enemy;
import World.Chapter;
import World.Bounty;
import World.Location;
import characters.Gunner;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    @Test
    public void testGameEngineCreation() {
        GameEngine game = new GameEngine();

        assertNotNull(game);
    }

    @Test
    public void testPartyInitialization() {
        GameEngine game = new GameEngine();

        assertNotNull(game.getParty());
    }

    @Test
    public void testMapInitialization() {
        GameEngine game = new GameEngine();

        assertNotNull(game.getGameMap());
    }

    @Test
    public void testShopInitialization() {
        GameEngine game = new GameEngine();

        assertNotNull(game.getShop());

        assertEquals(
                "Oasis Town General Store",
                game.getShop().getName()
        );
    }

    @Test
    public void testShopHasStartingItems() {
        GameEngine game = new GameEngine();

        assertEquals(3, game.getShop().getStock().size());
    }

    @Test
    public void testCurrentChapterInitiallyNull() {
        GameEngine game = new GameEngine();

        assertNull(game.getCurrentChapter());
    }

    @Test
    public void testChaptersInitiallyEmpty() {
        GameEngine game = new GameEngine();

        assertTrue(game.getChapters().isEmpty());
    }

    @Test
    public void testAddNullChapter() {
        GameEngine game = new GameEngine();

        game.addChapter(null);

        assertTrue(game.getChapters().isEmpty());
    }

    @Test
    public void testChapterListCannotBeModified() {
        GameEngine game = new GameEngine();

        List<World.Chapter> chapters = game.getChapters();

        assertThrows(
                UnsupportedOperationException.class,
                () -> chapters.add(null)
        );
    }

    @Test
    public void testCompleteChapterWithoutChapters() {
        GameEngine game = new GameEngine();

        assertFalse(game.completeCurrentChapter());
    }

    @Test
    public void testAddBountyProgressWithNullName() {
        GameEngine game = new GameEngine();

        assertFalse(game.addBountyProgress(null, 1));
    }

    @Test
    public void testAddBountyProgressWithInvalidAmount() {
        GameEngine game = new GameEngine();

        assertFalse(game.addBountyProgress("Bandit Hunt", 0));
    }

    @Test
    public void testClaimRewardsWithNullName() {
        GameEngine game = new GameEngine();

        assertFalse(game.claimBountyRewards(null));
    }

    @Test
    public void testClaimRewardsWithEmptyName() {
        GameEngine game = new GameEngine();

        assertFalse(game.claimBountyRewards(""));
    }

    @Test
    public void testStartBattleWithNullEnemy() {
        GameEngine game = new GameEngine();

        assertFalse(game.startBattle((Enemy) null, null));
    }

    @Test
    public void testStartBattleWithNullEnemyList() {
        GameEngine game = new GameEngine();

        assertFalse(game.startBattle(
                (List<Enemy>) null,
                null
        ));
    }


    private GameEngine createTestCampaign() {
        GameEngine game = new GameEngine();

        // Add starting locations.
        game.getGameMap().addLocation(
                new Location(
                        "Oasis Town",
                        "A peaceful starting village.",
                        true
                )
        );

        game.getGameMap().addLocation(
                new Location(
                        "Dusted Deserts",
                        "A dangerous desert.",
                        false
                )
        );

        // Add Blighted Forest in a locked state.
        Location forest = new Location(
                "Blighted Forest",
                "A corrupted forest filled with dangerous creatures.",
                false
        );

        forest.lock();
        game.getGameMap().addLocation(forest);

        // Create Chapter 1.
        Chapter chapter1 = new Chapter(
                1, "The Beginning", "The adventure begins."
        );

        Bounty bounty1 = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 1, 100, 50, 2
        );

        Bounty bounty2 = new Bounty(
                "Bandit Leader", "Defeat the leader.", 1, 150, 75, 2
        );

        Bounty bounty3 = new Bounty(
                "Rescue Daji", "Rescue Daji.", 1, 200, 100, 3
        );

        chapter1.addBounty(bounty1);
        chapter1.addBounty(bounty2);
        chapter1.addBounty(bounty3);

        // Create Chapter 2.
        Chapter chapter2 = new Chapter(
                2, "The Blighted Forest", "A dangerous forest awaits."
        );

        Bounty nextBounty = new Bounty(
                "Wolf Hunt", "Defeat corrupted wolves.", 2, 150, 75, 2
        );

        chapter2.addBounty(nextBounty);

        game.addChapter(chapter1);
        game.addChapter(chapter2);

        return game;
    }

    @Test
    public void testAddChapter() {
        GameEngine game = new GameEngine();

        Chapter chapter = new Chapter(
                1, "The Beginning", "The adventure begins."
        );

        game.addChapter(chapter);

        assertEquals(1, game.getChapters().size());
        assertSame(chapter, game.getCurrentChapter());
    }

    @Test
    public void testFirstBountyUnlocksWhenChapterIsAdded() {
        GameEngine game = new GameEngine();

        Chapter chapter = new Chapter(
                1, "The Beginning", "Story"
        );

        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 1, 100, 50, 2
        );

        chapter.addBounty(bounty);
        game.addChapter(chapter);

        assertTrue(bounty.isUnlocked());
    }

    @Test
    public void testSecondChapterStartsLocked() {
        GameEngine game = createTestCampaign();

        Chapter chapter2 = game.getChapters().get(1);

        assertFalse(chapter2.isUnlocked());
    }

    @Test
    public void testFirstBountyUnlocksSecondBounty() {
        GameEngine game = createTestCampaign();

        Chapter chapter = game.getCurrentChapter();

        Bounty secondBounty = chapter.getBounty().get(1);

        assertFalse(secondBounty.isUnlocked());

        assertTrue(game.addBountyProgress("Bandit Hunt", 1));

        assertTrue(secondBounty.isUnlocked());
    }

    @Test
    public void testSecondBountyUnlocksRescueDaji() {
        GameEngine game = createTestCampaign();

        Chapter chapter = game.getCurrentChapter();

        Bounty rescueBounty = chapter.getBounty().get(2);

        assertTrue(game.addBountyProgress("Bandit Hunt", 1));
        assertTrue(game.addBountyProgress("Bandit Leader", 1));

        assertTrue(rescueBounty.isUnlocked());
    }

    @Test
    public void testBountyProgressIncreases() {
        GameEngine game = createTestCampaign();

        assertTrue(game.addBountyProgress("Bandit Hunt", 1));

        Bounty bounty = game.getCurrentChapter()
                .getBounty().get(0);

        assertEquals(1, bounty.getCurrentProgress());
        assertTrue(bounty.isCompleted());
    }

    @Test
    public void testCannotProgressLockedBounty() {
        GameEngine game = createTestCampaign();

        assertFalse(game.addBountyProgress("Bandit Leader", 1));

        Bounty bounty = game.getCurrentChapter()
                .getBounty().get(1);

        assertEquals(0, bounty.getCurrentProgress());
    }

    @Test
    public void testCannotProgressUnknownBounty() {
        GameEngine game = createTestCampaign();

        assertFalse(game.addBountyProgress("Unknown Bounty", 1));
    }

    @Test
    public void testRescuingDajiCompletesChapterOne() {
        GameEngine game = createTestCampaign();

        game.addBountyProgress("Bandit Hunt", 1);
        game.addBountyProgress("Bandit Leader", 1);

        assertTrue(game.addBountyProgress("Rescue Daji", 1));

        assertTrue(game.getChapters().get(0).isCompleted());
    }

    @Test
    public void testRescuingDajiRecruitsDaji() {
        GameEngine game = createTestCampaign();

        game.addBountyProgress("Bandit Hunt", 1);
        game.addBountyProgress("Bandit Leader", 1);
        game.addBountyProgress("Rescue Daji", 1);

        assertTrue(game.getParty().hasMember("Daji"));
    }

    @Test
    public void testCompletingChapterUnlocksNextChapter() {
        GameEngine game = createTestCampaign();

        game.addBountyProgress("Bandit Hunt", 1);
        game.addBountyProgress("Bandit Leader", 1);
        game.addBountyProgress("Rescue Daji", 1);

        Chapter chapter2 = game.getChapters().get(1);

        assertTrue(chapter2.isUnlocked());
        assertSame(chapter2, game.getCurrentChapter());
    }

    @Test
    public void testNextChapterFirstBountyUnlocks() {
        GameEngine game = createTestCampaign();

        game.addBountyProgress("Bandit Hunt", 1);
        game.addBountyProgress("Bandit Leader", 1);
        game.addBountyProgress("Rescue Daji", 1);

        Bounty nextBounty = game.getCurrentChapter()
                .getBounty().get(0);

        assertTrue(nextBounty.isUnlocked());
    }

    @Test
    public void testNegativeBountyProgressRejected() {
        GameEngine game = createTestCampaign();

        assertFalse(game.addBountyProgress("Bandit Hunt", -1));
    }

    @Test
    public void testZeroBountyProgressRejected() {
        GameEngine game = createTestCampaign();

        assertFalse(game.addBountyProgress("Bandit Hunt", 0));
    }

    @Test
    public void testNullBountyNameRejected() {
        GameEngine game = createTestCampaign();

        assertFalse(game.addBountyProgress(null, 1));
    }

    @Test
    public void testBlightedForestStartsLocked() {
        GameEngine game = createTestCampaign();

        Location forest = null;

        for (Location location : game.getGameMap().getLocations()) {
            if (location.getName().equals("Blighted Forest")) {
                forest = location;
                break;
            }
        }

        assertNotNull(forest);
        assertFalse(forest.isUnlocked());
    }


    @Test
    public void testCannotTravelToBlightedForestBeforeChapterTwo() {
        GameEngine game = createTestCampaign();

        assertFalse(game.travelTo("Blighted Forest"));
    }


    @Test
    public void testBlightedForestUnlocksAfterChapterOne() {
        GameEngine game = createTestCampaign();

        // Complete all Chapter 1 bounties.
        assertTrue(game.addBountyProgress("Bandit Hunt", 1));
        assertTrue(game.addBountyProgress("Bandit Leader", 1));
        assertTrue(game.addBountyProgress("Rescue Daji", 1));

        Location forest = null;

        for (Location location : game.getGameMap().getLocations()) {
            if (location.getName().equals("Blighted Forest")) {
                forest = location;
                break;
            }
        }

        assertNotNull(forest);
        assertTrue(forest.isUnlocked());

        // The player should now be able to travel there.
        assertTrue(game.travelTo("Blighted Forest"));
    }


    @Test
    public void testPartyRemainsIntactAfterChapterTransition() {
        GameEngine game = createTestCampaign();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        // Complete Chapter 1.
        game.addBountyProgress("Bandit Hunt", 1);
        game.addBountyProgress("Bandit Leader", 1);
        game.addBountyProgress("Rescue Daji", 1);

        assertTrue(game.getParty().hasMember("Lucky"));
        assertTrue(game.getParty().hasMember("Daji"));
    }

}
