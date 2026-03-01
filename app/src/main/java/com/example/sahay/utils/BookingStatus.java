package com.example.sahay.utils;

public enum BookingStatus {
    PENDING("pending"),
    CONFIRMED("confirmed"),
    ACTIVE("active"),
    COMPLETED("completed"),
    CANCELLED("cancelled"),
    COMPLETION_REQUESTED("completion_requested");

    private final String value;

    BookingStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
