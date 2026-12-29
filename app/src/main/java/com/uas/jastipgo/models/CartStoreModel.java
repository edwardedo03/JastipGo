package com.uas.jastipgo.models;

import java.util.List;

public class CartStoreModel {
    private final String name;
    private final String info;
    private final List<CartProductModel> products;

    public CartStoreModel(String name, String info, List<CartProductModel> products) {
        this.name = name;
        this.info = info;
        this.products = products;
    }

    public String getName() { return name; }
    public String getInfo() { return info; }
    public List<CartProductModel> getProducts() { return products; }
}
