package com.example.sahay.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.ServerTimestamp;

public class Customer {

    private String name;
    private String phone;
    private String email;
    private String profileImage;
    private UserAddress address;
    private GeoPoint location;
    @ServerTimestamp
    private Timestamp createdAt;
    private boolean isActive;

    public Customer() {}

    public Customer(String name, String phone,
                    String email, String profileImage,
                    UserAddress address, GeoPoint location,
                    Timestamp createdAt, boolean isActive) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.profileImage = profileImage;
        this.address = address;
        this.location = location;
        this.createdAt = createdAt;
        this.isActive = isActive;
    }

    // getters & setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public UserAddress getAddress() {
        return address;
    }

    public void setAddress(UserAddress address) {
        this.address = address;
    }

    public GeoPoint getLocation() {
        return location;
    }

    public void setLocation(GeoPoint location) {
        this.location = location;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}
