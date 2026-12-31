package com.accommodation.service;

import com.accommodation.dao.NotificationDAO;
import com.accommodation.model.Notification;

import java.sql.SQLException;
import java.util.List;

public class NotificationService {

    private final NotificationDAO notificationDAO;

    public NotificationService() {
        notificationDAO = new NotificationDAO();
    }

    // 1. Create and save a notification
    public boolean sendNotification(
            int userId,
            String title,
            String message,
            String notificationType,
            Integer relatedId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification recipient.");
        }

        if (title == null || title.trim().isEmpty()
                || title.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Notification title is required and must not exceed 150 characters.");
        }

        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification message is required.");
        }

        if (notificationType == null
                || notificationType.trim().isEmpty()
                || notificationType.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Invalid notification type.");
        }

        if (relatedId != null && relatedId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid related record ID.");
        }

        Notification notification = new Notification(
                userId,
                title.trim(),
                message.trim(),
                notificationType.trim(),
                relatedId
        );

        return notificationDAO.saveNotification(notification);
    }

    // 2. Get all notifications for a user
    public List<Notification> getNotifications(int userId)
            throws SQLException {

        validateUserId(userId);

        return notificationDAO.getNotificationsByUserId(userId);
    }

    // 3. Get unread notification count
    public int getUnreadCount(int userId)
            throws SQLException {

        validateUserId(userId);

        return notificationDAO.countUnreadNotifications(userId);
    }

    // 4. Mark one notification as read
    public boolean markAsRead(int notificationId, int userId)
            throws SQLException {

        if (notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID.");
        }

        validateUserId(userId);

        return notificationDAO.markAsRead(
                notificationId, userId);
    }

    // 5. Mark all notifications as read
    public boolean markAllAsRead(int userId)
            throws SQLException {

        validateUserId(userId);

        return notificationDAO.markAllAsRead(userId);
    }

    // 6. Delete one notification
    public boolean deleteNotification(
            int notificationId, int userId)
            throws SQLException {

        if (notificationId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification ID.");
        }

        validateUserId(userId);

        return notificationDAO.deleteNotification(
                notificationId, userId);
    }

    // Validate user ID
    private void validateUserId(int userId) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID.");
        }
    }
}