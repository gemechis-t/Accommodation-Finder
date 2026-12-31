package com.accommodation.dao;

import com.accommodation.model.Review;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    // Save a new property review.
    // The SQL checks that the property and user exist
    // and that the user has not already reviewed the property.
    public boolean saveReview(Review review) throws SQLException {

        validateReview(review);

        String sql = """
                INSERT INTO property_reviews
                    (property_id, user_id, rating, review_text)
                SELECT ?, ?, ?, ?
                FROM properties p
                JOIN users u ON u.user_id = ?
                WHERE p.property_id = ?
                AND NOT EXISTS (
                    SELECT 1
                    FROM property_reviews existing
                    WHERE existing.property_id = ?
                    AND existing.user_id = ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, review.getPropertyId());
            statement.setInt(2, review.getUserId());
            statement.setInt(3, review.getRating());
            statement.setString(4, review.getReviewText());

            statement.setInt(5, review.getUserId());
            statement.setInt(6, review.getPropertyId());

            statement.setInt(7, review.getPropertyId());
            statement.setInt(8, review.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve all reviews for a property.
    public List<Review> getReviewsByProperty(int propertyId)
            throws SQLException {

        validatePropertyId(propertyId);

        List<Review> reviews = new ArrayList<>();

        String sql = """
                SELECT r.*, u.full_name AS user_name
                FROM property_reviews r
                JOIN users u ON r.user_id = u.user_id
                WHERE r.property_id = ?
                ORDER BY r.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Review review = new Review();

                    review.setReviewId(
                            resultSet.getInt("review_id"));

                    review.setPropertyId(
                            resultSet.getInt("property_id"));

                    review.setUserId(
                            resultSet.getInt("user_id"));

                    review.setRating(
                            resultSet.getInt("rating"));

                    review.setReviewText(
                            resultSet.getString("review_text"));

                    review.setCreatedAt(
                            resultSet.getTimestamp("created_at"));

                    review.setUserName(
                            resultSet.getString("user_name"));

                    reviews.add(review);
                }
            }
        }

        return reviews;
    }

    // Calculate average property rating.
    public double getAverageRating(int propertyId)
            throws SQLException {

        validatePropertyId(propertyId);

        String sql = """
                SELECT AVG(rating) AS average_rating
                FROM property_reviews
                WHERE property_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getDouble("average_rating");
                }
            }
        }

        return 0.0;
    }

    // Count reviews for a property.
    public int getReviewCount(int propertyId)
            throws SQLException {

        validatePropertyId(propertyId);

        String sql = """
                SELECT COUNT(*) AS total
                FROM property_reviews
                WHERE property_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("total");
                }
            }
        }

        return 0;
    }

    // Check whether a user has already reviewed a property.
    public boolean hasUserReviewed(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        String sql = """
                SELECT 1
                FROM property_reviews
                WHERE user_id = ?
                AND property_id = ?
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, propertyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // Retrieve all reviews for properties belonging to an owner.
    public List<Review> getReviewsByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        List<Review> reviews = new ArrayList<>();

        String sql = """
                SELECT r.*,
                       u.full_name AS user_name,
                       p.title AS property_title
                FROM property_reviews r
                JOIN properties p
                    ON r.property_id = p.property_id
                JOIN users u
                    ON r.user_id = u.user_id
                WHERE p.owner_id = ?
                ORDER BY r.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Review review = new Review();

                    review.setReviewId(
                            resultSet.getInt("review_id"));

                    review.setPropertyId(
                            resultSet.getInt("property_id"));

                    review.setUserId(
                            resultSet.getInt("user_id"));

                    review.setRating(
                            resultSet.getInt("rating"));

                    review.setReviewText(
                            resultSet.getString("review_text"));

                    review.setCreatedAt(
                            resultSet.getTimestamp("created_at"));

                    review.setUserName(
                            resultSet.getString("user_name"));

                    review.setPropertyTitle(
                            resultSet.getString("property_title"));

                    reviews.add(review);
                }
            }
        }

        return reviews;
    }

    // Validate review information.
    private void validateReview(Review review) {

        if (review == null) {
            throw new IllegalArgumentException("Review cannot be empty.");
        }

        validateIds(review.getUserId(), review.getPropertyId());

        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5.");
        }

        if (review.getReviewText() == null
                || review.getReviewText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Review text cannot be empty.");
        }

        if (review.getReviewText().trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "Review cannot exceed 2000 characters.");
        }
    }

    private void validatePropertyId(int propertyId) {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }
    }

    private void validateIds(int userId, int propertyId) {

        if (userId <= 0 || propertyId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user or property ID.");
        }
    }
}