package com.accommodation.service;

import com.accommodation.dao.RentalRequestDAO;
import com.accommodation.model.RentalRequest;

import java.sql.SQLException;
import java.util.List;

public class RentalRequestService {

    private final RentalRequestDAO rentalRequestDAO;

    public RentalRequestService() {
        this.rentalRequestDAO = new RentalRequestDAO();
    }
    // GET PROPERTY OWNER ID
    public int getPropertyOwnerId(int propertyId) throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid property ID."
            );
        }

        return rentalRequestDAO.getPropertyOwnerId(propertyId);
    }

    // Submit a rental request
    public boolean createRequest(int propertyId,
                                 int seekerId,
                                 String message)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid property ID."
            );
        }

        if (seekerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid seeker ID."
            );
        }

        if (message != null && message.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters."
            );
        }

        if (message != null) {
            message = message.trim();
        }

        return rentalRequestDAO.createRequest(
                propertyId,
                seekerId,
                message
        );
    }

    // Get all requests submitted by a seeker
    public List<RentalRequest> getRequestsBySeeker(int seekerId)
            throws SQLException {

        if (seekerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid seeker ID."
            );
        }

        return rentalRequestDAO.getRequestsBySeeker(seekerId);
    }

    // Get all requests received by an owner
    public List<RentalRequest> getRequestsByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid owner ID."
            );
        }

        return rentalRequestDAO.getRequestsByOwner(ownerId);
    }

    // Accept or reject a rental request
    public boolean updateRequestStatus(int requestId,
                                       int ownerId,
                                       String status)
            throws SQLException {

        if (requestId <= 0 || ownerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid request or owner ID."
            );
        }

        if (status == null ||
                (!status.equals("ACCEPTED") &&
                        !status.equals("REJECTED"))) {

            throw new IllegalArgumentException(
                    "Invalid rental request status."
            );
        }

        return rentalRequestDAO.updateRequestStatus(
                requestId,
                ownerId,
                status
        );
    }
}