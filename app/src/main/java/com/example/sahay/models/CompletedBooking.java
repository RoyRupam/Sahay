package com.example.sahay.models;

import com.google.firebase.Timestamp;

public class CompletedBooking {
    private String bookingId;
    private String serviceName;
    private String price;
    private String helperName;
    private String customerName;
    private Timestamp completionDate;
    private String helperImage;
    private String customerImage;

    public CompletedBooking() {
        // Required for Firestore
    }

    public CompletedBooking(String bookingId, String serviceName, String price, String helperName, String customerName, Timestamp completionDate, String helperImage, String customerImage) {
        this.bookingId = bookingId;
        this.serviceName = serviceName;
        this.price = price;
        this.helperName = helperName;
        this.customerName = customerName;
        this.completionDate = completionDate;
        this.helperImage = helperImage;
        this.customerImage = customerImage;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getPrice() {
        return price;
    }

    public String getHelperName() {
        return helperName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Timestamp getCompletionDate() {
        return completionDate;
    }

    public String getHelperImage() {
        return helperImage;
    }

    public String getCustomerImage() {
        return customerImage;
    }
}
