package com.accommodation.dao;

import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdminDashboardDAO {

    public Map<String, Integer> getDashboardStatistics()
            throws SQLException {

        Map<String, Integer> statistics = new LinkedHashMap<>();

        String sql =
                "SELECT " +

                        // User statistics
                        "(SELECT COUNT(*) FROM users) AS totalUsers, " +
                        "(SELECT COUNT(*) FROM users WHERE account_status = 'ACTIVE') AS activeUsers, " +
                        "(SELECT COUNT(*) FROM users WHERE account_status = 'INACTIVE') AS inactiveUsers, " +

                        // Property statistics
                        "(SELECT COUNT(*) FROM properties) AS totalProperties, " +
                        "(SELECT COUNT(*) FROM properties WHERE status = 'AVAILABLE') AS availableProperties, " +
                        "(SELECT COUNT(*) FROM properties WHERE status = 'RENTED') AS rentedProperties, " +
                        "(SELECT COUNT(*) FROM properties WHERE status = 'INACTIVE') AS inactiveProperties, " +

                        // Rental request statistics
                        "(SELECT COUNT(*) FROM rental_requests) AS totalRentalRequests, " +
                        "(SELECT COUNT(*) FROM rental_requests WHERE status = 'PENDING') AS pendingRequests, " +
                        "(SELECT COUNT(*) FROM rental_requests WHERE status = 'ACCEPTED') AS acceptedRequests, " +
                        "(SELECT COUNT(*) FROM rental_requests WHERE status = 'REJECTED') AS rejectedRequests, " +

                        // Report statistics
                        "(SELECT COUNT(*) FROM reports) AS totalReports, " +
                        "(SELECT COUNT(*) FROM reports WHERE status = 'PENDING') AS pendingReports";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                statistics.put("totalUsers",
                        resultSet.getInt("totalUsers"));

                statistics.put("activeUsers",
                        resultSet.getInt("activeUsers"));

                statistics.put("inactiveUsers",
                        resultSet.getInt("inactiveUsers"));

                statistics.put("totalProperties",
                        resultSet.getInt("totalProperties"));

                statistics.put("availableProperties",
                        resultSet.getInt("availableProperties"));

                statistics.put("rentedProperties",
                        resultSet.getInt("rentedProperties"));

                statistics.put("inactiveProperties",
                        resultSet.getInt("inactiveProperties"));

                statistics.put("totalRentalRequests",
                        resultSet.getInt("totalRentalRequests"));

                statistics.put("pendingRequests",
                        resultSet.getInt("pendingRequests"));

                statistics.put("acceptedRequests",
                        resultSet.getInt("acceptedRequests"));

                statistics.put("rejectedRequests",
                        resultSet.getInt("rejectedRequests"));

                statistics.put("totalReports",
                        resultSet.getInt("totalReports"));

                statistics.put("pendingReports",
                        resultSet.getInt("pendingReports"));
            }
        }

        return statistics;
    }
}