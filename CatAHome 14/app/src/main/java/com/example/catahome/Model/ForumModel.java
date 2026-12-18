package com.example.catahome.Model;

import java.util.Date;

public class ForumModel {
    private String profileImageURL;   // Profile image URL (optional)
    private String username;
    private String userId;
    private Date timestamp;
    private String postTitle;
    private String postId;
    private String postCaption;
    private String postImage;

    public ForumModel(String profileImageURL, String username, String userId,
                      Date timestamp, String postTitle,
                      String postId, String postCaption, String postImage) {
        this.profileImageURL = profileImageURL;
        this.username = username;
        this.userId = userId;
        this.timestamp = timestamp;
        this.postTitle = postTitle;
        this.postId = postId;
        this.postCaption = postCaption;
        this.postImage = postImage;
    }

    public ForumModel(String profileImage, String posterUsername, String userId, String datePosted, String titlePost, String postId, String captionPost, String imagePost) {
    }

    public String getProfileImageURL() {
        return profileImageURL;
    }

    public void setProfileImageURL(String profileImageURL) {
        this.profileImageURL = profileImageURL;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getPostCaption() {
        return postCaption;
    }

    public void setPostCaption(String postCaption) {
        this.postCaption = postCaption;
    }

    public String getPostImage() {
        return postImage;
    }

    public void setPostImage(String postImage) {
        this.postImage = postImage;
    }
}
