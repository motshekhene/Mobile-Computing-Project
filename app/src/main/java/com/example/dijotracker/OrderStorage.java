package com.example.dijotracker;

import java.util.ArrayList;
import java.util.List;

public class OrderStorage {
    private static final List<Order> orders = new ArrayList<>();

    public static void addOrder(Order order) {
        orders.add(order);
    }

    public static List<Order> getOrders() {
        return orders;
    }
}
