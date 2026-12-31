package com.accommodation.controller;

import com.accommodation.model.RentalRequest;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/owner/update-rental-request")
public class UpdateRentalRequestServlet extends HttpServlet {

    private final RentalRequestService rentalRequestService =
            new RentalRequestService();

    private final NotificationService notificationService =
            new NotificationService();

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
                || !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        int ownerId = (Integer) session.getAttribute("userId");

        try {
            int requestId = parsePositiveId(
                    request.getParameter("requestId")
            );

            String status = request.getParameter("status");

            if (!"ACCEPTED".equals(status)
                    && !"REJECTED".equals(status)) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/rental-requests?error=invalidStatus"
                );
                return;
            }

            /*
             * Get the owner's requests before updating.
             * This lets us identify the pending requests that may be
             * automatically rejected when a request is accepted.
             */
            List<RentalRequest> ownerRequests =
                    rentalRequestService.getRequestsByOwner(ownerId);

            RentalRequest selectedRequest = null;
            List<RentalRequest> pendingRequests = new ArrayList<>();

            for (RentalRequest rentalRequest : ownerRequests) {

                if (rentalRequest.getRequestId() == requestId) {
                    selectedRequest = rentalRequest;
                }

                if ("PENDING".equals(rentalRequest.getStatus())) {
                    pendingRequests.add(rentalRequest);
                }
            }

            // Ensure the selected request belongs to this owner.
            if (selectedRequest == null
                    || !"PENDING".equals(selectedRequest.getStatus())) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/rental-requests?error=notUpdated"
                );
                return;
            }

            int selectedPropertyId = selectedRequest.getPropertyId();

            boolean updated =
                    rentalRequestService.updateRequestStatus(
                            requestId,
                            ownerId,
                            status
                    );

            if (!updated) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/rental-requests?error=notUpdated"
                );
                return;
            }

            /*
             * Notify the selected seeker.
             */
            if ("ACCEPTED".equals(status)) {

                sendRentalNotification(
                        selectedRequest,
                        "Rental Request Accepted",
                        "Congratulations! Your rental request for "
                                + selectedRequest.getPropertyTitle()
                                + " has been accepted by the owner."
                );

                /*
                 * Notify other seekers whose pending requests were
                 * automatically rejected for the same property.
                 */
                for (RentalRequest rentalRequest : pendingRequests) {

                    if (rentalRequest.getRequestId() == requestId) {
                        continue;
                    }

                    if (rentalRequest.getPropertyId() != selectedPropertyId) {
                        continue;
                    }

                    sendRentalNotification(
                            rentalRequest,
                            "Rental Request Rejected",
                            "Your rental request for "
                                    + rentalRequest.getPropertyTitle()
                                    + " was rejected because another request "
                                    + "for this property was accepted."
                    );
                }

            } else {

                sendRentalNotification(
                        selectedRequest,
                        "Rental Request Rejected",
                        "Your rental request for "
                                + selectedRequest.getPropertyTitle()
                                + " has been rejected by the owner."
                );
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/owner/rental-requests?updated=true"
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/owner/rental-requests?error=invalidInput"
            );

        } catch (SQLException e) {

            log("Unable to update rental request status", e);

            throw new ServletException(
                    "Unable to update rental request status.", e
            );
        }
    }

    private int parsePositiveId(String value) {

        if (value == null) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        int id = Integer.parseInt(value);

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        return id;
    }

    private void sendRentalNotification(
            RentalRequest rentalRequest,
            String title,
            String message
    ) {

        try {
            notificationService.sendNotification(
                    rentalRequest.getSeekerId(),
                    title,
                    message,
                    "RENTAL_STATUS",
                    rentalRequest.getPropertyId()
            );

        } catch (SQLException | RuntimeException notificationError) {

            getServletContext().log(
                    "Rental request status was updated, but notification "
                            + "could not be sent to seeker ID: "
                            + rentalRequest.getSeekerId(),
                    notificationError
            );
        }
    }

    private void setSecurityHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Content-Type-Options", "nosniff");
    }
}