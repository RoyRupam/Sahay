package com.example.sahay.models;

public class HelperModel {
    private String name;
    private String specialty;
    private float rating;
    private int image;

    public HelperModel(String name, String specialty, float rating, int image) {
        this.name = name;
        this.specialty = specialty;
        this.rating = rating;
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public float getRating() {
        return rating;
    }

    public int getImage() {
        return image;
    }
}
