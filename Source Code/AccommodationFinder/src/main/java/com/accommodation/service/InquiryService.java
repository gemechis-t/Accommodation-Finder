package com.accommodation.service;

import com.accommodation.dao.InquiryDAO;
import com.accommodation.model.Inquiry;

import java.sql.SQLException;
import java.util.List;

public class InquiryService {

    private final InquiryDAO inquiryDAO;

    public InquiryService() {
        this.inquiryDAO = new InquiryDAO();
    }

    // Create a new inquiry
    public boolean createInquiry(int userId, int propertyId, String message)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Inquiry message is required.");
        }

        if (message.trim().length() > 5000) {
            throw new IllegalArgumentException(
                    "Inquiry message cannot exceed 5000 characters.");
        }

        Inquiry inquiry = new Inquiry(
                userId,
                propertyId,
                message.trim()
        );

        return inquiryDAO.createInquiry(inquiry);
    }

    // Get inquiries sent by a seeker
    public List<Inquiry> getInquiriesBySeeker(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return inquiryDAO.getInquiriesBySeeker(userId);
    }

    // Get inquiries received by an owner
    public List<Inquiry> getInquiriesByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        return inquiryDAO.getInquiriesByOwner(ownerId);
    }

    // NEW: Reply to a seeker's inquiry
    public boolean replyToInquiry(int inquiryId, int ownerId, String reply)
            throws SQLException {

        if (inquiryId <= 0) {
            throw new IllegalArgumentException("Invalid inquiry ID.");
        }

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        if (reply == null || reply.trim().isEmpty()) {
            throw new IllegalArgumentException("Reply message is required.");
        }

        if (reply.trim().length() > 5000) {
            throw new IllegalArgumentException(
                    "Reply cannot exceed 5000 characters.");
        }

        return inquiryDAO.replyToInquiry(
                inquiryId,
                ownerId,
                reply.trim()
        );
    }
}