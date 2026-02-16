package com.example.sahay.models;

public class HelperModel {
    private String name;
    private String specialty;
    private int image;

    public HelperModel(String name, String specialty, int image) {
        this.name = name;
        this.specialty = specialty;
        this.image = image;
    }

    public String getName() {
        return name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public int getImage() {
        return image;
    }
}
