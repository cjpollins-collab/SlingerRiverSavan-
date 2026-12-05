
package Tests;

import Engine.BattleSystem;
import Engine.CombatActionProvider;
import Engine.Party;
import Items.Inventory;
import characters.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BattleSystemTest {

    // Automatically performs a basic attack against the first living enemy.
    private static class TestActions implements CombatActionProvider {

        @Override
        public int chooseAction(GameCharacter actor, Enemy enemy) {
            return 1;
        }

        @Override
        public GameCharacter chooseAlly(Party party) {
            return party.getLivingMembers().get(0);
        }

        @Override
        public Enemy chooseEnemy(List<Enemy> enemies) {
            return enemies.get(0);
        }

        @Override
        public int chooseInventoryItem(Inventory inventory) {
            return -1;
        }

        @Override
        public GameCharacter chooseItemTarget(Party party) {
            return null;
        }

        @Override
        public int chooseStatusOption() {
            return 0;
        }
    }

    // A test character that never misses and can defeat enemies quickly.
    private static class TestSlinger extends Slinger {

        public TestSlinger(String name, int hp, int attack) {
            super(name, hp, hp, attack, 0);
        }

        @Override
        protected double getMissChance() {
            return 0.0;
        }

        @Override
        public void printCombatMenu() {
        }

        @Override
        public int getMaxCombatChoices() {
            return 1;
        }

        @Override
        public void executeCombatAction(
                int choice,
                GameCharacter target,
                List<GameCharacter> allies) {
        }

        @Override
        public String getCombatRole() {
            return "Test Character";
        }
    }

    @Test
    public void testBattleRejectsNullParty() {
        BattleSystem battleSystem = new BattleSystem();

        assertFalse(
                battleSystem.startBattle(
                        null,
                        new Bandit(),
                        new TestActions()
                )
        );
    }

    @Test
    public void testBattleRejectsNullEnemy() {
        BattleSystem battleSystem = new BattleSystem();

        assertFalse(
                battleSystem.startBattle(
                        new Party(),
                        (Enemy) null,
                        new TestActions()
                )
        );
    }

    @Test
    public void testBattleRejectsNullActionProvider() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        party.addMember(new TestSlinger("Hero", 1000, 1000));

        assertFalse(
                battleSystem.startBattle(
                        party,
                        new Bandit(),
                        null
                )
        );
    }

    @Test
    public void testBattleRejectsPartyWithoutLivingMembers() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero = new TestSlinger("Hero", 100, 100);
        party.addMember(hero);

        hero.takeDamageIgnoringDefense(100);

        assertFalse(party.hasLivingMembers());

        assertFalse(
                battleSystem.startBattle(
                        party,
                        new Bandit(),
                        new TestActions()
                )
        );
    }

    @Test
    public void testBattleRejectsEmptyEnemyList() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        party.addMember(new TestSlinger("Hero", 1000, 1000));

        assertFalse(
                battleSystem.startBattle(
                        party,
                        List.of(),
                        new TestActions()
                )
        );
    }

    @Test
    public void testBattleRejectsOnlyDeadEnemies() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        party.addMember(new TestSlinger("Hero", 1000, 1000));

        Bandit deadBandit = new Bandit();
        deadBandit.takeDamageIgnoringDefense(1000);

        assertFalse(
                battleSystem.startBattle(
                        party,
                        List.of(deadBandit),
                        new TestActions()
                )
        );
    }

    @Test
    public void testSuccessfulBattleAwardsGoldAndExperience() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero = new TestSlinger("Hero", 1000, 1000);
        party.addMember(hero);

        Bandit bandit = new Bandit();

        int startingGold = party.getGold();

        assertTrue(
                battleSystem.startBattle(
                        party,
                        bandit,
                        new TestActions()
                )
        );

        assertEquals(50, hero.getExperience());
        assertEquals(startingGold + 50, party.getGold());
        assertTrue(bandit.getHp() <= 0);
    }

    @Test
    public void testBattleAwardsExperienceToMultipleHeroes() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero1 = new TestSlinger("Hero One", 1000, 1000);
        TestSlinger hero2 = new TestSlinger("Hero Two", 1000, 1000);

        party.addMember(hero1);
        party.addMember(hero2);

        Bandit bandit = new Bandit();

        assertTrue(
                battleSystem.startBattle(
                        party,
                        bandit,
                        new TestActions()
                )
        );

        assertEquals(50, hero1.getExperience());
        assertEquals(50, hero2.getExperience());
    }

    @Test
    public void testBattleRewardCanCauseLevelUp() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero = new TestSlinger("Hero", 1000, 1000);
        party.addMember(hero);

        CorruptedAlpha boss = new CorruptedAlpha();

        assertTrue(
                battleSystem.startBattle(
                        party,
                        boss,
                        new TestActions()
                )
        );

        assertEquals(2, hero.getLevel());
        assertEquals(50, hero.getExperience());
        assertEquals(150, hero.getExperienceToNextLevel());
    }

    @Test
    public void testBattleAgainstMultipleEnemies() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero = new TestSlinger("Hero", 10000, 10000);
        party.addMember(hero);

        Bandit bandit = new Bandit();
        BeastmasterBandit beastmaster = new BeastmasterBandit();

        List<Enemy> enemies = List.of(bandit, beastmaster);

        assertTrue(
                battleSystem.startBattle(
                        party,
                        enemies,
                        new TestActions()
                )
        );

        assertTrue(bandit.getHp() <= 0);
        assertTrue(beastmaster.getHp() <= 0);

        // Both enemies award their rewards.
        assertEquals(25, hero.getExperience());
        assertEquals(2, hero.getLevel());
        assertEquals(150, hero.getExperienceToNextLevel());
        assertEquals(200, party.getGold());
    }

    @Test
    public void testBattleFiltersDeadAndNullEnemies() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger hero = new TestSlinger("Hero", 1000, 1000);
        party.addMember(hero);

        Bandit aliveBandit = new Bandit();

        Bandit deadBandit = new Bandit();
        deadBandit.takeDamageIgnoringDefense(1000);

        List<Enemy> enemies = new java.util.ArrayList<>();
        enemies.add(aliveBandit);
        enemies.add(deadBandit);
        enemies.add(null);

        assertTrue(
                battleSystem.startBattle(
                        party,
                        enemies,
                        new TestActions()
                )
        );

        assertEquals(0, aliveBandit.getHp());
        assertEquals(50, hero.getExperience());

        // The original list should remain unchanged.
        assertEquals(3, enemies.size());
    }

    @Test
    public void testBattleReturnsFalseWhenPartyIsDefeated() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        TestSlinger weakHero = new TestSlinger("Weak Hero", 1, 0);
        party.addMember(weakHero);

        Bandit bandit = new Bandit();

        assertFalse(
                battleSystem.startBattle(
                        party,
                        bandit,
                        new TestActions()
                )
        );

        assertFalse(weakHero.isAlive());

        // Defeat should not award victory rewards.
        assertEquals(0, weakHero.getExperience());
        assertEquals(100, party.getGold());
    }

    @Test
    public void testBattleWithoutActionProviderOverloadReturnsFalse() {
        BattleSystem battleSystem = new BattleSystem();
        Party party = new Party();

        assertFalse(
                battleSystem.startBattle(party, new Bandit())
        );
    }
}
