package com.accommodation.controller;

import com.accommodation.service.RentalRequestService;
import com.accommodation.service.NotificationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seeker/create-rental-request")
public class CreateRentalRequestServlet extends HttpServlet {

    private RentalRequestService rentalRequestService;
    private NotificationService notificationService;

    @Override
    public void init() {
        rentalRequestService = new RentalRequestService();
        notificationService = new NotificationService();
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        setSecurityHeaders(response);

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Integer)
                || !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        int seekerId = (Integer) session.getAttribute("userId");

        try {
            int propertyId = parsePositiveId(
                    request.getParameter("propertyId")
            );

            String message = request.getParameter("message");

            if (message != null) {
                message = message.trim();

                if (message.length() > 2000) {
                    throw new IllegalArgumentException(
                            "Your message must not exceed 2000 characters."
                    );
                }
            }

            // Retrieve the owner of the property.
            int ownerId =
                    rentalRequestService.getPropertyOwnerId(propertyId);

            if (ownerId <= 0 || ownerId == seekerId) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/seeker/properties?requestError=true"
                );
                return;
            }

            boolean submitted =
                    rentalRequestService.createRequest(
                            propertyId,
                            seekerId,
                            message
                    );

            if (!submitted) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/seeker/properties?requestError=true"
                );
                return;
            }

            // Notification failure must not undo a successfully saved request.
            try {
                notificationService.sendNotification(
                        ownerId,
                        "New Rental Request",
                        "A seeker has submitted a rental request for your property (Property ID: "
                                + propertyId + ").",
                        "RENTAL_REQUEST",
                        propertyId
                );

            } catch (SQLException | RuntimeException notificationError) {
                getServletContext().log(
                        "Rental request was saved, but owner notification failed.",
                        notificationError
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/seeker/my-requests?submitted=true"
            );

        } catch (IllegalArgumentException e) {

            // NumberFormatException extends IllegalArgumentException.
            response.sendRedirect(
                    request.getContextPath()
                            + "/seeker/properties?requestError=true"
            );

        } catch (SQLException e) {

            log("Unable to create rental request", e);

            throw new ServletException(
                    "Unable to submit rental request.", e
            );
        }
    }

    private int parsePositiveId(String value) {

        if (value == null) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        int id = Integer.parseInt(value);

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return id;
    }

    private void setSecurityHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Content-Type-Options", "nosniff");
    }
}