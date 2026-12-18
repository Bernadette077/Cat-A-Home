package com.example.catahome.Model;

import com.google.firebase.Timestamp;
import java.util.List;

public class ChatRoom {
    String chatroomID;
    List<String> userIDs;
    Timestamp lastMessageTime;
    String lastMsgSenderID;
    String lastMessage;
    private String otherUserId;
    private String otherUserName;
    private String otherUserProfileImage;
    private boolean isBadged;

    public ChatRoom(){

    }

    public ChatRoom(String chatroomID, List<String> userIDs, Timestamp lastMessageTime, String lastMsgSenderID){
        this.chatroomID = chatroomID;
        this.userIDs = userIDs;
        this.lastMessageTime = lastMessageTime;
        this.lastMsgSenderID = lastMsgSenderID;

    }

    public boolean isBadged() {
        return isBadged;
    }

    public void setBadged(boolean badged) {
        isBadged = badged;
    }
    public String getOtherUserName() {
        return otherUserName;
    }

    public void setOtherUserName(String otherUserName) {
        this.otherUserName = otherUserName;
    }

    public String getOtherUserProfileImage() {
        return otherUserProfileImage;
    }

    public void setOtherUserProfileImage(String otherUserProfileImage) {
        this.otherUserProfileImage = otherUserProfileImage;
    }

    public String getOtherUserId() {
        return otherUserId;
    }

    public void setOtherUserId(String otherUserId) {
        this.otherUserId = otherUserId;
    }

    public String getMessageID() {
        return chatroomID;
    }

    public void setMessageID(String messageID) {
        this.chatroomID = messageID;
    }

    public List<String> getUserIDs() {
        return userIDs;
    }

    public void setUserIDs(List<String> userIDs) {
        this.userIDs = userIDs;
    }

    public Timestamp getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(Timestamp lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public String getLastMsgSenderID() {
        return lastMsgSenderID;
    }

    public void setLastMsgSenderID(String lastMsgSenderID) {
        this.lastMsgSenderID = lastMsgSenderID;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }
}
