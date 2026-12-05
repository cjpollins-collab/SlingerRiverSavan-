package Tests;

import World.Bounty;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BountyTest {

    @Test
    public void testBountyCreation() {
        Bounty bounty = new Bounty(
                "Bandit Hunt",
                "Defeat three bandits.",
                3, 100, 50, 2
        );

        assertEquals("Bandit Hunt", bounty.getName());
        assertEquals("Defeat three bandits.", bounty.getDescription());
        assertEquals(3, bounty.getRequiredProgress());
        assertEquals(100, bounty.getExperienceReward());
        assertEquals(50, bounty.getGoldReward());
        assertEquals(2, bounty.getRestockPoints());
    }

    @Test
    public void testBountyStartsLocked() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Defeat bandits.", 3, 100, 50, 2
        );

        assertFalse(bounty.isUnlocked());
    }

    @Test
    public void testInvalidBountyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty(null, "Description", 3, 100, 50, 2)
        );
    }

    @Test
    public void testEmptyBountyName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("", "Description", 3, 100, 50, 2)
        );
    }

    @Test
    public void testNullDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("Test", null, 3, 100, 50, 2)
        );
    }

    @Test
    public void testInvalidRequiredProgress() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("Test", "Description", 0, 100, 50, 2)
        );
    }

    @Test
    public void testNegativeExperienceReward() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("Test", "Description", 3, -10, 50, 2)
        );
    }

    @Test
    public void testNegativeGoldReward() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("Test", "Description", 3, 100, -10, 2)
        );
    }

    @Test
    public void testNegativeRestockPoints() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Bounty("Test", "Description", 3, 100, 50, -1)
        );
    }

    @Test
    public void testUnlockBounty() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();

        assertTrue(bounty.isUnlocked());
    }

    @Test
    public void testProgressCannotIncreaseWhileLocked() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.addProgress(2);

        assertEquals(0, bounty.getCurrentProgress());
        assertFalse(bounty.isCompleted());
    }

    @Test
    public void testAddProgress() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(2);

        assertEquals(2, bounty.getCurrentProgress());
        assertFalse(bounty.isCompleted());
    }

    @Test
    public void testBountyCompletion() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);

        assertTrue(bounty.isCompleted());
        assertTrue(bounty.hasFirstCompletion());
    }

    @Test
    public void testProgressCannotExceedRequirement() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(10);

        assertEquals(3, bounty.getCurrentProgress());
    }

    @Test
    public void testNegativeProgressIgnored() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(-5);

        assertEquals(0, bounty.getCurrentProgress());
    }

    @Test
    public void testClaimRewards() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);

        assertTrue(bounty.claimRewards());
        assertTrue(bounty.areRewardsClaimed());
    }

    @Test
    public void testCannotClaimRewardsBeforeCompletion() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();

        assertFalse(bounty.claimRewards());
        assertFalse(bounty.areRewardsClaimed());
    }

    @Test
    public void testCannotClaimRewardsTwice() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);

        assertTrue(bounty.claimRewards());
        assertFalse(bounty.claimRewards());
    }

    @Test
    public void testEnableReplay() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);
        bounty.claimRewards();
        bounty.enableReplay();

        assertTrue(bounty.isRepeatableEnabled());
        assertEquals(0, bounty.getCurrentProgress());
        assertFalse(bounty.isCompleted());
        assertFalse(bounty.areRewardsClaimed());
    }

    @Test
    public void testFirstCompletionRemainsRecordedAfterReplay() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);
        bounty.claimRewards();
        bounty.enableReplay();

        assertTrue(bounty.hasFirstCompletion());
    }

    @Test
    public void testReplayBountyCanBeCompletedAgain() {
        Bounty bounty = new Bounty(
                "Bandit Hunt", "Description", 3, 100, 50, 2
        );

        bounty.unlock();
        bounty.addProgress(3);
        bounty.claimRewards();
        bounty.enableReplay();

        bounty.addProgress(3);

        assertTrue(bounty.isCompleted());
        assertEquals(3, bounty.getCurrentProgress());
    }
}
