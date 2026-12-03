
package com.example.plantpulse;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

public class Plant {

    // Firebase document ID
    @DocumentId
    private String id;

    // Existing fields
    private String name;
    private String category;
    private int image;
    private boolean lowCare;
    private boolean favorite;
    private String species;
    private String location;
    private String imageUri;
    private String deviceId;
    private double waterLevel;
    private double soilMoisture;

    // Firebase fields
    private String userId;
    private Timestamp createdAt;

    // Required empty constructor for Firestore
    public Plant() {
    }

    // Existing constructor - preserve current functionality
    public Plant(String name,
                 String category,
                 int image,
                 boolean lowCare) {

        this.name = name;
        this.category = category;
        this.image = image;
        this.lowCare = lowCare;
        this.favorite = false;
        this.createdAt = Timestamp.now();
    }

    // Firebase constructor
    public Plant(String name,
                 String category,
                 String species,
                 String location,
                 String deviceId,
                 String imageUri,
                 String userId) {

        this.name = name;
        this.category = category;
        this.species = species;
        this.location = location;
        this.deviceId = deviceId;
        this.imageUri = imageUri;
        this.userId = userId;

        this.image = 0;
        this.lowCare = false;
        this.favorite = false;
        this.createdAt = Timestamp.now();
    }

    // Document ID
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    // Name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Category / Type
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    // Image resource
    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    // Species
    public String getSpecies() {
        return species;
    }

    public void setSpecies(String species) {
        this.species = species;
    }

    // Location
    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    // Image URI
    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    // Device ID
    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    // Care level
    public boolean isLowCare() {
        return lowCare;
    }

    public void setLowCare(boolean lowCare) {
        this.lowCare = lowCare;
    }

    // Favorite
    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public double getWaterLevel() {
        return waterLevel;
    }

    public void setWaterLevel(double waterLevel) {
        this.waterLevel = waterLevel;
    }

    public double getSoilMoisture() {
        return soilMoisture;
    }

    public void setSoilMoisture(double soilMoisture) {
        this.soilMoisture = soilMoisture;
    }

    // User ID
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    // Created date
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
