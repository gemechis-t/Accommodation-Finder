package com.accommodation.dao;

import com.accommodation.model.Property;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {

    // Add a property to favorites.
    // INSERT IGNORE prevents duplicates when a unique constraint exists.
    public boolean addFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        String sql = """
                INSERT IGNORE INTO favorites (user_id, property_id)
                SELECT ?, property_id
                FROM properties
                WHERE property_id = ?
                AND status = 'AVAILABLE'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, propertyId);

            return statement.executeUpdate() > 0;
        }
    }

    // Get all favorite properties belonging to a user.
    public List<Property> getFavoritesByUser(int userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        List<Property> properties = new ArrayList<>();

        String sql = """
                SELECT p.*
                FROM favorites f
                JOIN properties p
                    ON f.property_id = p.property_id
                WHERE f.user_id = ?
                ORDER BY f.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Property property = new Property();

                    property.setPropertyId(
                            resultSet.getInt("property_id"));

                    property.setOwnerId(
                            resultSet.getInt("owner_id"));

                    property.setTitle(
                            resultSet.getString("title"));

                    property.setDescription(
                            resultSet.getString("description"));

                    property.setPropertyType(
                            resultSet.getString("property_type"));

                    property.setPrice(
                            resultSet.getBigDecimal("monthly_price"));

                    property.setLocation(
                            resultSet.getString("location"));

                    property.setCity(
                            resultSet.getString("city"));

                    property.setBedrooms(
                            resultSet.getInt("bedrooms"));

                    property.setBathrooms(
                            resultSet.getInt("bathrooms"));

                    property.setStatus(
                            resultSet.getString("status"));

                    property.setCreatedAt(
                            resultSet.getTimestamp("created_at"));

                    properties.add(property);
                }
            }
        }

        return properties;
    }

    // Remove a property from a user's favorites.
    public boolean removeFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        String sql = """
                DELETE FROM favorites
                WHERE user_id = ?
                AND property_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, propertyId);

            return statement.executeUpdate() > 0;
        }
    }

    // Check whether a property is already in a user's favorites.
    public boolean isFavorite(int userId, int propertyId)
            throws SQLException {

        validateIds(userId, propertyId);

        String sql = """
                SELECT favorite_id
                FROM favorites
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

    // Validate IDs.
    private void validateIds(int userId, int propertyId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }
    }
}