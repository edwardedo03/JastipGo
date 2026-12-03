package com.uas.jastipgo;

public class OrderModel {
    private String orderId;
    private String jastiperName;
    private String city;
    private String itemName;
    private int itemCount;
    private long total;
    private long dp;
    private long remaining;
    private String courier;
    private String status;

    public OrderModel(String orderId, String jastiperName, String city, String itemName,
                      int itemCount, long total, long dp, long remaining,
                      String courier, String status) {
        this.orderId = orderId;
        this.jastiperName = jastiperName;
        this.city = city;
        this.itemName = itemName;
        this.itemCount = itemCount;
        this.total = total;
        this.dp = dp;
        this.remaining = remaining;
        this.courier = courier;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getJastiperName() {
        return jastiperName;
    }

    public String getCity() {
        return city;
    }

    public String getItemName() {
        return itemName;
    }

    public int getItemCount() {
        return itemCount;
    }

    public long getTotal() {
        return total;
    }

    public long getDp() {
        return dp;
    }

    public long getRemaining() {
        return remaining;
    }

    public String getCourier() {
        return courier;
    }

    public String getStatus() {
        return status;
    }
}
