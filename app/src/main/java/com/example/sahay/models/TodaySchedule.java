package com.example.sahay.models;

public class TodaySchedule {
    private final String serviceTitle;
    private final String time;
    private final String location;
    private final String status;
    private final int serviceIcon;
    private boolean isExpanded;

    public TodaySchedule(String serviceTitle, String time, String location, String status, int serviceIcon, boolean isExpanded) {
        this.serviceTitle = serviceTitle;
        this.time = time;
        this.location = location;
        this.status = status;
        this.serviceIcon = serviceIcon;
        this.isExpanded = isExpanded;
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

    public String getStatus() {
        return status;
    }

    public int getServiceIcon() {
        return serviceIcon;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
