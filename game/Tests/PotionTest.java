
package Tests;

import Items.Potion;
import characters.Gunner;
import characters.Sawbone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PotionTest {

    @Test
    public void testHealthPotionCreation() {

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        assertEquals("Health Potion", potion.getName());
        assertEquals(Potion.PotionType.HEALTH,
                potion.getPotionType());
        assertEquals(50, potion.getRestoreAmount());
        assertEquals("HEALTH Potion", potion.getItemType());
    }

    @Test
    public void testMedicalPotionCreation() {

        Potion potion = new Potion(
                "Medical Potion",
                "Restores medical supplies",
                30,
                Potion.PotionType.MEDICAL,
                5
        );

        assertEquals(Potion.PotionType.MEDICAL,
                potion.getPotionType());
        assertEquals(5, potion.getRestoreAmount());
    }

    @Test
    public void testNullPotionType() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Potion(
                    "Invalid Potion",
                    "Invalid",
                    10,
                    null,
                    50
            );
        });
    }

    @Test
    public void testInvalidRestoreAmount() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Potion(
                    "Invalid Potion",
                    "Invalid",
                    10,
                    Potion.PotionType.HEALTH,
                    0
            );
        });
    }

    @Test
    public void testHealthPotionHealing() {

        Gunner gunner = new Gunner("Lucky");

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        // Deal enough damage to get past the Gunner's defense.
        gunner.takeDamageIgnoringDefense(60);

        int damagedHealth = gunner.getHp();

        assertTrue(damagedHealth < gunner.getMaxhp());

        // Use the potion.
        assertTrue(potion.applyTo(gunner));

        assertEquals(
                Math.min(gunner.getMaxhp(), damagedHealth + 50),
                gunner.getHp()
        );
    }

    @Test
    public void testPotionCannotHealFullHealth() {

        Gunner gunner = new Gunner("Lucky");

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        assertFalse(potion.applyTo(gunner));
    }

    @Test
    public void testPotionCannotBeUsedOnNullTarget() {

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        assertFalse(potion.applyTo(null));
    }

    @Test
    public void testPotionTypeDescription() {

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        assertEquals("HEALTH Potion", potion.getItemType());
    }

    @Test
    public void testCharacterCanHealMultipleTimes() {

        Gunner gunner = new Gunner("Lucky");

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                30
        );

        gunner.takeDamageIgnoringDefense(80);

        assertTrue(potion.applyTo(gunner));

        int healthAfterFirstPotion = gunner.getHp();

        gunner.takeDamageIgnoringDefense(20);

        assertTrue(gunner.getHp() < healthAfterFirstPotion);

        assertTrue(potion.applyTo(gunner));

        assertTrue(gunner.getHp() > healthAfterFirstPotion - 20);
        assertTrue(gunner.getHp() <= gunner.getMaxhp());
    }
}
