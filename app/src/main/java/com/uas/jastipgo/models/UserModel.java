package com.uas.jastipgo.models;

public class UserModel {

    private long id;
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private String address;
    private String role;
    private String createdAt;

    public UserModel(long id, String fullName, String username, String email, String phone, String address, String role, String createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getRole() {
        return role;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setId(long id) {
        this.id = id;
    }
}
