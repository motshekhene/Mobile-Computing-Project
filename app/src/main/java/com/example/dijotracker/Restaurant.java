package com.example.dijotracker;

public class Restaurant {
    private String name;
    private String description;
    private float rating;
    private int imageResourceId;


    public Restaurant(String name, String description, float rating, int imageResourceId) {
        this.name = name;
        this.description = description;
        this.rating = rating;
        this.imageResourceId = imageResourceId;
    }


    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public float getRating() {
        return rating;
    }

    public int getImageResourceId() {
        return imageResourceId;
    }
}

