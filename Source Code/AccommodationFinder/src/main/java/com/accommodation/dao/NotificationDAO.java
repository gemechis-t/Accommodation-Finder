package com.accommodation.dao;

import com.accommodation.model.Notification;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    // Save a new notification.
    public boolean saveNotification(Notification notification)
            throws SQLException {

        if (notification == null
                || notification.getUserId() <= 0
                || notification.getTitle() == null
                || notification.getTitle().trim().isEmpty()
                || notification.getMessage() == null
                || notification.getMessage().trim().isEmpty()
                || notification.getNotificationType() == null
                || notification.getNotificationType().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Invalid notification information."
            );
        }

        if (notification.getTitle().length() > 150
                || notification.getMessage().length() > 2000
                || notification.getNotificationType().length() > 50) {

            throw new IllegalArgumentException(
                    "Notification information exceeds the allowed length."
            );
        }

        if (notification.getRelatedId() != null
                && notification.getRelatedId() <= 0) {

            throw new IllegalArgumentException(
                    "Invalid related ID."
            );
        }

        String sql = """
                INSERT INTO notifications
                (user_id, title, message, notification_type, related_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getTitle().trim());
            ps.setString(3, notification.getMessage().trim());
            ps.setString(4, notification.getNotificationType().trim());

            if (notification.getRelatedId() != null) {
                ps.setInt(5, notification.getRelatedId());
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        notification.setNotificationId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }

    // Get notifications belonging to one user only.
    public List<Notification> getNotificationsByUserId(int userId)
            throws SQLException {

        validateUserId(userId);

        List<Notification> notifications = new ArrayList<>();

        String sql = """
                SELECT notification_id, user_id, title, message,
                       notification_type, related_id, is_read, created_at
                FROM notifications
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    notifications.add(mapNotification(rs));
                }
            }
        }

        return notifications;
    }

    // Count unread notifications.
    public int countUnreadNotifications(int userId)
            throws SQLException {

        validateUserId(userId);

        String sql = """
                SELECT COUNT(*)
                FROM notifications
                WHERE user_id = ? AND is_read = FALSE
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Mark one notification as read.
    public boolean markAsRead(int notificationId, int userId)
            throws SQLException {

        validateNotificationId(notificationId);
        validateUserId(userId);

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE notification_id = ? AND user_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    // Mark all notifications belonging to a user as read.
    public boolean markAllAsRead(int userId)
            throws SQLException {

        validateUserId(userId);

        String sql = """
                UPDATE notifications
                SET is_read = TRUE
                WHERE user_id = ? AND is_read = FALSE
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ps.executeUpdate();

            return true;
        }
    }

    // Delete one notification belonging to a user.
    public boolean deleteNotification(int notificationId, int userId)
            throws SQLException {

        validateNotificationId(notificationId);
        validateUserId(userId);

        String sql = """
                DELETE FROM notifications
                WHERE notification_id = ? AND user_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.setInt(2, userId);

            return ps.executeUpdate() > 0;
        }
    }

    private void validateUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    private void validateNotificationId(int notificationId) {

        if (notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID."
            );
        }
    }

    // Convert database record into Notification object.
    private Notification mapNotification(ResultSet rs)
            throws SQLException {

        Notification notification = new Notification();

        notification.setNotificationId(
                rs.getInt("notification_id")
        );

        notification.setUserId(
                rs.getInt("user_id")
        );

        notification.setTitle(
                rs.getString("title")
        );

        notification.setMessage(
                rs.getString("message")
        );

        notification.setNotificationType(
                rs.getString("notification_type")
        );

        int relatedId = rs.getInt("related_id");

        if (rs.wasNull()) {
            notification.setRelatedId(null);
        } else {
            notification.setRelatedId(relatedId);
        }

        notification.setRead(
                rs.getBoolean("is_read")
        );

        notification.setCreatedAt(
                rs.getTimestamp("created_at")
        );

        return notification;
    }
}