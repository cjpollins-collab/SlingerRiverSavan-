
package Tests;

import Items.Weapon;
import Items.WeaponEffect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class WeaponTest {

    @Test
    public void testWeaponCreation() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertEquals("Iron Sword", weapon.getName());
        assertEquals(50, weapon.getValue());
        assertEquals(15, weapon.getAttackBonus());
    }

    @Test
    public void testNegativeAttackBonus() {
        assertThrows(IllegalArgumentException.class, () ->
                new Weapon("Broken Sword", "A sword.", 20, -5)
        );
    }

    @Test
    public void testZeroAttackBonus() {
        Weapon weapon = new Weapon(
                "Training Sword", "A practice weapon.", 10, 0
        );

        assertEquals(0, weapon.getAttackBonus());
    }

    @Test
    public void testWeaponItemType() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertEquals("Weapon", weapon.getItemType());
    }

    @Test
    public void testWeaponStartsWithoutEffects() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertTrue(weapon.getEffects().isEmpty());
    }

    @Test
    public void testNullEffectIsIgnored() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        weapon.addEffect(null);

        assertTrue(weapon.getEffects().isEmpty());
    }

    @Test
    public void testNoneEffectIsIgnored() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        weapon.addEffect(WeaponEffect.NONE);

        assertTrue(weapon.getEffects().isEmpty());
    }

    @Test
    public void testEffectsListCannotBeModified() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertThrows(UnsupportedOperationException.class, () ->
                weapon.getEffects().add(WeaponEffect.NONE)
        );
    }


    @Test
    public void testAddDoubleAbilityDamageEffect() {
        Weapon weapon = new Weapon(
                "Magic Staff", "A magical weapon.", 100, 20
        );

        weapon.addEffect(WeaponEffect.DOUBLE_ABILITY_DAMAGE);

        assertTrue(weapon.hasEffect(
                WeaponEffect.DOUBLE_ABILITY_DAMAGE
        ));
    }

    @Test
    public void testAddIncreaseCriticalChanceEffect() {
        Weapon weapon = new Weapon(
                "Lucky Blade", "A critical weapon.", 100, 15
        );

        weapon.addEffect(WeaponEffect.INCREASE_CRITICAL_CHANCE);

        assertTrue(weapon.hasEffect(
                WeaponEffect.INCREASE_CRITICAL_CHANCE
        ));
    }

    @Test
    public void testAddRestoreAmmoOnKillEffect() {
        Weapon weapon = new Weapon(
                "Hunter Rifle", "A hunting weapon.", 100, 25
        );

        weapon.addEffect(WeaponEffect.RESTORE_AMMO_ON_KILL);

        assertTrue(weapon.hasEffect(
                WeaponEffect.RESTORE_AMMO_ON_KILL
        ));
    }

    @Test
    public void testAddIncreaseHealingEffect() {
        Weapon weapon = new Weapon(
                "Healing Staff", "A healing weapon.", 100, 10
        );

        weapon.addEffect(WeaponEffect.INCREASE_HEALING);

        assertTrue(weapon.hasEffect(
                WeaponEffect.INCREASE_HEALING
        ));
    }

    @Test
    public void testAddIgnoreDefenseEffect() {
        Weapon weapon = new Weapon(
                "Piercing Sword", "A piercing weapon.", 100, 25
        );

        weapon.addEffect(WeaponEffect.IGNORE_DEFENSE);

        assertTrue(weapon.hasEffect(
                WeaponEffect.IGNORE_DEFENSE
        ));
    }

    @Test
    public void testAddBurnEnemyEffect() {
        Weapon weapon = new Weapon(
                "Flame Sword", "A burning weapon.", 100, 30
        );

        weapon.addEffect(WeaponEffect.BURN_ENEMY);

        assertTrue(weapon.hasEffect(
                WeaponEffect.BURN_ENEMY
        ));
    }

    @Test
    public void testDuplicateEffectIsNotAdded() {
        Weapon weapon = new Weapon(
                "Flame Sword", "A burning weapon.", 100, 30
        );

        weapon.addEffect(WeaponEffect.BURN_ENEMY);
        weapon.addEffect(WeaponEffect.BURN_ENEMY);

        assertEquals(1, weapon.getEffects().size());
    }

    @Test
    public void testMultipleDifferentEffectsCanBeAdded() {
        Weapon weapon = new Weapon(
                "Legendary Sword", "A powerful weapon.", 200, 40
        );

        weapon.addEffect(WeaponEffect.BURN_ENEMY);
        weapon.addEffect(WeaponEffect.IGNORE_DEFENSE);
        weapon.addEffect(WeaponEffect.INCREASE_CRITICAL_CHANCE);

        assertEquals(3, weapon.getEffects().size());
        assertTrue(weapon.hasEffect(WeaponEffect.BURN_ENEMY));
        assertTrue(weapon.hasEffect(WeaponEffect.IGNORE_DEFENSE));
        assertTrue(weapon.hasEffect(
                WeaponEffect.INCREASE_CRITICAL_CHANCE
        ));
    }

    @Test
    public void testHasEffectReturnsFalseForMissingEffect() {
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertFalse(weapon.hasEffect(WeaponEffect.BURN_ENEMY));
    }

    @Test
    public void testAddingNoneDoesNotRemoveExistingEffects() {
        Weapon weapon = new Weapon(
                "Flame Sword", "A burning weapon.", 100, 30
        );

        weapon.addEffect(WeaponEffect.BURN_ENEMY);
        weapon.addEffect(WeaponEffect.NONE);

        assertEquals(1, weapon.getEffects().size());
        assertTrue(weapon.hasEffect(WeaponEffect.BURN_ENEMY));
    }

}
