package com.accommodation.controller;

import com.accommodation.model.Notification;
import com.accommodation.service.NotificationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/notifications")
public class NotificationServlet extends HttpServlet {

    private NotificationService notificationService;

    @Override
    public void init() {
        notificationService = new NotificationService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);

        HttpSession session = request.getSession(false);

        if (!isAuthenticated(session)) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        try {

            List<Notification> notifications =
                    notificationService.getNotifications(userId);

            int unreadCount =
                    notificationService.getUnreadCount(userId);

            request.setAttribute("notifications", notifications);
            request.setAttribute("unreadCount", unreadCount);

            request.getRequestDispatcher("/notifications.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to load notifications.", e);

            throw new ServletException(
                    "Unable to load notifications.", e);
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);

        HttpSession session = request.getSession(false);

        if (!isAuthenticated(session)) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String action = request.getParameter("action");

        String result;

        try {

            if ("markRead".equals(action)) {

                int notificationId = Integer.parseInt(
                        request.getParameter("notificationId"));

                if (notificationId <= 0) {
                    result = "invalid";
                } else {

                    boolean success =
                            notificationService.markAsRead(
                                    notificationId,
                                    userId
                            );

                    result = success ? "success" : "failed";
                }

            } else if ("markAllRead".equals(action)) {

                notificationService.markAllAsRead(userId);

                result = "success";

            } else if ("delete".equals(action)) {

                int notificationId = Integer.parseInt(
                        request.getParameter("notificationId"));

                if (notificationId <= 0) {
                    result = "invalid";
                } else {

                    boolean success =
                            notificationService.deleteNotification(
                                    notificationId,
                                    userId
                            );

                    result = success ? "success" : "failed";
                }

            } else {

                result = "invalid";
            }

        } catch (IllegalArgumentException e) {

            result = "invalid";

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to process notification action.", e);

            throw new ServletException(
                    "Unable to process notification action.", e);
        }

        response.sendRedirect(
                request.getContextPath()
                        + "/notifications?result=" + result
        );
    }

    private boolean isAuthenticated(HttpSession session) {

        return session != null
                && session.getAttribute("userId") instanceof Integer
                && session.getAttribute("role") != null;
    }

    private void setSecurityHeaders(HttpServletResponse response) {

        response.setHeader("Cache-Control",
                "no-store, no-cache, must-revalidate");

        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
    }
}