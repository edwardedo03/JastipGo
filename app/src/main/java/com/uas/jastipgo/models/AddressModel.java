package com.uas.jastipgo.models;

public class AddressModel {
    private long addressId;
    private long buyerId;
    private String label;
    private String recipientName;
    private String address;
    private boolean isDefault;
    private String createdAt;

    public AddressModel(long addressId, long buyerId, String label, String recipientName,
                        String address, boolean isDefault, String createdAt) {
        this.addressId = addressId;
        this.buyerId = buyerId;
        this.label = label;
        this.recipientName = recipientName;
        this.address = address;
        this.isDefault = isDefault;
        this.createdAt = createdAt;
    }

    public long getAddressId() { return addressId; }
    public long getBuyerId() { return buyerId; }
    public String getLabel() { return label; }
    public String getRecipientName() { return recipientName; }
    public String getAddress() { return address; }
    public boolean isDefault() { return isDefault; }
    public String getCreatedAt() { return createdAt; }
    public void setAddressId(long addressId) { this.addressId = addressId; }
    public void setBuyerId(long buyerId) { this.buyerId = buyerId; }
    public void setLabel(String label) { this.label = label; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
    public void setAddress(String address) { this.address = address; }
    public void setDefault(boolean isDefault) { this.isDefault = isDefault; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
