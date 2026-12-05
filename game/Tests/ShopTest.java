
package Tests;

import World.Shop;
import Engine.Party;
import Items.Potion;
import Items.Item;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShopTest {

    private Potion createPotion() {
        return new Potion(
                "Health Potion",
                "Restores 50 HP.",
                40,
                Potion.PotionType.HEALTH,
                50
        );
    }

    @Test
    public void testShopCreation() {
        Shop shop = new Shop("General Store");

        assertEquals("General Store", shop.getName());
        assertTrue(shop.getStock().isEmpty());
    }

    @Test
    public void testNullShopName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Shop(null)
        );
    }

    @Test
    public void testEmptyShopName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Shop("")
        );
    }

    @Test
    public void testAddStock() {
        Shop shop = new Shop("General Store");
        Potion potion = createPotion();

        shop.addStock(potion);

        assertEquals(1, shop.getStock().size());
        assertSame(potion, shop.getStock().get(0));
    }

    @Test
    public void testAddNullItem() {
        Shop shop = new Shop("General Store");

        assertThrows(
                IllegalArgumentException.class,
                () -> shop.addStock(null)
        );

        assertTrue(shop.getStock().isEmpty());
    }

    @Test
    public void testGetStockCannotBeModified() {
        Shop shop = new Shop("General Store");

        shop.addStock(createPotion());

        List<Item> stock = shop.getStock();

        assertThrows(
                UnsupportedOperationException.class,
                () -> stock.add(createPotion())
        );
    }

    @Test
    public void testSuccessfulPurchase() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        Potion potion = createPotion();
        shop.addStock(potion);

        assertTrue(shop.buyItem(0, party));

        assertEquals(60, party.getGold());
        assertEquals(1, party.getInventory().getSize());
        assertTrue(shop.getStock().isEmpty());
    }

    @Test
    public void testPurchasedItemAddedToInventory() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        Potion potion = createPotion();
        shop.addStock(potion);

        shop.buyItem(0, party);

        assertSame(
                potion,
                party.getInventory().getItem(0)
        );
    }

    @Test
    public void testPurchaseDeductsCorrectGold() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        shop.addStock(createPotion());

        shop.buyItem(0, party);

        assertEquals(60, party.getGold());
    }

    @Test
    public void testPurchaseWithInsufficientGold() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        party.setGold(20);
        shop.addStock(createPotion());

        assertFalse(shop.buyItem(0, party));

        assertEquals(20, party.getGold());
        assertEquals(0, party.getInventory().getSize());
        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testPurchaseWithNullParty() {
        Shop shop = new Shop("General Store");

        shop.addStock(createPotion());

        assertFalse(shop.buyItem(0, null));

        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testPurchaseWithInvalidIndex() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        shop.addStock(createPotion());

        assertFalse(shop.buyItem(-1, party));
        assertFalse(shop.buyItem(1, party));

        assertEquals(100, party.getGold());
        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testPurchaseWhenInventoryIsFull() {
        Shop shop = new Shop("General Store");
        Party party = new Party();

        for (int i = 0; i < party.getInventory().getCapacity(); i++) {
            party.getInventory().addItem(createPotion());
        }

        shop.addStock(createPotion());

        assertFalse(shop.buyItem(0, party));

        assertEquals(100, party.getGold());
        assertEquals(20, party.getInventory().getSize());
        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testRestockRestoresItems() {
        Shop shop = new Shop("General Store");

        shop.addStock(createPotion());

        shop.buyItem(0, new Party());

        assertTrue(shop.getStock().isEmpty());

        shop.restock();

        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testRestockRestoresOriginalItem() {
        Shop shop = new Shop("General Store");

        Potion potion = createPotion();
        shop.addStock(potion);

        shop.buyItem(0, new Party());
        shop.restock();

        assertSame(potion, shop.getStock().get(0));
    }

    @Test
    public void testRestockDoesNotDuplicateItems() {
        Shop shop = new Shop("General Store");

        shop.addStock(createPotion());
        shop.restock();

        assertEquals(1, shop.getStock().size());
    }

    @Test
    public void testMultiplePurchases() {
        Shop shop = new Shop("Test Shop");
        Party party = new Party();

        // Give the party enough gold for both purchases.
        party.setGold(120);

        shop.addStock(createPotion());
        shop.addStock(new Potion(
                "Large Health Potion",
                "Restores 100 HP.",
                75,
                Potion.PotionType.HEALTH,
                100
        ));

        assertTrue(shop.buyItem(0, party));
        assertTrue(shop.buyItem(0, party));

        assertEquals(2, party.getInventory().getSize());
        assertEquals(5, party.getGold());
        assertEquals(0, shop.getStock().size());
    }
}
