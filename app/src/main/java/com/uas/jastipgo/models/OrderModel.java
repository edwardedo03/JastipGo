package com.uas.jastipgo.models;

public class OrderModel {
    private final long orderId;
    private final long buyerId;
    private final String orderNumber;
    private final long totalAmount;
    private final long dpAmount;
    private final long remainingAmount;
    private final long verifiedAmount;
    private final String paymentStatus;
    private final String orderStatus;
    private final String createdAt;
    private final String paymentDeadline;

    public OrderModel(long orderId, long buyerId, String orderNumber, long totalAmount, long dpAmount,
                      long remainingAmount, long verifiedAmount, String paymentStatus, String orderStatus,
                      String createdAt, String paymentDeadline) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.orderNumber = orderNumber;
        this.totalAmount = totalAmount;
        this.dpAmount = dpAmount;
        this.remainingAmount = remainingAmount;
        this.verifiedAmount = verifiedAmount;
        this.paymentStatus = paymentStatus;
        this.orderStatus = orderStatus;
        this.createdAt = createdAt;
        this.paymentDeadline = paymentDeadline;
    }

    public long getOrderId() { return orderId; }
    public long getBuyerId() { return buyerId; }
    public String getOrderNumber() { return orderNumber; }
    public long getTotalAmount() { return totalAmount; }
    public long getDpAmount() { return dpAmount; }
    public long getRemainingAmount() { return remainingAmount; }
    public long getVerifiedAmount() { return verifiedAmount; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getOrderStatus() { return orderStatus; }
    public String getCreatedAt() { return createdAt; }
    public String getPaymentDeadline() { return paymentDeadline; }
}
