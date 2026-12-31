package com.accommodation.dao;

import com.accommodation.model.RentalRequest;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RentalRequestDAO {

    // 1. GET PROPERTY OWNER ID
    public int getPropertyOwnerId(int propertyId) throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        String sql = """
                SELECT owner_id
                FROM properties
                WHERE property_id = ?
                AND status = 'AVAILABLE'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, propertyId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("owner_id");
                }
            }
        }

        return -1;
    }

    // 2. CREATE RENTAL REQUEST SAFELY
    public boolean createRequest(
            int propertyId,
            int seekerId,
            String message
    ) throws SQLException {

        if (propertyId <= 0 || seekerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid property or seeker ID.");
        }

        if (message != null && message.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters.");
        }

        String selectPropertySql = """
                SELECT owner_id
                FROM properties
                WHERE property_id = ?
                AND status = 'AVAILABLE'
                FOR UPDATE
                """;

        String duplicateSql = """
                SELECT request_id
                FROM rental_requests
                WHERE property_id = ?
                AND seeker_id = ?
                AND status = 'PENDING'
                LIMIT 1
                """;

        String insertSql = """
                INSERT INTO rental_requests
                (property_id, seeker_id, owner_id, message)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            boolean originalAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);

                int ownerId;

                // Verify and lock the available property
                try (PreparedStatement statement =
                             connection.prepareStatement(selectPropertySql)) {

                    statement.setInt(1, propertyId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        ownerId = result.getInt("owner_id");
                    }
                }

                // Prevent an owner from requesting their own property
                if (ownerId == seekerId) {
                    connection.rollback();
                    return false;
                }

                // Prevent duplicate pending requests
                try (PreparedStatement statement =
                             connection.prepareStatement(duplicateSql)) {

                    statement.setInt(1, propertyId);
                    statement.setInt(2, seekerId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (result.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                // Insert the new rental request
                try (PreparedStatement statement =
                             connection.prepareStatement(insertSql)) {

                    statement.setInt(1, propertyId);
                    statement.setInt(2, seekerId);
                    statement.setInt(3, ownerId);
                    statement.setString(4, message);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    // 3. GET RENTAL REQUESTS BY SEEKER
    public List<RentalRequest> getRequestsBySeeker(int seekerId)
            throws SQLException {

        if (seekerId <= 0) {
            throw new IllegalArgumentException("Invalid seeker ID.");
        }

        List<RentalRequest> requests = new ArrayList<>();

        String sql = """
                SELECT rr.*,
                       p.title AS property_title,
                       p.property_type,
                       p.location,
                       p.city,
                       p.monthly_price,
                       p.bedrooms,
                       p.bathrooms,
                       u.full_name AS seeker_name,
                       u.email AS seeker_email,
                       u.phone AS seeker_phone
                FROM rental_requests rr
                LEFT JOIN properties p
                    ON rr.property_id = p.property_id
                LEFT JOIN users u
                    ON rr.seeker_id = u.user_id
                WHERE rr.seeker_id = ?
                ORDER BY rr.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, seekerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    requests.add(mapRequest(result));
                }
            }
        }

        return requests;
    }

    // 4. GET RENTAL REQUESTS BY OWNER
    public List<RentalRequest> getRequestsByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        List<RentalRequest> requests = new ArrayList<>();

        String sql = """
                SELECT rr.*,
                       p.title AS property_title,
                       p.property_type,
                       p.location,
                       p.city,
                       p.monthly_price,
                       p.bedrooms,
                       p.bathrooms,
                       u.full_name AS seeker_name,
                       u.email AS seeker_email,
                       u.phone AS seeker_phone
                FROM rental_requests rr
                LEFT JOIN properties p
                    ON rr.property_id = p.property_id
                LEFT JOIN users u
                    ON rr.seeker_id = u.user_id
                WHERE rr.owner_id = ?
                ORDER BY rr.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, ownerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    requests.add(mapRequest(result));
                }
            }
        }

        return requests;
    }

    // 5. ACCEPT OR REJECT RENTAL REQUEST
    public boolean updateRequestStatus(
            int requestId,
            int ownerId,
            String status
    ) throws SQLException {

        if (requestId <= 0 || ownerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid request or owner ID.");
        }

        if (!"ACCEPTED".equals(status) &&
                !"REJECTED".equals(status)) {
            throw new IllegalArgumentException(
                    "Invalid rental request status.");
        }

        // REJECT REQUEST
        if ("REJECTED".equals(status)) {

            String sql = """
                    UPDATE rental_requests
                    SET status = 'REJECTED'
                    WHERE request_id = ?
                    AND owner_id = ?
                    AND status = 'PENDING'
                    """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, requestId);
                statement.setInt(2, ownerId);

                return statement.executeUpdate() > 0;
            }
        }

        // ACCEPT REQUEST USING TRANSACTION
        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new SQLException("Database connection failed.");
            }

            boolean originalAutoCommit = connection.getAutoCommit();

            try {
                connection.setAutoCommit(false);

                int propertyId;

                // Find and lock the property
                String selectSql = """
                        SELECT rr.property_id
                        FROM rental_requests rr
                        JOIN properties p
                            ON rr.property_id = p.property_id
                        WHERE rr.request_id = ?
                        AND rr.owner_id = ?
                        AND rr.status = 'PENDING'
                        AND p.status = 'AVAILABLE'
                        FOR UPDATE
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(selectSql)) {

                    statement.setInt(1, requestId);
                    statement.setInt(2, ownerId);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        propertyId = result.getInt("property_id");
                    }
                }

                // Mark property as RENTED
                String propertySql = """
                        UPDATE properties
                        SET status = 'RENTED'
                        WHERE property_id = ?
                        AND owner_id = ?
                        AND status = 'AVAILABLE'
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(propertySql)) {

                    statement.setInt(1, propertyId);
                    statement.setInt(2, ownerId);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // Accept selected rental request
                String acceptSql = """
                        UPDATE rental_requests
                        SET status = 'ACCEPTED'
                        WHERE request_id = ?
                        AND owner_id = ?
                        AND status = 'PENDING'
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(acceptSql)) {

                    statement.setInt(1, requestId);
                    statement.setInt(2, ownerId);

                    if (statement.executeUpdate() == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // Reject all other pending requests
                String rejectOthersSql = """
                        UPDATE rental_requests
                        SET status = 'REJECTED'
                        WHERE property_id = ?
                        AND request_id <> ?
                        AND status = 'PENDING'
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(rejectOthersSql)) {

                    statement.setInt(1, propertyId);
                    statement.setInt(2, requestId);

                    statement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

    // 6. MAP DATABASE RESULT TO RENTAL REQUEST OBJECT
    private RentalRequest mapRequest(ResultSet result)
            throws SQLException {

        RentalRequest request = new RentalRequest();

        request.setRequestId(result.getInt("request_id"));
        request.setPropertyId(result.getInt("property_id"));
        request.setSeekerId(result.getInt("seeker_id"));
        request.setOwnerId(result.getInt("owner_id"));
        request.setMessage(result.getString("message"));
        request.setStatus(result.getString("status"));
        request.setCreatedAt(result.getTimestamp("created_at"));

        // Property details
        request.setPropertyTitle(result.getString("property_title"));
        request.setPropertyType(result.getString("property_type"));
        request.setLocation(result.getString("location"));
        request.setCity(result.getString("city"));
        request.setMonthlyPrice(result.getBigDecimal("monthly_price"));
        request.setBedrooms(result.getInt("bedrooms"));
        request.setBathrooms(result.getInt("bathrooms"));

        // Seeker details
        request.setSeekerName(result.getString("seeker_name"));
        request.setSeekerEmail(result.getString("seeker_email"));
        request.setSeekerPhone(result.getString("seeker_phone"));

        return request;
    }
}