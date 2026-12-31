package com.accommodation.controller;

import com.accommodation.dao.UserDAO;
import com.accommodation.service.NotificationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/update-user-status")
public class AdminUpdateUserStatusServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    private final NotificationService notificationService =
            new NotificationService();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String contextPath = request.getContextPath();

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Integer)
                || !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int currentAdminId =
                (Integer) session.getAttribute("userId");

        int userId;

        try {

            userId = Integer.parseInt(
                    request.getParameter("userId"));

        } catch (NumberFormatException e) {

            redirect(response, contextPath, "invalid");
            return;
        }

        String status = request.getParameter("status");

        if (userId <= 0
                || status == null
                || (!"ACTIVE".equals(status)
                && !"INACTIVE".equals(status))) {

            redirect(response, contextPath, "invalid");
            return;
        }

        // Prevent administrators from deactivating themselves.
        if (userId == currentAdminId) {

            redirect(response, contextPath, "self");
            return;
        }

        try {

            boolean updated = userDAO.updateAccountStatus(
                    userId,
                    status
            );

            if (updated) {

                try {

                    if ("ACTIVE".equals(status)) {

                        notificationService.sendNotification(
                                userId,
                                "Account Activated",
                                "Your Accommodation Finder account has been activated. You can now log in and use the platform.",
                                "ACCOUNT_STATUS",
                                userId
                        );

                    } else {

                        notificationService.sendNotification(
                                userId,
                                "Account Deactivated",
                                "Your Accommodation Finder account has been deactivated by an administrator. Please contact the administrator if you believe this is a mistake.",
                                "ACCOUNT_STATUS",
                                userId
                        );
                    }

                } catch (Exception notificationError) {

                    getServletContext().log(
                            "Account status updated, but notification failed for user ID: "
                                    + userId,
                            notificationError
                    );
                }
            }

            redirect(
                    response,
                    contextPath,
                    updated ? "success" : "failed"
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Unable to update account status.",
                    e
            );

            throw new ServletException(
                    "Unable to update user account status.", e);
        }
    }

    private void redirect(
            HttpServletResponse response,
            String contextPath,
            String result)
            throws IOException {

        response.sendRedirect(
                contextPath + "/admin/users?result=" + result
        );
    }
}