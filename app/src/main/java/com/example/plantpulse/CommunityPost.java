package com.example.plantpulse;

import java.util.ArrayList;
import java.util.List;

public class CommunityPost {

    public String userName;
    public String initials;
    public String time;
    public String description;

    public int image;
    public int likes;
    public int comments;

    public boolean liked = false;
    public boolean bookmarked = false;
    public boolean myPost;

    private String imageUri;

    public final List<CommunityComment> localComments =
            new ArrayList<>();

    public CommunityPost(
            String userName,
            String initials,
            String time,
            String description,
            int image,
            int likes,
            int comments,
            boolean myPost) {

        this.userName = userName;
        this.initials = initials;
        this.time = time;
        this.description = description;
        this.image = image;
        this.likes = likes;
        this.comments = comments;
        this.myPost = myPost;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }
}