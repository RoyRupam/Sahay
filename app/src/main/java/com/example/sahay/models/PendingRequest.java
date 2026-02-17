package com.example.sahay.models;

public class PendingRequest {
    private final String serviceTitle;
    private final String time;
    private final String location;
    private final int serviceIcon;

    public PendingRequest(String serviceTitle, String time, String location, int serviceIcon) {
        this.serviceTitle = serviceTitle;
        this.time = time;
        this.location = location;
        this.serviceIcon = serviceIcon;
    }

    public String getServiceTitle() {
        return serviceTitle;
    }

    public String getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public int getServiceIcon() {
        return serviceIcon;
    }
}
