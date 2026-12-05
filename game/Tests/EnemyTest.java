
package Tests;

import characters.Enemy;
import characters.Gunner;
import characters.Bandit;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EnemyTest {

    @Test
    public void testEnemyCreation() {
        Bandit bandit = new Bandit();

        assertNotNull(bandit);
        assertTrue(bandit.getHp() > 0);
        assertTrue(bandit.isAlive());
    }

    @Test
    public void testEnemyHasExperienceReward() {
        Bandit bandit = new Bandit();

        assertTrue(bandit.getExperienceReward() >= 0);
    }

    @Test
    public void testEnemyHasGoldReward() {
        Bandit bandit = new Bandit();

        assertTrue(bandit.getGoldReward() >= 0);
    }

    @Test
    public void testNegativeExperienceRewardThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestEnemy(
                        "Test Enemy", 100, 100, 20, 5, -10, 50
                )
        );
    }

    @Test
    public void testNegativeGoldRewardThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestEnemy(
                        "Test Enemy", 100, 100, 20, 5, 50, -10
                )
        );
    }

    @Test
    public void testEnemyCombatRole() {
        Bandit bandit = new Bandit();

        assertNotNull(bandit.getCombatRole());
        assertFalse(bandit.getCombatRole().isBlank());
    }

    @Test
    public void testEnemyBehaviorDescription() {
        Bandit bandit = new Bandit();

        assertNotNull(bandit.getBehaviorDescription());
        assertFalse(bandit.getBehaviorDescription().isBlank());
    }

    @Test
    public void testEnemyCanTakeDamage() {
        Bandit bandit = new Bandit();

        int originalHealth = bandit.getHp();

        bandit.takeDamageIgnoringDefense(20);

        assertEquals(originalHealth - 20, bandit.getHp());
    }

    @Test
    public void testDefeatedEnemyIsNotAlive() {
        Bandit bandit = new Bandit();

        bandit.takeDamageIgnoringDefense(bandit.getHp());

        assertFalse(bandit.isAlive());
    }

    @Test
    public void testEnemyCannotAttackNullTarget() {
        Bandit bandit = new Bandit();

        assertEquals(0, bandit.attackTarget(null));
    }

    @Test
    public void testEnemyCannotAttackWhenDefeated() {
        Bandit bandit = new Bandit();
        Gunner gunner = new Gunner("Lucky");

        bandit.takeDamageIgnoringDefense(bandit.getHp());

        int originalHealth = gunner.getHp();

        assertEquals(0, bandit.attackTarget(gunner));
        assertEquals(originalHealth, gunner.getHp());
    }

    @Test
    public void testEnemyCannotAttackDefeatedTarget() {
        Bandit bandit = new Bandit();
        Gunner gunner = new Gunner("Lucky");

        gunner.takeDamageIgnoringDefense(gunner.getHp());

        assertEquals(0, bandit.attackTarget(gunner));
    }

    @Test
    public void testEnemyAttackAgainstDodgingTarget() {
        Bandit bandit = new Bandit();
        Gunner gunner = new Gunner("Lucky");

        gunner.setDodging(true);

        bandit.attackTarget(gunner);

        // Dodging is consumed whether the dodge succeeds or fails.
        assertFalse(gunner.isDodging());
    }

    @Test
    public void testApplyBurn() {
        Bandit bandit = new Bandit();

        bandit.applyBurn(10, 3);

        assertTrue(bandit.isBurning());
    }

    @Test
    public void testBurnDamageReducesHealth() {
        Bandit bandit = new Bandit();

        int originalHealth = bandit.getHp();

        bandit.applyBurn(10, 3);
        bandit.processBurn();

        assertEquals(originalHealth - 10, bandit.getHp());
    }

    @Test
    public void testBurnDamageIgnoresDefense() {
        TestEnemy enemy = new TestEnemy(
                "Armored Enemy", 100, 100, 20, 50, 10, 10
        );

        enemy.applyBurn(10, 2);
        enemy.processBurn();

        assertEquals(90, enemy.getHp());
    }

    @Test
    public void testBurnLastsForSpecifiedDuration() {
        Bandit bandit = new Bandit();

        bandit.applyBurn(5, 3);

        assertTrue(bandit.isBurning());

        bandit.processBurn();
        assertTrue(bandit.isBurning());

        bandit.processBurn();
        assertTrue(bandit.isBurning());

        bandit.processBurn();
        assertFalse(bandit.isBurning());
    }

    @Test
    public void testInvalidBurnDamageIsIgnored() {
        Bandit bandit = new Bandit();

        int originalHealth = bandit.getHp();

        bandit.applyBurn(0, 3);
        bandit.processBurn();

        assertEquals(originalHealth, bandit.getHp());
        assertFalse(bandit.isBurning());
    }

    @Test
    public void testInvalidBurnDurationIsIgnored() {
        Bandit bandit = new Bandit();

        bandit.applyBurn(10, 0);

        assertFalse(bandit.isBurning());
    }

    @Test
    public void testBurnCannotDamageDefeatedEnemy() {
        Bandit bandit = new Bandit();

        bandit.takeDamageIgnoringDefense(bandit.getHp());

        bandit.applyBurn(10, 3);
        bandit.processBurn();

        assertFalse(bandit.isAlive());
        assertFalse(bandit.isBurning());
    }

    @Test
    public void testBurnCanDefeatEnemy() {
        Bandit bandit = new Bandit();

        bandit.takeDamageIgnoringDefense(bandit.getHp() - 5);
        bandit.applyBurn(10, 2);
        bandit.processBurn();

        assertFalse(bandit.isAlive());
        assertEquals(0, bandit.getHp());
    }

    // Concrete enemy used for testing the abstract Enemy class.
    private static class TestEnemy extends Enemy {

        public TestEnemy(
                String name,
                int hp,
                int maxhp,
                int attack,
                int defense,
                int experienceReward,
                int goldReward
        ) {
            super(name, hp, maxhp, attack, defense,
                    experienceReward, goldReward);
        }

        @Override
        public String getCombatRole() {
            return "Test Role";
        }

        @Override
        public String getBehaviorDescription() {
            return "Test behavior.";
        }
    }
}
