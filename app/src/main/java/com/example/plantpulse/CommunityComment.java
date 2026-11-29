package com.example.plantpulse;

public class CommunityComment {

    public String userName;
    public String initials;
    public String message;
    public String time;

    public CommunityComment() {
    }

    public CommunityComment(
            String userName,
            String initials,
            String message,
            String time) {

        this.userName = userName;
        this.initials = initials;
        this.message = message;
        this.time = time;
    }
}