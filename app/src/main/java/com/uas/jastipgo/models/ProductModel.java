package com.uas.jastipgo.models;

public class ProductModel {

    private long id;
    private long tripId;
    private String productName;
    private String description;
    private int price;
    private int stock;
    private String imagePath;
    private String status;

    public ProductModel(
            long id,
            long tripId,
            String productName,
            String description,
            int price,
            int stock,
            String imagePath,
            String status
    ) {
        this.id = id;
        this.tripId = tripId;
        this.productName = productName;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imagePath = imagePath;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public long getTripId() {
        return tripId;
    }

    public String getProductName() {
        return productName;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getStatus() {
        return status;
    }

    public void setId(long id) {
        this.id = id;
    }
}