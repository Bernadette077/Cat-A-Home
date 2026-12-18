package com.example.catahome.Model;

public class AdoptCat {
    private String catName;
    private String imageUrl;
    private boolean isCancel;
    private boolean isComplete;
    private String postAuthorId;
    private String postAuthorUsername;
    private String postId;
    private String status;

    // Constructor
    public AdoptCat(String catName, String imageUrl, boolean isCancel, boolean isComplete, String postAuthorId,
                    String postAuthorUsername, String postId, String status) {
        this.catName = catName;
        this.imageUrl = imageUrl;
        this.isCancel = isCancel;
        this.isComplete = isComplete;
        this.postAuthorId = postAuthorId;
        this.postAuthorUsername = postAuthorUsername;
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

    public String getPostAuthorId() {
        return postAuthorId;
    }

    public String getPostAuthorUsername() {
        return postAuthorUsername;
    }

    public String getPostId() {
        return postId;
    }

    public String getStatus() {
        return status;
    }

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

    public void setPostAuthorId(String postAuthorId) {
        this.postAuthorId = postAuthorId;
    }

    public void setPostAuthorUsername(String postAuthorUsername) {
        this.postAuthorUsername = postAuthorUsername;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}