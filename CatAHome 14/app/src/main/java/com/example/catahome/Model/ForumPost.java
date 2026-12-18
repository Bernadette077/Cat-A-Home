package com.example.catahome.Model;

import com.google.firebase.Timestamp;

public class ForumPost {
    private String uid, username, email, profileImageURL, postId, postTitle, postDescription, postImage, titleId;
    private int postLikes;
    Timestamp postTime;
    private boolean isBadged;
    public ForumPost() {}
    public ForumPost(String uid, String postTitle, String description, String username, Timestamp postTime, String titleId, int postLike) {
        this.uid = uid;
        this.postTitle = postTitle;
        this.postDescription = description;
        this.username = username;
        this.postTime = postTime;
        this.titleId = titleId;  // Set titleId in constructor
        this.postLikes = postLikes;
    }

    // Getter and setter for titleId

    public boolean isBadged() {
        return isBadged;
    }

    public void setBadged(boolean badged) {
        isBadged = badged;
    }
    public int getPostLikes() {
        return postLikes;
    }

    public void setPostLikes(int postLikes) {
        this.postLikes = postLikes;
    }
    public String getTitleId() {
        return titleId;
    }

    public void setTitleId(String titleId) {
        this.titleId = titleId;
    }


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProfileImageURL() {
        return profileImageURL;
    }

    public void setProfileImageURL(String profileImageURL) {
        this.profileImageURL = profileImageURL;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getPostTitle(){
        return postTitle;
    }

    public void setPostTitle(String postTitle) {
        this.postTitle = postTitle;
    }

    public String getPostDescription() {
        return postDescription;
    }

    public void setPostDescription(String postDescription) {
        this.postDescription = postDescription;
    }

    public String getPostImage() {
        return postImage;
    }

    public void setPostImage(String postImage) {
        this.postImage = postImage;
    }

    public Timestamp getPostTime() {
        return postTime;
    }

    public void setPostTime(Timestamp postTime) {
        this.postTime = postTime;
    }

}

