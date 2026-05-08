package dsa;

import model.Product;
import java.util.*;

public class ProductManager {

    private final List<Product> products = new ArrayList<>();

    public void addProduct(Product p) {
        products.add(p);
    }

    public void removeProduct(int id) {
        products.removeIf(p -> p.getId() == id);
    }

    public List<Product> getProductsSortedByQuantity() {
        List<Product> copy = new ArrayList<>(products);
        copy.sort(Comparator.comparingInt(Product::getQuantity));
        return copy;
    }

    public List<Product> getAllProducts() {
        return products;
    }
}
