package com.uas.jastipgo.models;

public class BuyerRequestModel {
    private final String productName;
    private final String buyerName;
    private final String city;
    private final int cityImage;

    public BuyerRequestModel(String productName, String buyerName, String city, int cityImage) {
        this.productName = productName;
        this.buyerName = buyerName;
        this.city = city;
        this.cityImage = cityImage;
    }

    public String getProductName() { return productName; }
    public String getBuyerName() { return buyerName; }
    public String getCity() { return city; }
    public int getCityImage() { return cityImage; }
}
