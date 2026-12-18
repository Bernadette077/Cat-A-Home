package com.example.catahome.Model;

public class PostedCat {
    private String catName;
    private String imageUrl;

    public void setCatName(String catName) {
        this.catName = catName;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public void setCancel(boolean cancel) {
        isCancel = cancel;
    }

    public void setComplete(boolean complete) {
        isComplete = complete;
    }

    public void setAdopterId(String adopterId) {
        this.adopterId = adopterId;
    }

    public void setAdopterUsername(String adopterUsername) {
        this.adopterUsername = adopterUsername;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    private boolean isCancel;
    private boolean isComplete;
    private String adopterId;
    private String adopterUsername;
    private String postId;
    private String status;

    // Constructor
    public PostedCat(String catName, String imageUrl, boolean isCancel, boolean isComplete,
                     String adopterId, String adopterUsername, String postId, String status) {
        this.catName = catName;
        this.imageUrl = imageUrl;
        this.isCancel = isCancel;
        this.isComplete = isComplete;
        this.adopterId = adopterId;
        this.adopterUsername = adopterUsername;
        this.postId = postId;
        this.status = status;
    }

    // Getters
    public String getCatName() {
        return catName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public boolean isCancel() {
        return isCancel;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public String getAdopterId() {
        return adopterId;
    }

    public String getAdopterUsername() {
        return adopterUsername;
    }

    public String getPostId() {
        return postId;
    }

    public String getStatus() {
        return status;
    }
}