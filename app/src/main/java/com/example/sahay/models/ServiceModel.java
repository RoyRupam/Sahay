package com.example.sahay.models;

import com.google.firebase.Timestamp;

public class ServiceModel {

    private String serviceId;
    private String name;
    private String description;
    private int price;
    private String image;          // Cloudinary secure_url
    private String imagePublicId;  // For delete/update
    private Timestamp createdAt;

    // Required empty constructor for Firestore
    public ServiceModel() {}

    public ServiceModel(String serviceId,
                        String name,
                        String description,
                        int price,
                        String image,
                        String imagePublicId,
                        Timestamp createdAt) {

        this.serviceId = serviceId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = image;
        this.imagePublicId = imagePublicId;
        this.createdAt = createdAt;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    public String getImage() {
        return image;
    }

    public String getImagePublicId() {
        return imagePublicId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }
}