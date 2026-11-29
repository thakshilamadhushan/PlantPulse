package com.example.plantpulse;

public class Plant {

    private String name;
    private String category;
    private int image;
    private boolean lowCare;
    private boolean favorite;
    private String species;
    private String location;
    private String imageUri;
    private String deviceId;

    public Plant() {
    }

    public Plant(String name,
                 String category,
                 int image,
                 boolean lowCare) {

        this.name = name;
        this.category = category;
        this.image = image;
        this.lowCare = lowCare;
        this.favorite = false;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getImage() {
        return image;
    }

    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public boolean isLowCare() {
        return lowCare;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}

