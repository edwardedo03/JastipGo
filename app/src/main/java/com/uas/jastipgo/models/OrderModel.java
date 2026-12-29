package com.uas.jastipgo.models;

public class OrderModel {
    private String orderId;
    private String status;
    private String productTitle;
    private String destination;
    private String jastiper;
    private String itemCount;
    private String price;

    public OrderModel(String orderId, String status, String productTitle, String destination, String jastiper, String itemCount, String price) {
        this.orderId = orderId;
        this.status = status;
        this.productTitle = productTitle;
        this.destination = destination;
        this.jastiper = jastiper;
        this.itemCount = itemCount;
        this.price = price;
    }

    public String getOrderId() { return orderId; }
    public String getStatus() { return status; }
    public String getProductTitle() { return productTitle; }
    public String getDestination() { return destination; }
    public String getJastiper() { return jastiper; }
    public String getItemCount() { return itemCount; }
    public String getPrice() { return price; }
}
