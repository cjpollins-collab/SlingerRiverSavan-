
package Tests;

import characters.Shotgun;
import characters.Gunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShotgunTest {

    @Test
    public void testShotgunCreation() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertEquals("Boomstick", shotgun.getName());
        assertEquals(100, shotgun.getHp());
        assertEquals(100, shotgun.getMaxhp());
        assertEquals(15, shotgun.getAttack());
        assertEquals(15, shotgun.getDefense());
        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testCombatRole() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertEquals("Shotgun: Close and personal damage",
                shotgun.getCombatRole());
    }

    @Test
    public void testShootingConsumesOneShell() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");

        shotgun.shootingGun(target);

        assertEquals("Shells: 4/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testPumpingShotgunConsumesTwoShells() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");

        shotgun.PumpingShotgun(target);

        assertEquals("Shells: 3/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testShootingWithNullTarget() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertEquals(0, shotgun.shootingGun(null));
        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testPumpingWithNullTarget() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertEquals(0, shotgun.PumpingShotgun(null));
        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testShootingDeadTarget() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, shotgun.shootingGun(target));
        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testPumpingDeadTarget() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, shotgun.PumpingShotgun(target));
        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testPumpingWithInsufficientShells() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");

        // Use four shells, leaving only one.
        for (int i = 0; i < 4; i++) {
            shotgun.shootingGun(target);
        }

        assertEquals("Shells: 1/5", shotgun.getAmmoStatus());

        assertEquals(0, shotgun.PumpingShotgun(target));
        assertEquals("Shells: 1/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testReloadRestoresShells() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");

        shotgun.shootingGun(target);
        shotgun.PumpingShotgun(target);

        assertEquals("Shells: 2/5", shotgun.getAmmoStatus());

        shotgun.reload();

        assertEquals("Shells: 5/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testDeadShotgunCannotReload() {
        Shotgun shotgun = new Shotgun("Boomstick");
        Gunner target = new Gunner("Target");

        shotgun.shootingGun(target);
        shotgun.takeDamageIgnoringDefense(1000);

        shotgun.reload();

        assertEquals("Shells: 4/5", shotgun.getAmmoStatus());
    }

    @Test
    public void testMaxCombatChoices() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertEquals(3, shotgun.getMaxCombatChoices());
    }

    @Test
    public void testStatusIncludesShells() {
        Shotgun shotgun = new Shotgun("Boomstick");

        assertTrue(shotgun.getStatus().contains("Shells: 5/5"));
    }
}
