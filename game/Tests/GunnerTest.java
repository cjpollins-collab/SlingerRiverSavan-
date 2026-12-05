
package Tests;

import characters.BanditLeader;
import characters.Gunner;
import characters.Bandit;
import characters.GameCharacter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GunnerTest {

    @Test
    public void testGunnerCreation() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals("Sasha", gunner.getName());
        assertEquals(150, gunner.getHp());
        assertEquals(150, gunner.getMaxhp());
        assertEquals(10, gunner.getAttack());
        assertEquals(30, gunner.getDefense());
    }

    @Test
    public void testInitialAmmo() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testCombatRole() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals(
                "Gunner: shoot out a good amount of damage",
                gunner.getCombatRole()
        );
    }

    @Test
    public void testShootingConsumesOneAmmo() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        gunner.shootingGun(bandit);

        assertEquals("Ammo: 11/12", gunner.getAmmoStatus());
    }

    @Test
    public void testShootingDealsDamage() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        gunner.shootingGun(bandit);

        assertTrue(bandit.getHp() < bandit.getMaxhp());
    }

    @Test
    public void testShootingNullTarget() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals(0, gunner.shootingGun(null));
        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testShootingDeadTarget() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        bandit.takeDamageIgnoringDefense(1000);

        assertEquals(0, gunner.shootingGun(bandit));
        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testRapidFireConsumesTwoAmmo() {
        Gunner gunner = new Gunner("Sasha");
        BanditLeader bandit = new BanditLeader();

        gunner.rapidFire(bandit);

        assertEquals("Ammo: 10/12", gunner.getAmmoStatus());
    }

    @Test
    public void testRapidFireDealsDamage() {
        Gunner gunner = new Gunner("Sasha");
        BanditLeader bandit = new BanditLeader();

        gunner.rapidFire(bandit);

        assertTrue(bandit.getHp() < bandit.getMaxhp());
    }

    @Test
    public void testRapidFireNullTarget() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals(0, gunner.rapidFire(null));
        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testRapidFireDeadTarget() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        bandit.takeDamageIgnoringDefense(1000);

        assertEquals(0, gunner.rapidFire(bandit));
        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testReloadRestoresAmmo() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        gunner.shootingGun(bandit);
        gunner.reload();

        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testReloadDoesNotExceedMaximum() {
        Gunner gunner = new Gunner("Sasha");

        gunner.reload();

        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testDeadGunnerCannotReload() {
        Gunner gunner = new Gunner("Sasha");

        gunner.takeDamageIgnoringDefense(1000);
        gunner.reload();

        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testGetStatusIncludesAmmo() {
        Gunner gunner = new Gunner("Sasha");

        assertTrue(gunner.getStatus().contains("Ammo: 12/12"));
    }

    @Test
    public void testMaximumCombatChoices() {
        Gunner gunner = new Gunner("Sasha");

        assertEquals(3, gunner.getMaxCombatChoices());
    }

    @Test
    public void testExecuteReloadAction() {
        Gunner gunner = new Gunner("Sasha");
        Bandit bandit = new Bandit();

        gunner.shootingGun(bandit);
        gunner.executeCombatAction(3, bandit, null);

        assertEquals("Ammo: 12/12", gunner.getAmmoStatus());
    }

    @Test
    public void testExecuteDodgeAction() {
        Gunner gunner = new Gunner("Sasha");

        gunner.executeCombatAction(5, null, null);

        assertTrue(gunner.isDodging());
    }

    @Test
    public void testCombatMenu() {
        Gunner gunner = new Gunner("Sasha");

        java.io.ByteArrayOutputStream output =
                new java.io.ByteArrayOutputStream();

        java.io.PrintStream original = System.out;

        try {
            System.setOut(new java.io.PrintStream(output));
            gunner.printCombatMenu();
        } finally {
            System.setOut(original);
        }

        String menu = output.toString();

        assertTrue(menu.contains("1. Shoot"));
        assertTrue(menu.contains("2. Rapid Fire"));
        assertTrue(menu.contains("3. Reload"));
        assertTrue(menu.contains("4. Dodge"));
    }
}
