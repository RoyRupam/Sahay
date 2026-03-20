package com.example.sahay.models;

import com.google.firebase.Timestamp;

public class ChatMessage {
    private String messageId;
    private String senderId;
    private String senderRole;
    private String message;
    private Timestamp createdAt;

    public ChatMessage() {
        // Required for Firestore
    }

    public ChatMessage(String messageId, String senderId, String senderRole, String message, Timestamp createdAt) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.senderRole = senderRole;
        this.message = message;
        this.createdAt = createdAt;
    }

    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderRole() { return senderRole; }
    public void setSenderRole(String senderRole) { this.senderRole = senderRole; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
