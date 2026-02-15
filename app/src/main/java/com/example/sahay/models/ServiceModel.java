package com.example.sahay.models;

public class ServiceModel {
    private String name;
    private int icon;

    public ServiceModel(String name, int icon) {
        this.name = name;
        this.icon = icon;
    }

    public String getName() {
        return name;
    }

    public int getIcon() {
        return icon;
    }
}
