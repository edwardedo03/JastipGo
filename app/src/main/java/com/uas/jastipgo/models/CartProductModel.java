package com.uas.jastipgo.models;

public class CartProductModel {
    private final long cartItemId;
    private final long productId;
    private final String name;
    private final String originalPrice;
    private final int price;
    private final int quantity;
    private final int stock;
    private final String description;
    private final String imagePath;
    private final String currencyCode;

    public CartProductModel(String name, String originalPrice, int price, int quantity) {
        this(-1, -1, name, originalPrice, null, price, quantity, Integer.MAX_VALUE);
    }

    public CartProductModel(long cartItemId, long productId, String name, String description,
                            String imagePath, int price, int quantity, int stock) {
        this(cartItemId, productId, name, description, imagePath, price, quantity, stock, "IDR");
    }

    public CartProductModel(long cartItemId, long productId, String name, String description,
                            String imagePath, int price, int quantity, int stock, String currencyCode) {
        this.cartItemId = cartItemId;
        this.productId = productId;
        this.name = name;
        this.description = description;
        this.originalPrice = description;
        this.imagePath = imagePath;
        this.currencyCode = currencyCode == null ? "IDR" : currencyCode;
        this.price = price;
        this.quantity = quantity;
        this.stock = stock;
    }

    public long getCartItemId() { return cartItemId; }
    public long getProductId() { return productId; }
    public String getName() { return name; }
    public String getOriginalPrice() { return originalPrice; }
    public int getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public int getStock() { return stock; }
    public String getDescription() { return description; }
    public String getImagePath() { return imagePath; }
    public String getCurrencyCode() { return currencyCode; }
    public long getSubtotal() { return (long) price * quantity; }
}
