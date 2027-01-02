package com.uas.jastipgo.models;

public class NotificationModel {
    private final long id, referenceId;
    private final String title, message, type, createdAt, jastiperName, productName;
    private final boolean read;
    public NotificationModel(long id,long referenceId,String title,String message,String type,String createdAt,boolean read,String jastiperName,String productName){this.id=id;this.referenceId=referenceId;this.title=title;this.message=message;this.type=type;this.createdAt=createdAt;this.read=read;this.jastiperName=jastiperName;this.productName=productName;}
    public long getId(){return id;} public long getReferenceId(){return referenceId;} public String getTitle(){return title;} public String getMessage(){return message;} public String getType(){return type;} public String getCreatedAt(){return createdAt;} public boolean isRead(){return read;} public String getJastiperName(){return jastiperName;} public String getProductName(){return productName;}
}
