package com.example.sahay.models;

public class CompletedBooking {
    private final String serviceName;
    private final String price;
    private final String helperName;
    private final String customerName;
    private final String dateTime;
    private final int helperImage;
    private final int customerImage;

    public CompletedBooking(String serviceName, String price, String helperName, String customerName, String dateTime, int helperImage, int customerImage) {
        this.serviceName = serviceName;
        this.price = price;
        this.helperName = helperName;
        this.customerName = customerName;
        this.dateTime = dateTime;
        this.helperImage = helperImage;
        this.customerImage = customerImage;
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

    public String getDateTime() {
        return dateTime;
    }

    public int getHelperImage() {
        return helperImage;
    }

    public int getCustomerImage() {
        return customerImage;
    }
}
