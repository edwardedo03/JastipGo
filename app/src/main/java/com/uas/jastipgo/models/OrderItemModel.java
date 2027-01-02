package com.uas.jastipgo.models;

public class OrderItemModel {
    private final long itemId, subOrderId, productId, unitPrice, quantity, subtotal, originalUnitPrice, convertedUnitPrice;
    private final String productName;
    public OrderItemModel(long itemId, long subOrderId, long productId, String productName, long unitPrice,
                          long quantity, long subtotal, long originalUnitPrice, long convertedUnitPrice) {
        this.itemId=itemId; this.subOrderId=subOrderId; this.productId=productId; this.productName=productName;
        this.unitPrice=unitPrice; this.quantity=quantity; this.subtotal=subtotal;
        this.originalUnitPrice=originalUnitPrice; this.convertedUnitPrice=convertedUnitPrice;
    }
    public long getItemId(){return itemId;} public long getSubOrderId(){return subOrderId;}
    public long getProductId(){return productId;} public String getProductName(){return productName;}
    public long getUnitPrice(){return unitPrice;} public long getQuantity(){return quantity;}
    public long getSubtotal(){return subtotal;} public long getOriginalUnitPrice(){return originalUnitPrice;}
    public long getConvertedUnitPrice(){return convertedUnitPrice;}
}
