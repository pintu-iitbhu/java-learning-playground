package com.rcpky.generics.models;

public class Order {
    private String id;
    private String userId;
    private String productId;
    private int quantity;
    private double price;
    private String status;

    Order(String id, String userId, String productId, int quantity, double price, String status) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
    }
}
