
package Tests;

import characters.Sawbone;
import characters.Gunner;
import characters.Bandit;
import characters.GameCharacter;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SawboneTest {

    @Test
    public void testSawboneCreation() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals("Doc", sawbone.getName());
        assertEquals(75, sawbone.getHp());
        assertEquals(75, sawbone.getMaxhp());
        assertEquals(15, sawbone.getAttack());
        assertEquals(35, sawbone.getDefense());
    }

    @Test
    public void testInitialMeds() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals(Sawbone.MAX_MEDS, sawbone.getMeds());
        assertEquals("Medical supplies: 100", sawbone.getAmmoStatus());
    }

    @Test
    public void testCombatRole() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals("Healer", sawbone.getCombatRole());
    }

    @Test
    public void testHealAlly() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(50);

        int healed = sawbone.healAlly(ally);

        assertEquals(35, healed);
        assertEquals(135, ally.getHp());
        assertEquals(80, sawbone.getMeds());
    }

    @Test
    public void testHealAllyDoesNotExceedMaxHealth() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(10);

        int healed = sawbone.healAlly(ally);

        assertEquals(10, healed);
        assertEquals(150, ally.getHp());
    }

    @Test
    public void testHealNullTarget() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals(0, sawbone.healAlly(null));
        assertEquals(100, sawbone.getMeds());
    }

    @Test
    public void testHealDeadTarget() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(1000);

        assertEquals(0, sawbone.healAlly(ally));
        assertEquals(100, sawbone.getMeds());
    }

    @Test
    public void testDeadSawboneCannotHeal() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        sawbone.takeDamageIgnoringDefense(1000);
        ally.takeDamageIgnoringDefense(50);

        assertEquals(0, sawbone.healAlly(ally));
        assertEquals(100, sawbone.getMeds());
    }

    @Test
    public void testHealRequiresTwentyMeds() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        for (int i = 0; i < 5; i++) {
            sawbone.healAlly(ally);
        }

        assertEquals(0, sawbone.getMeds());
        assertEquals(0, sawbone.healAlly(ally));
    }

    @Test
    public void testGroupHeal() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner first = new Gunner("Sasha");
        Gunner second = new Gunner("Ranger");

        first.takeDamageIgnoringDefense(50);
        second.takeDamageIgnoringDefense(30);

        List<GameCharacter> allies = Arrays.asList(first, second);

        int totalHealed = sawbone.groupHeal(allies);

        assertEquals(40, totalHealed);
        assertEquals(120, first.getHp());
        assertEquals(140, second.getHp());
        assertEquals(60, sawbone.getMeds());
    }

    @Test
    public void testGroupHealSkipsDeadAllies() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner living = new Gunner("Sasha");
        Gunner dead = new Gunner("Ranger");

        living.takeDamageIgnoringDefense(50);
        dead.takeDamageIgnoringDefense(1000);

        int totalHealed = sawbone.groupHeal(
                Arrays.asList(living, dead)
        );

        assertEquals(20, totalHealed);
        assertEquals(120, living.getHp());
        assertEquals(0, dead.getHp());
    }

    @Test
    public void testGroupHealNullList() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals(0, sawbone.groupHeal(null));
        assertEquals(100, sawbone.getMeds());
    }


    @Test
    public void testGroupHealInsufficientMeds() {
        Sawbone sawbone = new Sawbone("Doc");

        // Each heal consumes 20 meds.
        sawbone.healAlly(new Gunner("Sasha"));
        sawbone.healAlly(new Gunner("Ranger"));
        sawbone.healAlly(new Gunner("Daji"));
        sawbone.healAlly(new Gunner("Scott"));

        // Only 20 meds remain.
        assertEquals(20, sawbone.getMeds());

        assertEquals(0, sawbone.groupHeal(
                Arrays.asList(new Gunner("Sasha"))
        ));

        // Group heal should not consume meds.
        assertEquals(20, sawbone.getMeds());
    }


    @Test
    public void testDeadSawboneCannotGroupHeal() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(50);
        sawbone.takeDamageIgnoringDefense(1000);

        assertEquals(0, sawbone.groupHeal(Arrays.asList(ally)));
        assertEquals(100, sawbone.getMeds());
        assertEquals(100, ally.getHp());
    }

    @Test
    public void testRecoverMeds() {
        Sawbone sawbone = new Sawbone("Doc");

        sawbone.healAlly(new Gunner("Sasha"));
        sawbone.recoverMeds();

        assertEquals(100, sawbone.getMeds());
    }

    @Test
    public void testDeadSawboneCannotRecoverMeds() {
        Sawbone sawbone = new Sawbone("Doc");

        sawbone.healAlly(new Gunner("Sasha"));
        sawbone.takeDamageIgnoringDefense(1000);
        sawbone.recoverMeds();

        assertEquals(80, sawbone.getMeds());
    }

    @Test
    public void testMaximumCombatChoices() {
        Sawbone sawbone = new Sawbone("Doc");

        assertEquals(4, sawbone.getMaxCombatChoices());
    }

    @Test
    public void testExecuteHealAction() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(50);
        sawbone.executeCombatAction(2, ally, null);

        assertEquals(135, ally.getHp());
        assertEquals(80, sawbone.getMeds());
    }

    @Test
    public void testExecuteGroupHealAction() {
        Sawbone sawbone = new Sawbone("Doc");
        Gunner ally = new Gunner("Sasha");

        ally.takeDamageIgnoringDefense(50);
        sawbone.executeCombatAction(
                3,
                null,
                Arrays.asList(ally)
        );

        assertEquals(120, ally.getHp());
        assertEquals(60, sawbone.getMeds());
    }

    @Test
    public void testExecuteRecoverMedsAction() {
        Sawbone sawbone = new Sawbone("Doc");

        sawbone.healAlly(new Gunner("Sasha"));
        sawbone.executeCombatAction(4, null, null);

        assertEquals(100, sawbone.getMeds());
    }

    @Test
    public void testExecuteDodgeAction() {
        Sawbone sawbone = new Sawbone("Doc");

        sawbone.executeCombatAction(5, null, null);

        assertTrue(sawbone.isDodging());
    }

    @Test
    public void testGetStatusIncludesMeds() {
        Sawbone sawbone = new Sawbone("Doc");

        assertTrue(sawbone.getStatus().contains("Meds: 100"));
    }

    @Test
    public void testCombatMenu() {
        Sawbone sawbone = new Sawbone("Doc");

        java.io.ByteArrayOutputStream output =
                new java.io.ByteArrayOutputStream();

        java.io.PrintStream original = System.out;

        try {
            System.setOut(new java.io.PrintStream(output));
            sawbone.printCombatMenu();
        } finally {
            System.setOut(original);
        }

        String menu = output.toString();

        assertTrue(menu.contains("1. Shoot"));
        assertTrue(menu.contains("2. Heal"));
        assertTrue(menu.contains("3. Group Heal"));
        assertTrue(menu.contains("4. Regain meds"));
        assertTrue(menu.contains("5. Dodge"));
    }
}
