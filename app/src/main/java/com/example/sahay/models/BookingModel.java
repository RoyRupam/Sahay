package com.example.sahay.models;

import com.google.firebase.Timestamp;

public class BookingModel {
    private String bookingId;
    private String customerId;
    private String helperId;
    private String serviceId;
    private Timestamp startTime;
    private Timestamp endTime;
    private double duration;
    private String status;
    private double totalAmount;
    private boolean ratingGiven;
    private Timestamp createdAt;

    public BookingModel() {
        // Required for Firestore
    }

    public BookingModel(String bookingId, String customerId, String helperId, String serviceId, Timestamp startTime, Timestamp endTime, double duration, String status, double totalAmount, boolean ratingGiven, Timestamp createdAt) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.helperId = helperId;
        this.serviceId = serviceId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.duration = duration;
        this.status = status;
        this.totalAmount = totalAmount;
        this.ratingGiven = ratingGiven;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getHelperId() { return helperId; }
    public void setHelperId(String helperId) { this.helperId = helperId; }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public Timestamp getStartTime() { return startTime; }
    public void setStartTime(Timestamp startTime) { this.startTime = startTime; }

    public Timestamp getEndTime() { return endTime; }
    public void setEndTime(Timestamp endTime) { this.endTime = endTime; }

    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public boolean isRatingGiven() { return ratingGiven; }
    public void setRatingGiven(boolean ratingGiven) { this.ratingGiven = ratingGiven; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
