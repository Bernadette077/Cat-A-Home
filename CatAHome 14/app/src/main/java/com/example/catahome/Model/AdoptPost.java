package com.example.catahome.Model;

import com.google.firebase.Timestamp;

public class AdoptPost {
    private String postId;
    private String catName;
    private String catLocation;
    private String catAge;
    private String catType;
    private String catBreed;
    private String catGender;
    private String catFerocious;
    private String catInjuries;
    private String catIllness;
    private String catDescription;
    private String imageUrl;
    private String profileImage;
    private String username;
    private Timestamp timestamp;
    private String userUid;
    private boolean isBook;
    private boolean isComplete;
    private boolean isBadged;
    private String posterProfileImage;
    private String posterUsername;

    public AdoptPost() {}

    public AdoptPost(String postId, String catName, String catLocation, String catAge, String catType, String catBreed, String catGender, String catFerocious, String catInjuries, String catIllness, String catDescription, String imageUrl, String profileImage, String username, Timestamp timestamp, String userUid, boolean isBook, boolean isComplete) {
        this.postId = postId;
        this.catName = catName;
        this.catLocation = catLocation;
        this.catAge = catAge;
        this.catType = catType;
        this.catBreed = catBreed;
        this.catGender = catGender;
        this.catFerocious = catFerocious;
        this.catInjuries = catInjuries;
        this.catIllness = catIllness;
        this.catDescription = catDescription;
        this.imageUrl = imageUrl;
        this.profileImage = profileImage;
        this.username = username;
        this.timestamp = timestamp;
        this.userUid = userUid;
        this.isBook = isBook;
        this.isComplete = isComplete;
    }

    public void setPosterUsername(String posterUsername) {
        this.posterUsername = posterUsername;
    }

    public String getPosterUsername() {
        return posterUsername;
    }

    public void setBadged(boolean badged) {
        isBadged = badged;
    }

    public boolean isBadged() {
        return isBadged;
    }

    public void setPosterProfileImage(String posterProfileImage) {
        this.posterProfileImage = posterProfileImage;
    }

    public String getPosterProfileImage() {
        return posterProfileImage;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getCatName() {
        return catName;
    }

    public void setCatName(String catName) {
        this.catName = catName;
    }

    public String getCatLocation() {
        return catLocation;
    }

    public void setCatLocation(String catLocation) {
        this.catLocation = catLocation;
    }

    public String getCatAge() {
        return catAge;
    }

    public void setCatAge(String catAge) {
        this.catAge = catAge;
    }

    public String getCatType() {
        return catType;
    }

    public void setCatType(String catType) {
        this.catType = catType;
    }

    public String getCatBreed() {
        return catBreed;
    }

    public void setCatBreed(String catBreed) {
        this.catBreed = catBreed;
    }

    public String getCatGender() {
        return catGender;
    }

    public void setCatGender(String catGender) {
        this.catGender = catGender;
    }

    public String getCatFerocious() {
        return catFerocious;
    }

    public void setCatFerocious(String catFerocious) {
        this.catFerocious = catFerocious;
    }

    public String getCatInjuries() {
        return catInjuries;
    }

    public void setCatInjuries(String catInjuries) {
        this.catInjuries = catInjuries;
    }

    public String getCatIllness() {
        return catIllness;
    }

    public void setCatIllness(String catIllness) {
        this.catIllness = catIllness;
    }

    public String getCatDescription() { return catDescription; }

    public void setCatDescription(String catDescription) {
        this.catDescription = catDescription;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String userUid) {
        this.userUid = userUid;
    }

    public boolean isBook() {
        return isBook;
    }

    public void setBook(boolean isBook) {
        this.isBook = isBook;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public void setComplete(boolean isComplete) {
        this.isComplete = isComplete;
    }
}