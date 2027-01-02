package com.uas.jastipgo.models;

public class WishlistModel {
    private final long id;
    private final long buyerId;
    private final String title;
    private final String country;
    private final String currencyCode;
    private final String description;
    private final String imagePath;
    private final String status;
    private final String createdAt;
    private final int offerCount;
    private final String buyerName;

    public WishlistModel(long id, long buyerId, String title, String country, String currencyCode,
                         String description, String imagePath, String status, String createdAt,
                         int offerCount, String buyerName) {
        this.id = id;
        this.buyerId = buyerId;
        this.title = title;
        this.country = country;
        this.currencyCode = currencyCode;
        this.description = description;
        this.imagePath = imagePath;
        this.status = status;
        this.createdAt = createdAt;
        this.offerCount = offerCount;
        this.buyerName = buyerName;
    }

    public long getId() { return id; }
    public long getBuyerId() { return buyerId; }
    public String getTitle() { return title; }
    public String getProductName() { return title; }
    public String getCountry() { return country; }
    public String getCurrencyCode() { return currencyCode; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public int getOfferCount() { return offerCount; }
    public String getBuyerName() { return buyerName; }
}
