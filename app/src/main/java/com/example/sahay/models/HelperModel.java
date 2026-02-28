package com.example.sahay.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.GeoPoint;

public class HelperModel {
    private String helperId;
    private String name;
    private String phone;
    private String email;
    private UserAddress address;
    private GeoPoint location;
    private String profileImage;
    private JobDetails jobDetails;
    private boolean availability;
    private String status;
    private Timestamp createdAt;

    public HelperModel() {
        // Required for Firestore
    }

    public HelperModel(String helperId, String name, String phone, String email, UserAddress address, GeoPoint location, String profileImage, JobDetails jobDetails, boolean availability, String status, Timestamp createdAt) {
        this.helperId = helperId;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.location = location;
        this.profileImage = profileImage;
        this.jobDetails = jobDetails;
        this.availability = availability;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getHelperId() { return helperId; }
    public void setHelperId(String helperId) { this.helperId = helperId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserAddress getAddress() { return address; }
    public void setAddress(UserAddress address) { this.address = address; }

    public GeoPoint getLocation() { return location; }

    public void setLocation(GeoPoint location) { this.location = location; }

    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }

    public JobDetails getJobDetails() { return jobDetails; }
    public void setJobDetails(JobDetails jobDetails) { this.jobDetails = jobDetails; }

    public boolean isAvailability() { return availability; }
    public void setAvailability(boolean availability) { this.availability = availability; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
