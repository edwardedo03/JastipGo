package com.uas.jastipgo.models;

import java.util.List;

public class CartStoreModel {
    private final String name;
    private final String info;
    private final List<CartProductModel> products;
    private final String currencyCode;

    public CartStoreModel(String name, String info, List<CartProductModel> products) {
        this(name, info, products, "IDR");
    }

    public CartStoreModel(String name, String info, List<CartProductModel> products, String currencyCode) {
        this.name = name;
        this.info = info;
        this.products = products;
        this.currencyCode = currencyCode == null ? "IDR" : currencyCode;
    }

    public String getName() { return name; }
    public String getInfo() { return info; }
    public List<CartProductModel> getProducts() { return products; }
    public String getCurrencyCode() { return currencyCode; }
    public long getSubtotal() {
        long subtotal = 0;
        for (CartProductModel product : products) subtotal += product.getSubtotal();
        return subtotal;
    }
}
