package com.accommodation.model;

import java.sql.Timestamp;

public class Inquiry {

    // Existing inquiry fields
    private int inquiryId;
    private int userId;
    private int propertyId;
    private String message;
    private Timestamp createdAt;

    // Existing display fields
    private int ownerId;
    private String propertyTitle;
    private String seekerName;

    // NEW: Owner reply fields
    private String ownerReply;
    private Timestamp repliedAt;

    // Default constructor
    public Inquiry() {
    }

    // Constructor for creating a new inquiry
    public Inquiry(int userId, int propertyId, String message) {
        this.userId = userId;
        this.propertyId = propertyId;
        this.message = message;
    }

    // Inquiry ID
    public int getInquiryId() {
        return inquiryId;
    }

    public void setInquiryId(int inquiryId) {
        this.inquiryId = inquiryId;
    }

    // User ID
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    // Property ID
    public int getPropertyId() {
        return propertyId;
    }

    public void setPropertyId(int propertyId) {
        this.propertyId = propertyId;
    }

    // Inquiry message
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Creation date
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    // Owner ID
    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    // Property title
    public String getPropertyTitle() {
        return propertyTitle;
    }

    public void setPropertyTitle(String propertyTitle) {
        this.propertyTitle = propertyTitle;
    }

    // Seeker name
    public String getSeekerName() {
        return seekerName;
    }

    public void setSeekerName(String seekerName) {
        this.seekerName = seekerName;
    }

    // NEW: Owner reply
    public String getOwnerReply() {
        return ownerReply;
    }

    public void setOwnerReply(String ownerReply) {
        this.ownerReply = ownerReply;
    }

    // NEW: Reply date
    public Timestamp getRepliedAt() {
        return repliedAt;
    }

    public void setRepliedAt(Timestamp repliedAt) {
        this.repliedAt = repliedAt;
    }
}