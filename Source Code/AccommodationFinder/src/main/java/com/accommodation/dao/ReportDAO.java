package com.accommodation.dao;

import com.accommodation.model.Report;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // Submit a report for an available property.
    // Users cannot report their own properties.
    public boolean saveReport(int userId, int propertyId, String reason)
            throws SQLException {

        validateReport(userId, propertyId, reason);

        String sql = """
                INSERT INTO reports (user_id, property_id, reason)
                SELECT ?, property_id, ?
                FROM properties
                WHERE property_id = ?
                AND status = 'AVAILABLE'
                AND owner_id <> ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setString(2, reason.trim());
            statement.setInt(3, propertyId);
            statement.setInt(4, userId);

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve all reports for administrators.
    public List<Report> getAllReports() throws SQLException {

        List<Report> reports = new ArrayList<>();

        String sql = """
                SELECT r.report_id,
                       r.user_id,
                       r.property_id,
                       r.reason,
                       r.status,
                       r.created_at,
                       u.full_name,
                       p.title
                FROM reports r
                JOIN users u ON r.user_id = u.user_id
                JOIN properties p ON r.property_id = p.property_id
                ORDER BY r.created_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Report report = new Report();

                report.setReportId(
                        resultSet.getInt("report_id"));

                report.setUserId(
                        resultSet.getInt("user_id"));

                report.setPropertyId(
                        resultSet.getInt("property_id"));

                report.setReason(
                        resultSet.getString("reason"));

                report.setStatus(
                        resultSet.getString("status"));

                report.setCreatedAt(
                        resultSet.getTimestamp("created_at"));

                report.setUserName(
                        resultSet.getString("full_name"));

                report.setPropertyTitle(
                        resultSet.getString("title"));

                reports.add(report);
            }
        }

        return reports;
    }

    // Update report status.
    public boolean updateReportStatus(int reportId, String status)
            throws SQLException {

        if (reportId <= 0) {
            throw new IllegalArgumentException("Invalid report ID.");
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Report status cannot be empty.");
        }

        if (status.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "Invalid report status.");
        }

        String sql = """
                UPDATE reports
                SET status = ?
                WHERE report_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status.trim().toUpperCase());
            statement.setInt(2, reportId);

            return statement.executeUpdate() > 0;
        }
    }

    // Validate report information.
    private void validateReport(int userId, int propertyId, String reason) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        if (reason == null || reason.trim().length() < 10) {
            throw new IllegalArgumentException(
                    "Report reason must contain at least 10 characters.");
        }

        if (reason.trim().length() > 2000) {
            throw new IllegalArgumentException(
                    "Report reason cannot exceed 2000 characters.");
        }
    }
}