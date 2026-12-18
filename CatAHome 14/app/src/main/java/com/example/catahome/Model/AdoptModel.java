package com.example.catahome.Model;

import java.util.Date;

public class AdoptModel {
    private String postId;
    private String catName;
    private String catDescription;
    private String catAge;
    private String catBreed;
    private String catGender;
    private String catIllness;
    private String catInjuries;      // Injuries the cat has
    private String catFerocious;     // Cat ferocious or not
    private String catLocation;      // Location of the cat
    private String catType;          // Type of the cat (e.g., stray, adopted)
    private String imageUrl;         // URL for the cat's image
    private String profileImageURL;  // Profile image URL (optional)
    private boolean isComplete;      // Whether the cat's information is complete
    private Date timestamp;          // Timestamp for when the cat post was created
    private String userUid;          // UID of the user who posted the cat
    private String username;

    //Empty constructor required for Firestore
    public AdoptModel() {}

    public AdoptModel(String postId, String catName, String catDescription,
                      String catAge, String catBreed, String catGender,
                      String catIllness, String catInjuries, String catFerocious,
                      String catLocation, String catType, String imageUrl,
                      String profileImageURL, boolean isComplete, Date timestamp,
                      String userUid, String username) {
        this.postId = postId;
        this.catName = catName;
        this.catDescription = catDescription;
        this.catAge = catAge;
        this.catBreed = catBreed;
        this.catGender = catGender;
        this.catIllness = catIllness;
        this.catInjuries = catInjuries;
        this.catFerocious = catFerocious;
        this.catLocation = catLocation;
        this.catType = catType;
        this.imageUrl = imageUrl;
        this.profileImageURL = profileImageURL;
        this.isComplete = isComplete;
        this.timestamp = timestamp;
        this.userUid = userUid;
        this.username = username;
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

    public String getCatDescription() {
        return catDescription;
    }

    public void setCatDescription(String catDescription) {
        this.catDescription = catDescription;
    }

    public String getCatAge() {
        return catAge;
    }

    public void setCatAge(String catAge) {
        this.catAge = catAge;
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

    public String getCatIllness() {
        return catIllness;
    }

    public void setCatIllness(String catIllness) {
        this.catIllness = catIllness;
    }

    public String getCatInjuries() {
        return catInjuries;
    }

    public void setCatInjuries(String catInjuries) {
        this.catInjuries = catInjuries;
    }

    public String getCatFerocious() {
        return catFerocious;
    }

    public void setCatFerocious(String catFerocious) {
        this.catFerocious = catFerocious;
    }

    public String getCatLocation() {
        return catLocation;
    }

    public void setCatLocation(String catLocation) {
        this.catLocation = catLocation;
    }

    public String getCatType() {
        return catType;
    }

    public void setCatType(String catType) {
        this.catType = catType;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getProfileImageURL() {
        return profileImageURL;
    }

    public void setProfileImageURL(String profileImageURL) {
        this.profileImageURL = profileImageURL;
    }

    public boolean isComplete() {
        return isComplete;
    }

    public void setComplete(boolean complete) {
        isComplete = complete;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String userUid) {
        this.userUid = userUid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}

