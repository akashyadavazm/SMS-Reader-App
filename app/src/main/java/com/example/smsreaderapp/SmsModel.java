package com.example.smsreaderapp;

public class SmsModel {
    private final String sender;
    private final String message;
    private final String category;

    // Constructor updated to require a category
    public SmsModel(String sender, String message, String category) {
        this.sender = sender;
        this.message = message;
        this.category = category;
    }

    public String getSender() {
        return sender;
    }

    public String getMessage() {
        return message;
    }

    public String getCategory() {
        return category;
    }
}