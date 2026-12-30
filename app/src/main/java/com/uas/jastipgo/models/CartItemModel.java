package com.uas.jastipgo.models;

public class CartItemModel {
    private final long cartItemId;
    private final long cartId;
    private final long productId;
    private final String productName;
    private final String productDescription;
    private final int productPrice;
    private final String productImagePath;
    private final int quantity;
    private final int productStock;
    private final long tripId;
    private final String tripDestination;
    private final String tripCountry;
    private final String tripDeadline;
    private final long jastiperId;
    private final String jastiperName;

    public CartItemModel(long cartItemId, long cartId, long productId, String productName,
                         String productDescription, int productPrice, String productImagePath,
                         int quantity, int productStock, long tripId, String tripDestination,
                         String tripCountry, String tripDeadline, long jastiperId, String jastiperName) {
        this.cartItemId = cartItemId;
        this.cartId = cartId;
        this.productId = productId;
        this.productName = productName;
        this.productDescription = productDescription;
        this.productPrice = productPrice;
        this.productImagePath = productImagePath;
        this.quantity = quantity;
        this.productStock = productStock;
        this.tripId = tripId;
        this.tripDestination = tripDestination;
        this.tripCountry = tripCountry;
        this.tripDeadline = tripDeadline;
        this.jastiperId = jastiperId;
        this.jastiperName = jastiperName;
    }

    public long getCartItemId() { return cartItemId; }
    public long getCartId() { return cartId; }
    public long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getProductDescription() { return productDescription; }
    public int getProductPrice() { return productPrice; }
    public String getProductImagePath() { return productImagePath; }
    public int getQuantity() { return quantity; }
    public int getProductStock() { return productStock; }
    public long getTripId() { return tripId; }
    public String getTripDestination() { return tripDestination; }
    public String getTripCountry() { return tripCountry; }
    public String getTripDeadline() { return tripDeadline; }
    public long getJastiperId() { return jastiperId; }
    public String getJastiperName() { return jastiperName; }
    public long getSubtotal() { return (long) productPrice * quantity; }
}
