package com.accommodation.controller;

import com.accommodation.service.ReviewService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seeker/submit-review")
public class SubmitReviewServlet extends HttpServlet {

    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int propertyId = -1;

        try {
            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId"))
            );

            propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            int rating = Integer.parseInt(
                    request.getParameter("rating")
            );

            String reviewText = request.getParameter("reviewText");

            if (userId <= 0 || propertyId <= 0) {
                throw new IllegalArgumentException(
                        "Invalid user or property ID."
                );
            }

            if (rating < 1 || rating > 5) {
                throw new IllegalArgumentException(
                        "Rating must be between 1 and 5."
                );
            }

            if (reviewText == null ||
                    reviewText.trim().isEmpty() ||
                    reviewText.trim().length() > 2000) {

                throw new IllegalArgumentException(
                        "Review must contain between 1 and 2000 characters."
                );
            }

            boolean saved = reviewService.submitReview(
                    propertyId,
                    userId,
                    rating,
                    reviewText.trim()
            );

            if (saved) {
                session.setAttribute(
                        "reviewMessage",
                        "Your review was submitted successfully!"
                );
            } else {
                session.setAttribute(
                        "reviewMessage",
                        "Your review could not be submitted. Please try again."
                );
            }

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "reviewMessage",
                    "Invalid property ID or rating."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "reviewMessage",
                    e.getMessage()
            );

        } catch (SQLException e) {

            getServletContext().log("Error submitting property review.", e);

            throw new ServletException(
                    "Database error while submitting review.", e
            );
        }

        if (propertyId > 0) {
            response.sendRedirect(
                    request.getContextPath()
                            + "/seeker/property-details?propertyId="
                            + propertyId
            );
        } else {
            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties"
            );
        }
    }
}