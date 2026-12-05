
package Tests;

import characters.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyCharacterTest {

    // Bandit tests

    @Test
    public void testBanditStats() {
        Bandit bandit = new Bandit();

        assertEquals("Bandit", bandit.getName());
        assertEquals(100, bandit.getHp());
        assertEquals(100, bandit.getMaxhp());
        assertEquals(35, bandit.getAttack());
        assertEquals(10, bandit.getDefense());
        assertEquals(50, bandit.getExperienceReward());
        assertEquals(50, bandit.getGoldReward());
    }

    @Test
    public void testBanditCombatRole() {
        Bandit bandit = new Bandit();

        assertEquals(
                "Bandit: standard enemy",
                bandit.getCombatRole()
        );
    }

    @Test
    public void testBanditBehaviorDescription() {
        Bandit bandit = new Bandit();

        assertEquals(
                "The bandit attacks whoever is in their way.",
                bandit.getBehaviorDescription()
        );
    }

    // Bandit Leader tests

    @Test
    public void testBanditLeaderStats() {
        BanditLeader leader = new BanditLeader();

        assertEquals("Bandit Leader", leader.getName());
        assertEquals(300, leader.getHp());
        assertEquals(300, leader.getMaxhp());
        assertEquals(75, leader.getAttack());
        assertEquals(15, leader.getDefense());
        assertEquals(100, leader.getExperienceReward());
        assertEquals(100, leader.getGoldReward());
    }

    @Test
    public void testBanditLeaderCombatRole() {
        BanditLeader leader = new BanditLeader();

        assertEquals(
                "Bandit Leader: medium enemy",
                leader.getCombatRole()
        );
    }

    @Test
    public void testBanditLeaderBehaviorDescription() {
        BanditLeader leader = new BanditLeader();

        assertEquals(
                "Leader of the Bandits.",
                leader.getBehaviorDescription()
        );
    }
    // Blighted Wolf Test
    @Test
    public void testBlightedWolfStats() {
        BlightedWolf wolf = new BlightedWolf();

        assertEquals("Blighted Wolf", wolf.getName());
        assertEquals(90, wolf.getHp());
        assertEquals(90, wolf.getMaxhp());
        assertEquals(50, wolf.getAttack());
        assertEquals(5, wolf.getDefense());
        assertTrue(wolf.isAlive());
    }

    @Test
    public void testBlightedWolfRewards() {
        BlightedWolf wolf = new BlightedWolf();

        assertEquals(35, wolf.getExperienceReward());
        assertEquals(20, wolf.getGoldReward());
    }

    @Test
    public void testBlightedWolfCombatRole() {
        BlightedWolf wolf = new BlightedWolf();

        assertEquals("Fast Attacker", wolf.getCombatRole());
    }

    @Test
    public void testBlightedWolfBehaviorDescription() {
        BlightedWolf wolf = new BlightedWolf();

        assertEquals(
                "A corrupted wolf that attacks quickly with its claws.",
                wolf.getBehaviorDescription()
        );
    }

    // Beastmaster Bandit tests

    @Test
    public void testBeastmasterBanditStats() {
        BeastmasterBandit beastmaster = new BeastmasterBandit();

        assertEquals("Beastmaster Bandit", beastmaster.getName());
        assertEquals(150, beastmaster.getHp());
        assertEquals(150, beastmaster.getMaxhp());
        assertEquals(25, beastmaster.getAttack());
        assertEquals(10, beastmaster.getDefense());
        assertEquals(75, beastmaster.getExperienceReward());
        assertEquals(50, beastmaster.getGoldReward());
    }

    @Test
    public void testBeastmasterCombatRole() {
        BeastmasterBandit beastmaster = new BeastmasterBandit();

        assertEquals("Elite Enemy", beastmaster.getCombatRole());
    }

    @Test
    public void testBeastmasterBehaviorDescription() {
        BeastmasterBandit beastmaster = new BeastmasterBandit();

        assertEquals(
                "A dangerous bandit who commands the creatures of the Blighted Forest.",
                beastmaster.getBehaviorDescription()
        );
    }

    // Corrupted Alpha tests

    @Test
    public void testCorruptedAlphaStats() {
        CorruptedAlpha alpha = new CorruptedAlpha();

        assertEquals("Corrupted Alpha", alpha.getName());
        assertEquals(300, alpha.getHp());
        assertEquals(300, alpha.getMaxhp());
        assertEquals(35, alpha.getAttack());
        assertEquals(15, alpha.getDefense());
        assertEquals(150, alpha.getExperienceReward());
        assertEquals(100, alpha.getGoldReward());
    }

    @Test
    public void testCorruptedAlphaCombatRole() {
        CorruptedAlpha alpha = new CorruptedAlpha();

        assertEquals("Forest Boss", alpha.getCombatRole());
    }

    @Test
    public void testCorruptedAlphaBehaviorDescription() {
        CorruptedAlpha alpha = new CorruptedAlpha();

        assertEquals(
                "The most powerful creature in the Blighted Forest, consumed by corruption.",
                alpha.getBehaviorDescription()
        );
    }

    // General enemy behavior tests

    @Test
    public void testAllEnemiesStartAlive() {
        assertTrue(new Bandit().isAlive());
        assertTrue(new BanditLeader().isAlive());
        assertTrue(new BeastmasterBandit().isAlive());
        assertTrue(new CorruptedAlpha().isAlive());
    }

    @Test
    public void testAllEnemiesCanTakeDamage() {
        Bandit bandit = new Bandit();
        BanditLeader leader = new BanditLeader();
        BeastmasterBandit beastmaster = new BeastmasterBandit();
        CorruptedAlpha alpha = new CorruptedAlpha();

        bandit.takeDamageIgnoringDefense(10);
        leader.takeDamageIgnoringDefense(10);
        beastmaster.takeDamageIgnoringDefense(10);
        alpha.takeDamageIgnoringDefense(10);

        assertEquals(90, bandit.getHp());
        assertEquals(290, leader.getHp());
        assertEquals(140, beastmaster.getHp());
        assertEquals(290, alpha.getHp());
    }
}
