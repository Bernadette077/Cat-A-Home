package com.example.catahome.Model;
import com.google.firebase.Timestamp;

public class Report {
    private String postId, postTitle, postDescription, postImage, reason,
            reportedUid, reporterUid, status, reportId, forumId, collectionName;
    private Timestamp timestamp;

    // Default constructor required for Firestore
    public Report() {
    }

    public Report(String postId, String postTitle, String postDescription, String postImage,
                  String reason, String reportedUid, String reporterUid, String status, Timestamp timestamp) {
        this.postId = postId;
        this.postTitle = postTitle;
        this.postDescription = postDescription;
        this.postImage = postImage;
        this.reason = reason;
        this.status = status;
        this.reportedUid = reportedUid;
        this.reporterUid = reporterUid;
        this.timestamp = timestamp;
    }

    public String getPostId() {
        return postId;
    }

    public String getPostTitle() {
        return postTitle;
    }

    public String getPostDescription() {
        return postDescription;
    }

    public String getPostImage() {
        return postImage;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getReportedUid() {
        return reportedUid;
    }

    public String getReporterUid() {
        return reporterUid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public String getReportId() { return reportId; }

    public void setReportId(String reportId) { this.reportId = reportId; }

    public String getForumId() { return forumId; }

    public void setForumId(String forumId) { this.forumId = forumId; }

    public String getCollectionName() { return collectionName; }

    public void setCollectionName(String collectionName) { this.collectionName = collectionName; }
}


