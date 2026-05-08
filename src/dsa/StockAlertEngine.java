package dsa;

import model.Product;
import java.util.PriorityQueue;
import java.util.Comparator;

public class StockAlertEngine {

    private final PriorityQueue<Product> minHeap;

    public StockAlertEngine() {
        minHeap = new PriorityQueue<>(
                Comparator.comparingInt(Product::getQuantity)
        );
    }

    public void updateStock(Product product) {
        minHeap.removeIf(p -> p.getId() == product.getId());
        minHeap.offer(product);
    }

    public Product getCriticalStock() {
        return minHeap.peek(); // O(1)
    }

    public PriorityQueue<Product> getAllCritical() {
        return new PriorityQueue<>(minHeap);
    }
}
