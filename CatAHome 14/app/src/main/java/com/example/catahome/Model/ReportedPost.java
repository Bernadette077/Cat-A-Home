package com.example.catahome.Model;

public class ReportedPost {
    private String postId;
    private String reason;
    private String userUid;

    public ReportedPost(String postId, String reason, String userUid) {
        this.postId = postId;
        this.reason = reason;
        this.userUid = userUid;
    }

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getUserUid() {
        return userUid;
    }

    public void setUserUid(String userUid) {
        this.userUid = userUid;
    }
}