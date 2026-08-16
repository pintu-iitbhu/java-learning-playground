package com.rcpky.functionalProgramming.lambdaExpressions;

import java.util.List;

public class Order {
    private List<OrderItem> items;
    private String id;

    public Order(List<OrderItem> items, String id) {
        this.items = items;
        this.id = id;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getId() {
        return id;
    }
}
