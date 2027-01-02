package com.uas.jastipgo.models;

public class PaymentModel {
    private final long paymentId, parentOrderId, amount;
    private final String type, method, proofPath, status, createdAt;
    public PaymentModel(long paymentId, long parentOrderId, long amount, String type, String method,
                        String proofPath, String status, String createdAt) {
        this.paymentId=paymentId; this.parentOrderId=parentOrderId; this.amount=amount; this.type=type;
        this.method=method; this.proofPath=proofPath; this.status=status; this.createdAt=createdAt;
    }
    public long getPaymentId(){return paymentId;} public long getParentOrderId(){return parentOrderId;}
    public long getAmount(){return amount;} public String getType(){return type;} public String getMethod(){return method;}
    public String getProofPath(){return proofPath;} public String getStatus(){return status;} public String getCreatedAt(){return createdAt;}
}
