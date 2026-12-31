package com.accommodation.service;

import com.accommodation.dao.ReviewDAO;
import com.accommodation.model.Review;

import java.sql.SQLException;
import java.util.List;

public class ReviewService {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    public boolean submitReview(int propertyId,
                                int userId,
                                int rating,
                                String reviewText) throws SQLException {

        if (propertyId <= 0 || userId <= 0) {
            throw new IllegalArgumentException("Invalid property or user.");
        }

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }

        if (reviewText == null || reviewText.trim().isEmpty()) {
            throw new IllegalArgumentException("Please write a review.");
        }

        if (reviewText.trim().length() > 2000) {
            throw new IllegalArgumentException("Review cannot exceed 2000 characters.");
        }

        if (reviewDAO.hasUserReviewed(userId, propertyId)) {
            throw new IllegalArgumentException(
                    "You have already reviewed this property.");
        }

        Review review = new Review(
                propertyId,
                userId,
                rating,
                reviewText.trim()
        );

        return reviewDAO.saveReview(review);
    }

    public List<Review> getReviewsByProperty(int propertyId)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return reviewDAO.getReviewsByProperty(propertyId);
    }

    public double getAverageRating(int propertyId)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return reviewDAO.getAverageRating(propertyId);
    }

    public int getReviewCount(int propertyId)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return reviewDAO.getReviewCount(propertyId);
    }

    public boolean hasUserReviewed(int userId, int propertyId)
            throws SQLException {

        if (userId <= 0 || propertyId <= 0) {
            throw new IllegalArgumentException("Invalid user or property ID.");
        }

        return reviewDAO.hasUserReviewed(userId, propertyId);
    }

    // Retrieve reviews for all properties belonging to an owner
    public List<Review> getReviewsByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        return reviewDAO.getReviewsByOwner(ownerId);
    }
}