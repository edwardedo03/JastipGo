package com.uas.jastipgo.models;

public class CourierModel {
    private String name;
    private String estimation;
    private String price;

    public CourierModel(String name, String estimation, String price) {
        this.name = name;
        this.estimation = estimation;
        this.price = price;
    }

    public String getName() { return name; }
    public String getEstimation() { return estimation; }
    public String getPrice() { return price; }
}
