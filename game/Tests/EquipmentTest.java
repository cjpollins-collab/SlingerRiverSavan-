
package Tests;

import Items.Equipment;
import Items.Weapon;
import Items.Armor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class EquipmentTest {

    @Test
    public void testEquipmentStartsEmpty() {
        Equipment equipment = new Equipment();

        assertNull(equipment.getEquippedWeapon());
        assertNull(equipment.getEquippedArmor());
    }

    @Test
    public void testEquipWeapon() {
        Equipment equipment = new Equipment();
        Weapon weapon = new Weapon(
                "Iron Sword", "A basic sword.", 50, 15
        );

        assertTrue(equipment.equipWeapon(weapon));
        assertSame(weapon, equipment.getEquippedWeapon());
    }

    @Test
    public void testEquipNullWeapon() {
        Equipment equipment = new Equipment();

        assertFalse(equipment.equipWeapon(null));
        assertNull(equipment.getEquippedWeapon());
    }

    @Test
    public void testEquipArmor() {
        Equipment equipment = new Equipment();
        Armor armor = new Armor(
                "Iron Armor", "Protective armor.", 75, 20
        );

        assertTrue(equipment.equipArmor(armor));
        assertSame(armor, equipment.getEquippedArmor());
    }

    @Test
    public void testEquipNullArmor() {
        Equipment equipment = new Equipment();

        assertFalse(equipment.equipArmor(null));
        assertNull(equipment.getEquippedArmor());
    }

    @Test
    public void testReplaceWeapon() {
        Equipment equipment = new Equipment();

        Weapon firstWeapon = new Weapon(
                "Iron Sword", "Basic sword.", 50, 15
        );

        Weapon secondWeapon = new Weapon(
                "Steel Sword", "Stronger sword.", 100, 30
        );

        equipment.equipWeapon(firstWeapon);
        equipment.equipWeapon(secondWeapon);

        assertSame(secondWeapon, equipment.getEquippedWeapon());
    }

    @Test
    public void testReplaceArmor() {
        Equipment equipment = new Equipment();

        Armor firstArmor = new Armor(
                "Leather Armor", "Light armor.", 40, 10
        );

        Armor secondArmor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        equipment.equipArmor(firstArmor);
        equipment.equipArmor(secondArmor);

        assertSame(secondArmor, equipment.getEquippedArmor());
    }

    @Test
    public void testUnequipWeapon() {
        Equipment equipment = new Equipment();
        Weapon weapon = new Weapon(
                "Iron Sword", "Basic sword.", 50, 15
        );

        equipment.equipWeapon(weapon);

        assertSame(weapon, equipment.unequipWeapon());
        assertNull(equipment.getEquippedWeapon());
    }

    @Test
    public void testUnequipArmor() {
        Equipment equipment = new Equipment();
        Armor armor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        equipment.equipArmor(armor);

        assertSame(armor, equipment.unequipArmor());
        assertNull(equipment.getEquippedArmor());
    }

    @Test
    public void testUnequipWhenNothingIsEquipped() {
        Equipment equipment = new Equipment();

        assertNull(equipment.unequipWeapon());
        assertNull(equipment.unequipArmor());
    }

    @Test
    public void testTotalAttackBonusWithoutWeapon() {
        Equipment equipment = new Equipment();

        assertEquals(0, equipment.getTotalAttackBonus());
    }

    @Test
    public void testTotalDefenseBonusWithoutArmor() {
        Equipment equipment = new Equipment();

        assertEquals(0, equipment.getTotalDefenseBonus());
    }

    @Test
    public void testTotalAttackBonusWithWeapon() {
        Equipment equipment = new Equipment();
        Weapon weapon = new Weapon(
                "Steel Sword", "A strong sword.", 100, 30
        );

        equipment.equipWeapon(weapon);

        assertEquals(30, equipment.getTotalAttackBonus());
    }

    @Test
    public void testTotalDefenseBonusWithArmor() {
        Equipment equipment = new Equipment();
        Armor armor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        equipment.equipArmor(armor);

        assertEquals(20, equipment.getTotalDefenseBonus());
    }

    @Test
    public void testEquippingWeaponAndArmorTogether() {
        Equipment equipment = new Equipment();

        Weapon weapon = new Weapon(
                "Steel Sword", "A strong sword.", 100, 30
        );

        Armor armor = new Armor(
                "Iron Armor", "Heavy armor.", 75, 20
        );

        equipment.equipWeapon(weapon);
        equipment.equipArmor(armor);

        assertSame(weapon, equipment.getEquippedWeapon());
        assertSame(armor, equipment.getEquippedArmor());
        assertEquals(30, equipment.getTotalAttackBonus());
        assertEquals(20, equipment.getTotalDefenseBonus());
    }
}
