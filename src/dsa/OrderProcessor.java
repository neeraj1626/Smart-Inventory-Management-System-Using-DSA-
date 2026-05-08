package dsa;

import model.Order;
import java.util.Deque;
import java.util.LinkedList;

public class OrderProcessor {

    private final Deque<Order> orders = new LinkedList<>();

    public void addOrder(Order o) {
        if (o.isUrgent())
            orders.addFirst(o);
        else
            orders.addLast(o);
    }

    public Order processNext() {
        return orders.pollFirst();
    }

    public boolean hasOrders() {
        return !orders.isEmpty();
    }
}
