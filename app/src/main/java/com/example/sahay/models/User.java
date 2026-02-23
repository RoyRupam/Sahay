package com.example.sahay.models;

public class User {
    private String name;
    private String phone;

    public User(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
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
}
