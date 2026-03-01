package com.example.sahay.utils;

public enum UserStatus {

    ACTIVE("active"),
    BLOCKED("blocked"),
    DELETED("deleted"),
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected"),
    SUSPENDED("suspended");

    private final String value;

    UserStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}