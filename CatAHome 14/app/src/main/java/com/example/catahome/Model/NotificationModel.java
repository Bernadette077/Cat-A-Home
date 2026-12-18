package com.example.catahome.Model;

import com.google.firebase.Timestamp;

public class NotificationModel {
    private String title;
    private String body;
    private Timestamp timestamp;
    private String postId;
    private String commenterUid;
    private String recipientUid;
    private String profileImage;
    private boolean isBadged;


    // Empty constructor needed for Firestore
    public NotificationModel() {}

    // Constructor
    public NotificationModel(String title, String body, Timestamp timestamp, String postId, String commenterUid, String recipientUid) {
        this.title = title;
        this.body = body;
        this.timestamp = timestamp;
        this.postId = postId;
        this.commenterUid = commenterUid;
        this.recipientUid = recipientUid;
    }

    // Getters and Setters


    public boolean isBadged() {
        return isBadged;
    }

    public void setBadged(boolean badged) {
        isBadged = badged;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(String profileImage) {
        this.profileImage = profileImage;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    public String getPostId() { return postId; }
    public void setPostId(String postId) { this.postId = postId; }

    public String getCommenterUid() { return commenterUid; }
    public void setCommenterUid(String commenterUid) { this.commenterUid = commenterUid; }

    public String getRecipientUid() { return recipientUid; }
    public void setRecipientUid(String recipientUid) { this.recipientUid = recipientUid; }
}
