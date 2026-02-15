package com.example.sahay.models;

public class Booking {
    String title;
    String date;
    String time;
    String status;
    boolean expanded;

    public Booking(String title, String date, String time, String status) {
        this.title = title;
        this.date = date;
        this.time = time;
        this.status = status;
        this.expanded = false;
    }

    public String getTitle() {
        return title;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }
}
