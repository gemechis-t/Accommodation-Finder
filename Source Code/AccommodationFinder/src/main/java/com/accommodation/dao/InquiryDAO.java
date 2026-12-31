package com.accommodation.dao;

import com.accommodation.model.Inquiry;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InquiryDAO {

    // Save a new inquiry
    public boolean createInquiry(Inquiry inquiry) throws SQLException {

        String sql = "INSERT INTO inquiries (user_id, property_id, message) " +
                "VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, inquiry.getUserId());
            statement.setInt(2, inquiry.getPropertyId());
            statement.setString(3, inquiry.getMessage());

            return statement.executeUpdate() > 0;
        }
    }

    // Get all inquiries sent by a seeker
    public List<Inquiry> getInquiriesBySeeker(int userId)
            throws SQLException {

        List<Inquiry> inquiries = new ArrayList<>();

        String sql = "SELECT i.*, p.title AS property_title, p.owner_id " +
                "FROM inquiries i " +
                "JOIN properties p ON i.property_id = p.property_id " +
                "WHERE i.user_id = ? " +
                "ORDER BY i.created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Inquiry inquiry = mapInquiry(resultSet);
                    inquiries.add(inquiry);
                }
            }
        }

        return inquiries;
    }

    // Get all inquiries received by a property owner
    public List<Inquiry> getInquiriesByOwner(int ownerId)
            throws SQLException {

        List<Inquiry> inquiries = new ArrayList<>();

        String sql = "SELECT i.*, p.title AS property_title, " +
                "p.owner_id, u.full_name AS seeker_name " +
                "FROM inquiries i " +
                "JOIN properties p ON i.property_id = p.property_id " +
                "JOIN users u ON i.user_id = u.user_id " +
                "WHERE p.owner_id = ? " +
                "ORDER BY i.created_at DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Inquiry inquiry = mapInquiry(resultSet);

                    inquiry.setSeekerName(
                            resultSet.getString("seeker_name"));

                    inquiries.add(inquiry);
                }
            }
        }

        return inquiries;
    }

    // Save an owner's reply to an inquiry
    public boolean replyToInquiry(int inquiryId, int ownerId, String reply)
            throws SQLException {

        String sql = "UPDATE inquiries i " +
                "JOIN properties p ON i.property_id = p.property_id " +
                "SET i.owner_reply = ?, " +
                "i.replied_at = CURRENT_TIMESTAMP " +
                "WHERE i.inquiry_id = ? " +
                "AND p.owner_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, reply);
            statement.setInt(2, inquiryId);
            statement.setInt(3, ownerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database records into Inquiry objects
    private Inquiry mapInquiry(ResultSet resultSet)
            throws SQLException {

        Inquiry inquiry = new Inquiry();

        inquiry.setInquiryId(resultSet.getInt("inquiry_id"));
        inquiry.setUserId(resultSet.getInt("user_id"));
        inquiry.setPropertyId(resultSet.getInt("property_id"));
        inquiry.setMessage(resultSet.getString("message"));
        inquiry.setCreatedAt(resultSet.getTimestamp("created_at"));

        inquiry.setPropertyTitle(
                resultSet.getString("property_title"));

        inquiry.setOwnerId(resultSet.getInt("owner_id"));

        // Map owner reply information
        inquiry.setOwnerReply(
                resultSet.getString("owner_reply"));

        inquiry.setRepliedAt(
                resultSet.getTimestamp("replied_at"));

        return inquiry;
    }
}