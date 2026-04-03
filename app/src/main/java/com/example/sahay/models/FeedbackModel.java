package com.example.sahay.models;

import com.google.firebase.Timestamp;

public class FeedbackModel {
    private String feedbackId;
    private String bookingId;
    private String customerId;
    private float rating;
    private String message;
    private Timestamp createdAt;

    public FeedbackModel() {
        // Required for Firestore
    }

    public FeedbackModel(String feedbackId, String bookingId, String customerId, float rating, String message, Timestamp createdAt) {
        this.feedbackId = feedbackId;
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.rating = rating;
        this.message = message;
        this.createdAt = createdAt;
    }

    public String getFeedbackId() {
        return feedbackId;
    }

    public void setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
