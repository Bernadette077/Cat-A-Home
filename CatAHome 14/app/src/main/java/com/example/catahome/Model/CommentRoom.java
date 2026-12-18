package com.example.catahome.Model;

import com.google.firebase.Timestamp;

public class CommentRoom {
    private String commentId;
    private String commentText;
    private String username, uid;
    private String profileImageURL;
    private Timestamp timestamp;
    private boolean isBadged;


    public CommentRoom() {
        // Default constructor (required for Firestore)
    }

    // Getters and Setters
    public boolean isBadged() {
        return isBadged;
    }
    public void setBadged(boolean badged) {
        isBadged = badged;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUid() {
        return uid;
    }

    public String getCommentId() { return commentId; }
    public void setCommentId(String commentId) { this.commentId = commentId; }
    public String getCommentText() { return commentText; }
    public void setCommentText(String commentText) { this.commentText = commentText; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getProfileImageURL() { return profileImageURL; }
    public void setProfileImageURL(String profileImageURL) { this.profileImageURL = profileImageURL; }
    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

}
