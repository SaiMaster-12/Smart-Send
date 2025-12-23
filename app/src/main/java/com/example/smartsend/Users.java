package com.example.smartsend;

public class Users {
    public String username;
    public String status;
    public String profilepic;
    public String mail;
    //private String username;
    public String password;
    public String userId;
    public String lastMessage;
    //private String status;

    // Default constructor
    public Users() {}

    // Constructor with confirmation password parameter (considered redundant here)
    public Users(String id, String namee, String emaill, String password, String cPassword, String imageuri, String status) {
        this.userId = id;
        this.username = namee;
        this.mail = emaill;
        this.password = password;
        this.profilepic = imageuri;
        this.status = status;
    }

    // Constructor without confirmation password parameter
    public Users(String id, String namee, String emaill, String password, String imageuri, String status) {
        this.userId = id;
        this.username = namee;
        this.mail = emaill;
        this.password = password;
        this.profilepic = imageuri;
        this.status = status;
    }

    // Getter and Setter methods
    public String getProfilepic() {
        return profilepic;
    }

    public void setProfilepic(String profilepic) {
        this.profilepic = profilepic;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
