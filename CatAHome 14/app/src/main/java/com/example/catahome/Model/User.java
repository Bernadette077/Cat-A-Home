package com.example.catahome.Model;

import java.util.Date;

public class User {
    private String email;
    private String username;
    private String bio;
    private String profileImageURL;
    private String userId;
    private boolean isBadged;
    private String fcmToken;
    //Bern's
    private String uid;
    private String role;
    private String password;
    private Date dateCreated; // Field to store the registration timestamp
    private String profileImage;

    public User() {
        // Empty constructor required for Firestore
    }

    public User(String email, String username, String profileImageURL, String uid, boolean isBadged) {
        this.email = email;
        this.username = username;
        this.userId = uid;
        this.profileImageURL = profileImageURL;
        this.isBadged = isBadged;
    }

    public User(String uid, String username, String email, String role, String password, Date dateCreated, String bio, String profileImage) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.role = role;
        this.password = password;
        this.dateCreated = dateCreated;
        this.bio = bio;
        this.profileImage = profileImage;
    }

    public String getUid() {
        return uid;
    }
    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public Date getDateCreated() {
        return dateCreated;
    }
    public void setDateCreated(Date dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getBio(){return bio;}
    public void setBio(String bio){this.bio=bio;}

    public String getProfileImage(){return profileImage;}
    public void setProfileImage(String profileImage){this.profileImage = profileImage;}

    public boolean isBadged() {
        return isBadged;
    }

    public void setBadged(boolean badged) {
        isBadged = badged;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getProfileImageURL() {
        return profileImageURL;
    }

    public void setProfileImageURL(String profileImageURL) {
        this.profileImageURL = profileImageURL;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFcmToken() {
        return fcmToken;
    }

    public void setFcmToken(String fcmToken) {
        this.fcmToken = fcmToken;
    }
}

