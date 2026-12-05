
package Tests;

import characters.Daji;
import characters.Gunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class DajiTest {

    @Test
    public void testDajiCreation() {
        Daji daji = new Daji("Daji");

        assertEquals("Daji", daji.getName());
        assertEquals(120, daji.getHp());
        assertEquals(120, daji.getMaxhp());
        assertEquals(15, daji.getAttack());
        assertEquals(30, daji.getDefense());
        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testCombatRole() {
        Daji daji = new Daji("Daji");

        assertEquals("Sniper: High damage with precision",
                daji.getCombatRole());
    }

    @Test
    public void testShootingConsumesAmmo() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");

        // Keep trying until a shot hits or ammo runs out.
        for (int i = 0; i < 3 && daji.getAmmoStatus().equals("Ammo: 3/3"); i++) {
            daji.shootingGun(target);
        }

        assertNotEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testFocusedShotConsumesTwoAmmo() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");

        daji.focusedShot(target);

        assertEquals("Ammo: 1/3", daji.getAmmoStatus());
    }

    @Test
    public void testShootingWithNullTarget() {
        Daji daji = new Daji("Daji");

        assertEquals(0, daji.shootingGun(null));
        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testFocusedShotWithNullTarget() {
        Daji daji = new Daji("Daji");

        assertEquals(0, daji.focusedShot(null));
        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testShootingDeadTarget() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, daji.shootingGun(target));
        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testFocusedShotDeadTarget() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");
        target.takeDamageIgnoringDefense(1000);

        assertEquals(0, daji.focusedShot(target));
        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testFocusedShotInsufficientAmmo() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");

        daji.focusedShot(target);

        assertEquals("Ammo: 1/3", daji.getAmmoStatus());

        assertEquals(0, daji.focusedShot(target));
        assertEquals("Ammo: 1/3", daji.getAmmoStatus());
    }

    @Test
    public void testReloadRestoresAmmo() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");

        daji.focusedShot(target);
        daji.reload();

        assertEquals("Ammo: 3/3", daji.getAmmoStatus());
    }

    @Test
    public void testDeadDajiCannotReload() {
        Daji daji = new Daji("Daji");
        Gunner target = new Gunner("Target");

        daji.focusedShot(target);
        daji.takeDamageIgnoringDefense(1000);

        daji.reload();

        assertEquals("Ammo: 1/3", daji.getAmmoStatus());
    }

    @Test
    public void testMaxCombatChoices() {
        Daji daji = new Daji("Daji");

        assertEquals(3, daji.getMaxCombatChoices());
    }

    @Test
    public void testStatusIncludesAmmo() {
        Daji daji = new Daji("Daji");

        assertTrue(daji.getStatus().contains("Ammo: 3/3"));
    }
}
