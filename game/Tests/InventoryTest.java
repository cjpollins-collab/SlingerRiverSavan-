
package Tests;

import Items.Inventory;
import Items.Item;
import Items.Potion;
import Items.Weapon;
import characters.Gunner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InventoryTest {

    @Test
    public void testInventoryCreation() {

        Inventory inventory = new Inventory();

        assertNotNull(inventory);
        assertEquals(0, inventory.getSize());
        assertEquals(20, inventory.getCapacity());
        assertTrue(inventory.isEmpty());
    }

    @Test
    public void testCustomCapacity() {

        Inventory inventory = new Inventory(5);

        assertEquals(5, inventory.getCapacity());
    }

    @Test
    public void testInvalidCapacity() {

        assertThrows(IllegalArgumentException.class, () -> {
            new Inventory(0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Inventory(-5);
        });
    }

    @Test
    public void testAddPotion() {

        Inventory inventory = new Inventory();

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        assertTrue(inventory.addItem(potion));
        assertEquals(1, inventory.getSize());
        assertFalse(inventory.isEmpty());
        assertSame(potion, inventory.getItem(0));
    }

    @Test
    public void testAddNullItem() {

        Inventory inventory = new Inventory();

        assertFalse(inventory.addItem(null));
        assertEquals(0, inventory.getSize());
    }

    @Test
    public void testInventoryCapacity() {

        Inventory inventory = new Inventory(1);

        Potion potion1 = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        Potion potion2 = new Potion(
                "Medical Potion",
                "Restores meds",
                30,
                Potion.PotionType.MEDICAL,
                5
        );

        assertTrue(inventory.addItem(potion1));
        assertTrue(inventory.isFull());

        assertFalse(inventory.addItem(potion2));

        assertEquals(1, inventory.getSize());
    }

    @Test
    public void testRemoveItem() {

        Inventory inventory = new Inventory();

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        inventory.addItem(potion);

        assertTrue(inventory.removeItem(potion));
        assertEquals(0, inventory.getSize());
        assertTrue(inventory.isEmpty());
    }

    @Test
    public void testRemoveInvalidItem() {

        Inventory inventory = new Inventory();

        assertFalse(inventory.removeItem(null));
        assertFalse(inventory.removeItem(null));
    }

    @Test
    public void testGetInvalidIndex() {

        Inventory inventory = new Inventory();

        assertNull(inventory.getItem(0));
        assertNull(inventory.getItem(-1));
    }

    @Test
    public void testGetItemsCannotBeModified() {

        Inventory inventory = new Inventory();

        assertThrows(UnsupportedOperationException.class, () -> {
            inventory.getItems().add(null);
        });
    }

    @Test
    public void testUsingPotionRemovesItFromInventory() {

        Inventory inventory = new Inventory();

        Gunner gunner = new Gunner("Lucky");

        Potion potion = new Potion(
                "Health Potion",
                "Restores health",
                25,
                Potion.PotionType.HEALTH,
                50
        );

        inventory.addItem(potion);

        gunner.takeDamageIgnoringDefense(60);

        assertTrue(gunner.getHp() < gunner.getMaxhp());

        assertTrue(inventory.usePotion(0, gunner));

        assertEquals(0, inventory.getSize());
        assertTrue(inventory.isEmpty());
    }
}
