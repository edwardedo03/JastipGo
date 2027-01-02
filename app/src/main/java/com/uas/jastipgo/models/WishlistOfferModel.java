package com.uas.jastipgo.models;

public class WishlistOfferModel {
    private final long id;
    private final long wishlistId;
    private final long jastiperId;
    private final String jastiperName;
    private final long productPriceOriginal;
    private final String currencyCode;
    private final String exchangeRate;
    private final long productPriceIdr;
    private final long serviceFee;
    private final long offeredPrice;
    private final String imagePath;
    private final String message;
    private final String status;
    private final String createdAt;

    public WishlistOfferModel(long id, long wishlistId, long jastiperId, String jastiperName,
                              long productPriceOriginal, String currencyCode, String exchangeRate,
                              long productPriceIdr, long serviceFee, long offeredPrice,
                              String imagePath, String message, String status, String createdAt) {
        this.id = id;
        this.wishlistId = wishlistId;
        this.jastiperId = jastiperId;
        this.jastiperName = jastiperName;
        this.productPriceOriginal = productPriceOriginal;
        this.currencyCode = currencyCode;
        this.exchangeRate = exchangeRate;
        this.productPriceIdr = productPriceIdr;
        this.serviceFee = serviceFee;
        this.offeredPrice = offeredPrice;
        this.imagePath = imagePath;
        this.message = message;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public long getWishlistId() { return wishlistId; }
    public long getJastiperId() { return jastiperId; }
    public String getJastiperName() { return jastiperName; }
    public long getProductPriceOriginal() { return productPriceOriginal; }
    public String getCurrencyCode() { return currencyCode; }
    public String getExchangeRate() { return exchangeRate; }
    public long getProductPriceIdr() { return productPriceIdr; }
    public long getServiceFee() { return serviceFee; }
    public long getOfferedPrice() { return offeredPrice; }
    public String getImagePath() { return imagePath; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
