package com.accommodation.dao;

import com.accommodation.model.Property;
import com.accommodation.util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PropertyDAO {

    // 1. Save a new property
    public boolean saveProperty(Property property) throws SQLException {

        String sql = """
                INSERT INTO properties
                (owner_id, title, description, property_type,
                 location, city, monthly_price, bedrooms, bathrooms,
                 status, image_path)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Database connection failed.");
        }

        try (connection;
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, property.getOwnerId());
            statement.setString(2, property.getTitle());
            statement.setString(3, property.getDescription());
            statement.setString(4, property.getPropertyType());
            statement.setString(5, property.getLocation());
            statement.setString(6, property.getCity());
            statement.setBigDecimal(7, property.getPrice());
            statement.setInt(8, property.getBedrooms());
            statement.setInt(9, property.getBathrooms());
            statement.setString(10, property.getStatus());
            statement.setString(11, property.getImagePath());

            int rows = statement.executeUpdate();

            if (rows > 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        property.setPropertyId(keys.getInt(1));
                    }
                }
                return true;
            }

            return false;
        }
    }

    // 2. Get all properties belonging to one owner
    public List<Property> getPropertiesByOwner(int ownerId)
            throws SQLException {

        List<Property> properties = new ArrayList<>();

        String sql = """
                SELECT * FROM properties
                WHERE owner_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    properties.add(mapProperty(result));
                }
            }
        }

        return properties;
    }

    // 3. Get all available properties
    public List<Property> getAvailableProperties() throws SQLException {

        List<Property> properties = new ArrayList<>();

        String sql = """
                SELECT * FROM properties
                WHERE status = 'AVAILABLE'
                ORDER BY created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                properties.add(mapProperty(result));
            }
        }

        return properties;
    }

    // 4. Search and filter available properties
    public List<Property> searchAvailableProperties(
            String city,
            String propertyType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer bedrooms
    ) throws SQLException {

        List<Property> properties = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT * FROM properties
                WHERE status = 'AVAILABLE'
                """);

        List<Object> parameters = new ArrayList<>();

        if (city != null && !city.trim().isEmpty()) {
            sql.append(" AND city LIKE ?");
            parameters.add("%" + city.trim() + "%");
        }

        if (propertyType != null && !propertyType.trim().isEmpty()) {
            sql.append(" AND property_type = ?");
            parameters.add(propertyType.trim());
        }

        if (minPrice != null) {
            sql.append(" AND monthly_price >= ?");
            parameters.add(minPrice);
        }

        if (maxPrice != null) {
            sql.append(" AND monthly_price <= ?");
            parameters.add(maxPrice);
        }

        if (bedrooms != null) {
            sql.append(" AND bedrooms >= ?");
            parameters.add(bedrooms);
        }

        sql.append(" ORDER BY created_at DESC");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {

                Object value = parameters.get(i);

                if (value instanceof String) {
                    statement.setString(i + 1, (String) value);
                } else if (value instanceof BigDecimal) {
                    statement.setBigDecimal(i + 1, (BigDecimal) value);
                } else if (value instanceof Integer) {
                    statement.setInt(i + 1, (Integer) value);
                }
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    properties.add(mapProperty(result));
                }
            }
        }

        return properties;
    }

    // 5. Get one available property by its ID
    public Property getAvailablePropertyById(int propertyId)
            throws SQLException {

        String sql = """
                SELECT * FROM properties
                WHERE property_id = ?
                AND status = 'AVAILABLE'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapProperty(result);
                }
            }
        }

        return null;
    }

    // 6. Safely deactivate a property belonging to a specific owner
    public boolean deleteProperty(int propertyId, int ownerId)
            throws SQLException {

        String sql = """
                UPDATE properties
                SET status = 'INACTIVE'
                WHERE property_id = ?
                AND owner_id = ?
                AND status <> 'INACTIVE'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);
            statement.setInt(2, ownerId);

            return statement.executeUpdate() > 0;
        }
    }

    // 7. Update an existing property belonging to its owner
    public boolean updateProperty(Property property) throws SQLException {

        String sql = """
                UPDATE properties
                SET title = ?,
                    description = ?,
                    property_type = ?,
                    location = ?,
                    city = ?,
                    monthly_price = ?,
                    bedrooms = ?,
                    bathrooms = ?,
                    image_path = ?
                WHERE property_id = ?
                AND owner_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, property.getTitle());
            statement.setString(2, property.getDescription());
            statement.setString(3, property.getPropertyType());
            statement.setString(4, property.getLocation());
            statement.setString(5, property.getCity());
            statement.setBigDecimal(6, property.getPrice());
            statement.setInt(7, property.getBedrooms());
            statement.setInt(8, property.getBathrooms());
            statement.setString(9, property.getImagePath());
            statement.setInt(10, property.getPropertyId());
            statement.setInt(11, property.getOwnerId());

            return statement.executeUpdate() > 0;
        }
    }

    // 8. Update or remove a property's image
    public boolean updatePropertyImage(
            int propertyId,
            int ownerId,
            String imagePath
    ) throws SQLException {

        String sql = """
                UPDATE properties
                SET image_path = ?
                WHERE property_id = ?
                AND owner_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, imagePath);
            statement.setInt(2, propertyId);
            statement.setInt(3, ownerId);

            return statement.executeUpdate() > 0;
        }
    }

    // 9. ADMIN: Get all properties with optional search and filters
    public List<Property> getAllPropertiesForAdmin(
            String search,
            String city,
            String status
    ) throws SQLException {

        List<Property> properties = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT * FROM properties
                WHERE 1 = 1
                """);

        List<String> parameters = new ArrayList<>();

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            parameters.add("%" + search.trim() + "%");
        }

        if (city != null && !city.trim().isEmpty()) {
            sql.append(" AND city LIKE ?");
            parameters.add("%" + city.trim() + "%");
        }

        if (status != null &&
                List.of("AVAILABLE", "RENTED", "INACTIVE").contains(status)) {

            sql.append(" AND status = ?");
            parameters.add(status);
        }

        sql.append(" ORDER BY created_at DESC");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setString(i + 1, parameters.get(i));
            }

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    properties.add(mapProperty(result));
                }
            }
        }

        return properties;
    }

    // 10. ADMIN: Deactivate any property
    public boolean deactivatePropertyByAdmin(int propertyId)
            throws SQLException {

        String sql = """
                UPDATE properties
                SET status = 'INACTIVE'
                WHERE property_id = ?
                AND status <> 'INACTIVE'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            return statement.executeUpdate() > 0;
        }
    }

    // 11. Convert database result into Property object
    private Property mapProperty(ResultSet result) throws SQLException {

        Property property = new Property();

        property.setPropertyId(result.getInt("property_id"));
        property.setOwnerId(result.getInt("owner_id"));
        property.setTitle(result.getString("title"));
        property.setDescription(result.getString("description"));
        property.setPropertyType(result.getString("property_type"));
        property.setLocation(result.getString("location"));
        property.setCity(result.getString("city"));
        property.setPrice(result.getBigDecimal("monthly_price"));
        property.setBedrooms(result.getInt("bedrooms"));
        property.setBathrooms(result.getInt("bathrooms"));
        property.setStatus(result.getString("status"));
        property.setCreatedAt(result.getTimestamp("created_at"));
        property.setImagePath(result.getString("image_path"));

        return property;
    }
}