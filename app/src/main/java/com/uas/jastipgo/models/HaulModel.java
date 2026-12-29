package com.uas.jastipgo.models;

public class HaulModel {
    private final String title;
    private final String description;
    private final String location;
    private final String itemCount;

    public HaulModel(String title, String description, String location, String itemCount) {
        this.title = title;
        this.description = description;
        this.location = location;
        this.itemCount = itemCount;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public String getItemCount() { return itemCount; }
}
