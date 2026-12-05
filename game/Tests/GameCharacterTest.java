
package Tests;

import characters.GameCharacter;
import characters.Gunner;
import Items.Weapon;
import Items.Armor;
import Items.WeaponEffect;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GameCharacterTest {

    @Test
    public void testCharacterCreation() {
        Gunner gunner = new Gunner("Lucky");

        assertEquals("Lucky", gunner.getName());
        assertTrue(gunner.getHp() > 0);
        assertTrue(gunner.getMaxhp() >= gunner.getHp());
    }

    @Test
    public void testCharacterStartsWithNoEquipment() {
        Gunner gunner = new Gunner("Lucky");

        assertNull(gunner.getEquipment().getEquippedWeapon());
        assertNull(gunner.getEquipment().getEquippedArmor());
    }

    @Test
    public void testWeaponIncreasesAttack() {
        Gunner gunner = new Gunner("Lucky");
        int originalAttack = gunner.getAttack();

        Weapon weapon = new Weapon(
                "Steel Sword", "A strong sword.", 100, 30
        );

        gunner.getEquipment().equipWeapon(weapon);

        assertEquals(originalAttack + 30, gunner.getAttack());
    }

    @Test
    public void testArmorIncreasesDefense() {
        Gunner gunner = new Gunner("Lucky");
        int originalDefense = gunner.getDefense();

        Armor armor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        gunner.getEquipment().equipArmor(armor);

        assertEquals(originalDefense + 20, gunner.getDefense());
    }

    @Test
    public void testReplacingWeaponUpdatesAttack() {
        Gunner gunner = new Gunner("Lucky");

        Weapon firstWeapon = new Weapon(
                "Iron Sword", "Basic sword.", 50, 15
        );

        Weapon secondWeapon = new Weapon(
                "Steel Sword", "Strong sword.", 100, 30
        );

        int originalAttack = gunner.getAttack();

        gunner.getEquipment().equipWeapon(firstWeapon);
        assertEquals(originalAttack + 15, gunner.getAttack());

        gunner.getEquipment().equipWeapon(secondWeapon);
        assertEquals(originalAttack + 30, gunner.getAttack());
    }

    @Test
    public void testUnequippingWeaponRemovesAttackBonus() {
        Gunner gunner = new Gunner("Lucky");
        int originalAttack = gunner.getAttack();

        Weapon weapon = new Weapon(
                "Steel Sword", "Strong sword.", 100, 30
        );

        gunner.getEquipment().equipWeapon(weapon);
        gunner.getEquipment().unequipWeapon();

        assertEquals(originalAttack, gunner.getAttack());
    }

    @Test
    public void testUnequippingArmorRemovesDefenseBonus() {
        Gunner gunner = new Gunner("Lucky");
        int originalDefense = gunner.getDefense();

        Armor armor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        gunner.getEquipment().equipArmor(armor);
        gunner.getEquipment().unequipArmor();

        assertEquals(originalDefense, gunner.getDefense());
    }

    @Test
    public void testHasWeaponEffectWhenEquipped() {
        Gunner gunner = new Gunner("Lucky");

        Weapon weapon = new Weapon(
                "Flame Sword", "A burning sword.", 100, 20
        );

        weapon.addEffect(WeaponEffect.BURN_ENEMY);
        gunner.getEquipment().equipWeapon(weapon);

        assertTrue(gunner.hasWeaponEffect(WeaponEffect.BURN_ENEMY));
    }

    @Test
    public void testHasWeaponEffectWithoutEquippedWeapon() {
        Gunner gunner = new Gunner("Lucky");

        assertFalse(gunner.hasWeaponEffect(WeaponEffect.BURN_ENEMY));
    }

    @Test
    public void testHasWeaponEffectReturnsFalseForMissingEffect() {
        Gunner gunner = new Gunner("Lucky");

        Weapon weapon = new Weapon(
                "Iron Sword", "Basic sword.", 50, 15
        );

        gunner.getEquipment().equipWeapon(weapon);

        assertFalse(gunner.hasWeaponEffect(WeaponEffect.BURN_ENEMY));
    }

    @Test
    public void testWeaponDamageIgnoresDefense() {
        Gunner attacker = new Gunner("Lucky");
        Gunner target = new Gunner("Target");

        Weapon weapon = new Weapon(
                "Piercing Sword", "Ignores defense.", 100, 20
        );

        weapon.addEffect(WeaponEffect.IGNORE_DEFENSE);
        attacker.getEquipment().equipWeapon(weapon);

        int oldHealth = target.getHp();

        int damage = attacker.dealWeaponDamageWithoutCritical(
                target, 40
        );

        assertEquals(40, damage);
        assertEquals(oldHealth - 40, target.getHp());
    }

    @Test
    public void testWeaponDamageRespectsDefenseWithoutIgnoreEffect() {
        Gunner attacker = new Gunner("Lucky");
        Gunner target = new Gunner("Target");

        Weapon weapon = new Weapon(
                "Iron Sword", "Basic sword.", 50, 15
        );

        attacker.getEquipment().equipWeapon(weapon);

        int oldHealth = target.getHp();
        int expectedDamage = Math.max(
                0, 40 - target.getDefense()
        );

        int damage = attacker.dealWeaponDamageWithoutCritical(
                target, 40
        );

        assertEquals(expectedDamage, damage);
        assertEquals(oldHealth - expectedDamage, target.getHp());
    }

    @Test
    public void testNegativeHealingThrowsException() {
        Gunner gunner = new Gunner("Lucky");

        assertThrows(IllegalArgumentException.class, () ->
                gunner.heal(-10)
        );
    }

    @Test
    public void testHealingDoesNotExceedMaximumHealth() {
        Gunner gunner = new Gunner("Lucky");

        gunner.takeDamageIgnoringDefense(20);
        gunner.heal(1000);

        assertEquals(gunner.getMaxhp(), gunner.getHp());
    }

    @Test
    public void testRestoreFullHealth() {
        Gunner gunner = new Gunner("Lucky");

        gunner.takeDamageIgnoringDefense(50);

        int restored = gunner.restoreFullHealth();

        assertEquals(gunner.getMaxhp(), gunner.getHp());
        assertEquals(50, restored);
    }

    @Test
    public void testDodgingCanBeEnabledAndDisabled() {
        Gunner gunner = new Gunner("Lucky");

        gunner.setDodging(true);
        assertTrue(gunner.isDodging());

        gunner.setDodging(false);
        assertFalse(gunner.isDodging());
    }

    @Test
    public void testGetStatusContainsCharacterName() {
        Gunner gunner = new Gunner("Lucky");

        assertTrue(gunner.getStatus().contains("Lucky"));
    }
}
