package com.example.sahay.models;

public class User {
    private String userId;
    private String name;
    private String phone;
    private String status;

    public User() {
        // Required for Firestore
    }

    public User(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public User(String userId, String name, String phone, String status) {
        this.userId = userId;
        this.name = name;
        this.phone = phone;
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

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

    public String getInitials() {
        if (name == null || name.isEmpty()) {
            return "";
        }
        String[] names = name.split("\\s+");
        if (names.length > 1) {
            return (names[0].substring(0, 1) + names[names.length - 1].substring(0, 1)).toUpperCase();
        } else if (names.length == 1 && names[0].length() > 1) {
            return names[0].substring(0, 2).toUpperCase();
        } else if (names.length == 1) {
            return names[0].substring(0, 1).toUpperCase();
        } else {
            return "";
        }
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
