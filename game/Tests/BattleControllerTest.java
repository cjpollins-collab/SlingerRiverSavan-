
package Tests;

import GUI.BattleController;
import Engine.GameEngine;
import characters.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BattleControllerTest {

    @Test
    public void testBlightedWolfAttacksTwice() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        game.getParty().addMember(gunner);

        BlightedWolf wolf = new BlightedWolf();

        BattleController battle = new BattleController(
                game,
                java.util.List.of(wolf)
        );

        // Perform the party member's action to trigger the enemy turn.
        assertTrue(battle.performAction(1, wolf, null));

        String log = battle.getBattleLog();

        int attackCount = countOccurrences(
                log,
                "Blighted Wolf attacks"
        );

        assertEquals(2, attackCount);
    }

    @Test
    public void testWolfCanAttackMultiplePartyMembers() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");
        Shotgun shotgun = new Shotgun("Boom");

        game.getParty().addMember(gunner);
        game.getParty().addMember(shotgun);

        BlightedWolf wolf = new BlightedWolf();

        BattleController battle = new BattleController(
                game,
                java.util.List.of(wolf)
        );

        // First party member takes a turn.
        assertTrue(battle.performAction(1, wolf, null));

        // Second party member takes a turn, triggering the enemy turn.
        assertTrue(battle.performAction(1, wolf, null));

        String log = battle.getBattleLog();

        int attackCount = countOccurrences(
                log,
                "Blighted Wolf attacks"
        );

        assertEquals(2, attackCount);

        assertTrue(
                log.contains("Lucky")
                        || log.contains("Boom")
        );
    }

    @Test
    public void testWolfStopsAttackingWhenPartyIsDefeated() {
        GameEngine game = new GameEngine();

        Gunner gunner = new Gunner("Lucky");

        // Leave the Gunner with only 1 HP.
        gunner.takeDamageIgnoringDefense(149);

        game.getParty().addMember(gunner);

        BlightedWolf wolf = new BlightedWolf();

        BattleController battle = new BattleController(
                game,
                java.util.List.of(wolf)
        );

        // Trigger the enemy turn.
        assertTrue(battle.performAction(1, wolf, null));

        String log = battle.getBattleLog();

        int attackCount = countOccurrences(
                log,
                "Blighted Wolf attacks"
        );

        // The wolf should stop after defeating the only party member.
        assertEquals(1, attackCount);
        assertFalse(gunner.isAlive());
        assertTrue(battle.isFinished());
        assertFalse(battle.isVictory());
    }

    private int countOccurrences(String text, String searchText) {
        int count = 0;
        int index = 0;

        while ((index = text.indexOf(searchText, index)) != -1) {
            count++;
            index += searchText.length();
        }

        return count;
    }
}
