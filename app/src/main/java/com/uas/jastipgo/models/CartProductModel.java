package com.uas.jastipgo.models;

public class CartProductModel {
    private final String name;
    private final String originalPrice;
    private final int price;
    private final int quantity;

    public CartProductModel(String name, String originalPrice, int price, int quantity) {
        this.name = name;
        this.originalPrice = originalPrice;
        this.price = price;
        this.quantity = quantity;
    }

    public String getName() { return name; }
    public String getOriginalPrice() { return originalPrice; }
    public int getPrice() { return price; }
    public int getQuantity() { return quantity; }
}
