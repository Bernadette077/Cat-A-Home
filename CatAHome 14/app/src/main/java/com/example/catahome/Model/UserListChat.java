package com.example.catahome.Model;

import java.io.Serializable;

public class UserListChat implements Serializable {
    private String username;
    private String email;
    private String lastMessage;

    // Default Constructor (required for Firebase Firestore serialization)
    public UserListChat() {}

    // Parameterized Constructor
    public UserListChat(String username, String email, String lastMessage) {
        this.username = username;
        this.email = email;
        this.lastMessage = lastMessage;
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    // Setters (optional, useful for Firestore serialization)
    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }
}

