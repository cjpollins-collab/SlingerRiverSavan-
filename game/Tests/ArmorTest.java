
package Tests;

import Items.Armor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ArmorTest {

    @Test
    public void testArmorCreation() {
        Armor armor = new Armor(
                "Iron Armor", "Protective iron armor.", 75, 20
        );

        assertEquals("Iron Armor", armor.getName());
        assertEquals(75, armor.getValue());
        assertEquals(20, armor.getDefenseBonus());
    }

    @Test
    public void testNegativeDefenseBonus() {
        assertThrows(IllegalArgumentException.class, () ->
                new Armor("Broken Armor", "Damaged armor.", 20, -5)
        );
    }

    @Test
    public void testZeroDefenseBonus() {
        Armor armor = new Armor(
                "Cloth Armor", "Basic clothing.", 10, 0
        );

        assertEquals(0, armor.getDefenseBonus());
    }

    @Test
    public void testArmorItemType() {
        Armor armor = new Armor(
                "Iron Armor", "Protective iron armor.", 75, 20
        );

        assertEquals("Armor", armor.getItemType());
    }
}
