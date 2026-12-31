package com.accommodation.service;

import com.accommodation.dao.FavoriteDAO;
import com.accommodation.model.Property;

import java.sql.SQLException;
import java.util.List;

public class FavoriteService {

    private final FavoriteDAO favoriteDAO = new FavoriteDAO();

    // Add a property to favorites
    public boolean addFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        return favoriteDAO.addFavorite(userId, propertyId);
    }

    // Get all favorites belonging to a user
    public List<Property> getFavoritesByUser(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return favoriteDAO.getFavoritesByUser(userId);
    }

    // Remove a property from favorites
    public boolean removeFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        return favoriteDAO.removeFavorite(userId, propertyId);
    }

    // Check whether a property is already saved
    public boolean isFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        return favoriteDAO.isFavorite(userId, propertyId);
    }

    // Validate user and property IDs
    private void validateIds(int userId, int propertyId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }
    }
}
