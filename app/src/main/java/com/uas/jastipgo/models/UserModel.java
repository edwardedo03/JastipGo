
package com.uas.jastipgo.models;

public class UserModel {

    private long id;
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private String address;
    private String role;

    public UserModel(
            long id,
            String fullName,
            String username,
            String email,
            String phone,
            String address,
            String role
    ) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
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

    public void setId(long id) {
        this.id = id;
    }
}
