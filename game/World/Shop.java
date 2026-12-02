package World;

import Engine.Party;
import Items.Inventory;
import Items.Item;
import Items.Potion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Shop {
    private final String name;
    private final List<Item> stock;
    private final List<Item> stockTemplate;

    public Shop(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Shop name cannot be empty.");
        }

        this.name = name;
        stock = new ArrayList<>();
        stockTemplate = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public List<Item> getStock() {
        return Collections.unmodifiableList(stock);
    }

    public void addStock(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        stock.add(item);
        stockTemplate.add(item);
    }

    public boolean buyItem(int stockIndex, Party party) {

        if (party == null) {
            return false;
        }

        if (stockIndex < 0 || stockIndex >= stock.size()) {
            System.out.println("Invalid shop selection.");
            return false;
        }

        Item item = stock.get(stockIndex);

        Inventory inventory = party.getInventory();

        if (party.getGold() < item.getValue()) {
            System.out.println("Not enough gold!");
            return false;
        }

        if (inventory.isFull()) {
            System.out.println("Inventory is full!");
            return false;
        }

        if (!inventory.addItem(item)) {
            return false;
        }

        party.spendGold(item.getValue());

        stock.remove(stockIndex);

        System.out.println("Purchased " + item.getName()
                + " for " + item.getValue() + " gold.");

        return true;
    }

    public void displayStock() {
        System.out.println("\n=== " + name + " ===");

        if (stock.isEmpty()) {
            System.out.println("The shop is out of stock.");
            return;
        }

        for (int i = 0; i < stock.size(); i++) {
            Item item = stock.get(i);
            System.out.println((i + 1) + ". " + item.getName()
                    + " - " + item.getValue() + " gold");
        }
    }
    public void restock() {
        stock.clear();
        stock.addAll(stockTemplate);

        System.out.println("The store has restocked!");
    }
}
