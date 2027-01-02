package com.uas.jastipgo.models;

public class SubOrderModel {
    private final long subOrderId, parentOrderId, tripId, jastiperId, wishlistId, wishlistOfferId, subtotal, serviceFee, shippingFee;
    private final long totalAmount, dpAmount, remainingAmount;
    private final long originalSubtotal, convertedSubtotal, serviceFeeBps;
    private final String orderNumber, shippingAddress, status, sourceType, currencyCode, createdAt, updatedAt, exchangeRate, exchangeRateDate;

    public SubOrderModel(long subOrderId, long parentOrderId, long tripId, long jastiperId, String sourceType,
                         long wishlistId, long wishlistOfferId, String orderNumber,
                         String shippingAddress, long subtotal, long serviceFee, long shippingFee, long totalAmount,
                         long dpAmount, long remainingAmount, String status, String currencyCode, String createdAt,
                         String updatedAt, String exchangeRate, String exchangeRateDate, long originalSubtotal,
                         long convertedSubtotal, long serviceFeeBps) {
        this.subOrderId = subOrderId; this.parentOrderId = parentOrderId; this.tripId = tripId;
        this.sourceType=sourceType;this.wishlistId=wishlistId;this.wishlistOfferId=wishlistOfferId;
        this.jastiperId = jastiperId; this.orderNumber = orderNumber; this.shippingAddress = shippingAddress;
        this.subtotal = subtotal; this.serviceFee = serviceFee; this.shippingFee = shippingFee;
        this.totalAmount = totalAmount; this.dpAmount = dpAmount; this.remainingAmount = remainingAmount;
        this.status = status; this.currencyCode = currencyCode; this.createdAt = createdAt;
        this.updatedAt=updatedAt; this.exchangeRate=exchangeRate; this.exchangeRateDate=exchangeRateDate;
        this.originalSubtotal=originalSubtotal; this.convertedSubtotal=convertedSubtotal; this.serviceFeeBps=serviceFeeBps;
    }
    public long getSubOrderId() { return subOrderId; }
    public long getParentOrderId() { return parentOrderId; }
    public long getTripId() { return tripId; }
    public String getSourceType() { return sourceType; }
    public long getWishlistId() { return wishlistId; }
    public long getWishlistOfferId() { return wishlistOfferId; }
    public long getJastiperId() { return jastiperId; }
    public String getOrderNumber() { return orderNumber; }
    public String getShippingAddress() { return shippingAddress; }
    public long getSubtotal() { return subtotal; }
    public long getServiceFee() { return serviceFee; }
    public long getShippingFee() { return shippingFee; }
    public long getTotalAmount() { return totalAmount; }
    public long getDpAmount() { return dpAmount; }
    public long getRemainingAmount() { return remainingAmount; }
    public String getStatus() { return status; }
    public String getCurrencyCode() { return currencyCode; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public String getExchangeRate() { return exchangeRate; }
    public String getExchangeRateDate() { return exchangeRateDate; }
    public long getOriginalSubtotal() { return originalSubtotal; }
    public long getConvertedSubtotal() { return convertedSubtotal; }
    public long getServiceFeeBps() { return serviceFeeBps; }
}
