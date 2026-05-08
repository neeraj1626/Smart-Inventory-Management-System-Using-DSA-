package model;

public class Order {
    private String product;
    private int quantity;
    private boolean urgent;

    public Order(String product, int quantity, boolean urgent) {
        this.product = product;
        this.quantity = quantity;
        this.urgent = urgent;
    }

    // --- GETTERS ARE MANDATORY FOR TABLEVIEW ---
    public String getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public boolean isUrgent() { return urgent; }
}