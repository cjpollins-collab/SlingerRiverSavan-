
package Tests;

import characters.TriggerHappy;
import characters.Gunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TriggerHappyTest {

    @Test
    public void testTriggerHappyCreation() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertEquals("Spray", trigger.getName());
        assertEquals(150, trigger.getHp());
        assertEquals(150, trigger.getMaxhp());
        assertEquals(5, trigger.getAttack());
        assertEquals(40, trigger.getDefense());
        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testCombatRole() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertEquals("Trigger Happy: Happy to be shooting",
                trigger.getCombatRole());
    }

    @Test
    public void testShootingConsumesOneRound() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");

        trigger.shootingGun(target);

        assertEquals("Rounds: 29/30", trigger.getAmmoStatus());
    }

    @Test
    public void testSprayAndPrayConsumesRounds() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");

        trigger.sprayAndPray(target);

        assertTrue(trigger.getAmmoStatus().startsWith("Rounds: "));
        assertNotEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testShootingWithNullTarget() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertEquals(0, trigger.shootingGun(null));
        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testSprayAndPrayWithNullTarget() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertEquals(0, trigger.sprayAndPray(null));
        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testShootingDeadTarget() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, trigger.shootingGun(target));
        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testSprayAndPrayDeadTarget() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, trigger.sprayAndPray(target));
        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testReloadRestoresAmmo() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");

        trigger.shootingGun(target);
        trigger.reload();

        assertEquals("Rounds: 30/30", trigger.getAmmoStatus());
    }

    @Test
    public void testDeadTriggerHappyCannotReload() {
        TriggerHappy trigger = new TriggerHappy("Spray");
        Gunner target = new Gunner("Target");

        trigger.shootingGun(target);
        trigger.takeDamageIgnoringDefense(1000);

        trigger.reload();

        assertEquals("Rounds: 29/30", trigger.getAmmoStatus());
    }

    @Test
    public void testMaxCombatChoices() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertEquals(3, trigger.getMaxCombatChoices());
    }

    @Test
    public void testStatusIncludesAmmo() {
        TriggerHappy trigger = new TriggerHappy("Spray");

        assertTrue(trigger.getStatus().contains("Rounds: 30/30"));
    }
}
