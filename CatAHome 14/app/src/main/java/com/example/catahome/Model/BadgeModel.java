package com.example.catahome.Model;

import com.google.firebase.firestore.IgnoreExtraProperties;
import java.io.Serializable;

@IgnoreExtraProperties
public class BadgeModel implements Serializable {
    private String uid;
    private String shelterName;
    private String picName;
    private String email;
    private String contactNo;
    private String websiteUrl;
    private String location;
    private String status;

    // No-argument constructor required for Firestore
    public BadgeModel() {

    }

    public BadgeModel(String uid, String shelterName, String picName, String email, String contactNo, String websiteUrl, String location) {
        this.uid = uid;
        this.shelterName = shelterName;
        this.picName = picName;
        this.email = email;
        this.contactNo = contactNo;
        this.websiteUrl = websiteUrl;
        this.location = location;
        this.status = "pending";
    }

    // Getters and setters
    public String getUid() {
        return uid;
    }
    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getShelterName() {
        return shelterName;
    }
    public void setShelterName(String shelterName) {
        this.shelterName = shelterName;
    }

    public String getPicName() {
        return picName;
    }
    public void setPicName(String picName) {
        this.picName = picName;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactNo() {
        return contactNo;
    }
    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }
    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

