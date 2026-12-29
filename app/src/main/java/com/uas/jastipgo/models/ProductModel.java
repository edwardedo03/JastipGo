package com.uas.jastipgo.models;

public class ProductModel {
    private String title;
    private String price;

    public ProductModel(String title, String price) {
        this.title = title;
        this.price = price;
    }

    public String getTitle() { return title; }
    public String getPrice() { return price; }
}
