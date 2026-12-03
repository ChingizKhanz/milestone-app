package edu.gcu.cst239.askarov.chingiz.milestone_app.services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import edu.gcu.cst239.askarov.chingiz.milestone_app.models.InventoryItem;
import edu.gcu.cst239.askarov.chingiz.milestone_app.models.Product;

/**
 * Manages the inventory of the store in memory.
 * Owns the list of inventory items and answers any question the menu is asked
 * about.
 * Never reads from or writes to the console.
 */
public class InventoryManager implements InventoryService {

    private final List<InventoryItem> inventory;

    /**
     * Creates an inventory manager that starts with a copy of the given items.
     * Tests use this so they know exactly what is in the inventory.
     * 
     * @param items the starting inventory items
     */

    public InventoryManager(List<InventoryItem> items) {
        inventory = new ArrayList<>(items);
    }

    @Override
    public synchronized List<InventoryItem> getAllInventoryItems() {
        return List.copyOf(inventory);
    }

    @Override
    public synchronized InventoryItem getInventoryItemByProductId(int productId) {
        for (InventoryItem item : inventory) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    @Override
    public synchronized List<InventoryItem> searchProductsByName(String searchTerm) {
        List<InventoryItem> results = new ArrayList<>();
        String term = searchTerm.toLowerCase();
        for (InventoryItem item : inventory) {
            if (item.getProduct().getName().toLowerCase().contains(term)) {
                results.add(item);
            }
        }
        return results;
    }

    @Override
    public synchronized List<InventoryItem> searchProductsByDescription(String searchTerm) {
        List<InventoryItem> results = new ArrayList<>();
        String term = searchTerm.toLowerCase();
        for (InventoryItem item : inventory) {
            if (item.getProduct().getDescription().toLowerCase().contains(term)) {
                results.add(item);
            }
        }
        return results;
    }

    @Override
    public synchronized boolean addInventoryItem(InventoryItem item) {
        if (item == null) {
            return false;
        }
        int id = item.getProduct().getId();
        if (getInventoryItemByProductId(id) != null) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    @Override
    public synchronized boolean updateProduct(Product updatedProduct) {
        for (int i = 0; i < inventory.size(); i++) {
            InventoryItem old = inventory.get(i);
            if (old.getProduct().getId() == updatedProduct.getId()) {
                int quantity = old.getQuantityInStock();
                inventory.set(i, new InventoryItem(updatedProduct, quantity));
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean updateQuantity(int productId, int quantityInStock) {
        if (quantityInStock < 0) {
            return false;
        }
        for (int i = 0; i < inventory.size(); i++) {
            InventoryItem old = inventory.get(i);
            if (old.getProduct().getId() == productId) {
                Product product = old.getProduct();
                inventory.set(i, new InventoryItem(product, quantityInStock));
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean removeProductById(int productId) {
        InventoryItem item = getInventoryItemByProductId(productId);
        if (item == null) {
            return false;
        }
        inventory.remove(item);
        return true;
    }

    @Override
    public synchronized void clearInventory() {
        inventory.clear();
    }

    /**
     * Returns a sorted copy by product name. The stored list is not reordered.
     * @return the inventory items in name order
     */
    @Override
    public synchronized List<InventoryItem> getInventoryItemsSortedByName() {
        List<InventoryItem> sorted = new ArrayList<>(inventory);
        sorted.sort(Comparator.comparing(item -> item.getProduct().getName()));
        return sorted;
    }

    /**
     * Returns a sorted copy by date of manufacture. The stored list is not reordered.
     * @return the inventory items from oldest to newest
     */
    @Override
    public synchronized List<InventoryItem> getInventoryItemsSortedByDate() {
        List<InventoryItem> sorted = new ArrayList<>(inventory);
        sorted.sort(Comparator.comparing(item -> item.getProduct().getDateOfManufacture()));
        return sorted;
    }

    /**
     * Returns a sorted copy by price. The stored list is not reordered.
     * @return the inventory items from cheapest to most expensive
     */
    @Override
    public synchronized List<InventoryItem> getInventoryItemsSortedByPrice() {
        List<InventoryItem> sorted = new ArrayList<>(inventory);
        sorted.sort(Comparator.comparingDouble(item -> item.getProduct().getPrice()));
        return sorted;
    }
}