package controller;

import dsa.ProductManager;
import dsa.ProductTrie;
import dsa.StockAlertEngine;
import model.Product;
import java.util.ArrayList;
import java.util.List;

public class ProductController {

    // DSA Components
    private final ProductTrie trie = new ProductTrie();
    private final ProductManager manager = new ProductManager();
    private final StockAlertEngine alertEngine = new StockAlertEngine();

    /**
     * Adds a product to all DSA structures:
     * 1. Manager (LinkedList/ArrayList) for storage.
     * 2. StockEngine (PriorityQueue) for low-stock alerts.
     * 3. Trie (Prefix Tree) for fast autocomplete.
     */
    public void addProduct(int id, String name, int qty, double price) {
        // Basic Validation
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Product name cannot be empty");
        if (qty < 0) throw new IllegalArgumentException("Quantity cannot be negative");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");

        Product p = new Product(id, name, qty, price);

        manager.addProduct(p);
        alertEngine.updateStock(p);
        trie.insert(name);
    }

    public List<Product> getAllProducts() {
        return manager.getAllProducts();
    }

    /**
     * Used by the autocomplete dropdown (returns Strings)
     */
    public List<String> autocomplete(String prefix) {
        return trie.searchPrefix(prefix);
    }

    /**
     * Used by the SearchBarView Table (returns Product objects).
     * Filters the full list based on the search query.
     */
    public List<Product> searchProducts(String query) {
        List<Product> results = new ArrayList<>();

        if (query == null || query.trim().isEmpty()) {
            return results;
        }

        String lowerQuery = query.toLowerCase();

        // Linear search through the manager's list (O(n))
        // Note: For very large datasets, you would map the Trie output to Product objects instead.
        for (Product p : manager.getAllProducts()) {
            if (p.getName().toLowerCase().contains(lowerQuery)) {
                results.add(p);
            }
        }
        return results;
    }

    public Product getLowestStockProduct() {
        return alertEngine.getCriticalStock();
    }
}