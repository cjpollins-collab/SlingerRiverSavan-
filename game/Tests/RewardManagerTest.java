
package Tests;

import Engine.Party;
import Engine.RewardManager;
import World.Bounty;
import characters.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RewardManagerTest {

    @Test
    public void testBattleRewardsGiveCorrectGold() {
        RewardManager manager = new RewardManager();
        Party party = new Party();
        Gunner hero = new Gunner("Lucky");

        party.addMember(hero);

        int startingGold = party.getGold();

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(startingGold + 50, party.getGold());
    }

    @Test
    public void testBattleRewardsGiveCorrectExperience() {
        RewardManager manager = new RewardManager();
        Party party = new Party();
        Gunner hero = new Gunner("Lucky");

        party.addMember(hero);

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(50, hero.getExperience());
    }

    @Test
    public void testMultipleHeroesReceiveBattleExperience() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Gunner hero1 = new Gunner("Lucky");
        Shotgun hero2 = new Shotgun("Boom");
        Sawbone hero3 = new Sawbone("Doc");

        party.addMember(hero1);
        party.addMember(hero2);
        party.addMember(hero3);

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(50, hero1.getExperience());
        assertEquals(50, hero2.getExperience());
        assertEquals(50, hero3.getExperience());
    }

    @Test
    public void testBattleRewardsCanCauseLevelUp() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Gunner hero = new Gunner("Lucky");
        party.addMember(hero);

        hero.gainExperience(75);

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(2, hero.getLevel());
        assertEquals(25, hero.getExperience());
        assertEquals(150, hero.getExperienceToNextLevel());
    }

    @Test
    public void testNonSlingerDoesNotReceiveExperience() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Gunner hero = new Gunner("Lucky");
        Bandit nonSlinger = new Bandit();

        party.addMember(hero);
        party.addMember(nonSlinger);

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(50, hero.getExperience());

        // Enemies are not Slingers and do not receive XP.
        assertEquals(100, nonSlinger.getHp());
    }

    @Test
    public void testBattleRewardsWithNullParty() {
        RewardManager manager = new RewardManager();

        assertDoesNotThrow(
                () -> manager.awardBattleRewards(null, new Bandit())
        );
    }

    @Test
    public void testBattleRewardsWithNullEnemy() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        assertDoesNotThrow(
                () -> manager.awardBattleRewards(party, null)
        );

        assertEquals(100, party.getGold());
    }

    @Test
    public void testBountyRewardsGiveCorrectGold() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Bounty bounty = new Bounty(
                "Bandit Hunt",
                "Defeat the bandits.",
                1,
                100,
                75,
                2
        );

        manager.awardBountyRewards(party, bounty);

        assertEquals(175, party.getGold());
    }

    @Test
    public void testBountyRewardsGiveCorrectExperience() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Gunner hero = new Gunner("Lucky");
        party.addMember(hero);

        Bounty bounty = new Bounty(
                "Bandit Hunt",
                "Defeat the bandits.",
                1,
                100,
                75,
                2
        );

        manager.awardBountyRewards(party, bounty);

        assertEquals(2, hero.getLevel());
        assertEquals(0, hero.getExperience());
        assertEquals(150, hero.getExperienceToNextLevel());
    }

    @Test
    public void testMultipleHeroesReceiveBountyExperience() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Gunner hero1 = new Gunner("Lucky");
        Shotgun hero2 = new Shotgun("Boom");

        party.addMember(hero1);
        party.addMember(hero2);

        Bounty bounty = new Bounty(
                "Wolf Hunt",
                "Defeat the wolves.",
                2,
                50,
                100,
                3
        );

        manager.awardBountyRewards(party, bounty);

        assertEquals(50, hero1.getExperience());
        assertEquals(50, hero2.getExperience());
        assertEquals(200, party.getGold());
    }

    @Test
    public void testBountyRewardsWithNullParty() {
        RewardManager manager = new RewardManager();

        Bounty bounty = new Bounty(
                "Wolf Hunt",
                "Defeat the wolves.",
                2,
                50,
                100,
                3
        );

        assertDoesNotThrow(
                () -> manager.awardBountyRewards(null, bounty)
        );
    }

    @Test
    public void testBountyRewardsWithNullBounty() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        assertDoesNotThrow(
                () -> manager.awardBountyRewards(party, null)
        );

        assertEquals(100, party.getGold());
    }

    @Test
    public void testBattleRewardsWithEmptyParty() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        manager.awardBattleRewards(party, new Bandit());

        assertEquals(150, party.getGold());
    }

    @Test
    public void testBountyRewardsWithEmptyParty() {
        RewardManager manager = new RewardManager();
        Party party = new Party();

        Bounty bounty = new Bounty(
                "Forest Hunt",
                "Defeat forest creatures.",
                1,
                75,
                50,
                2
        );

        manager.awardBountyRewards(party, bounty);

        assertEquals(150, party.getGold());
    }
}
