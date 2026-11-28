package com.example.plantpulse;

public class Plant {

    private String name;
    private String category;
    private int image;
    private boolean lowCare;
    private boolean favorite;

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

