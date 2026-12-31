package com.accommodation.controller;

import com.accommodation.model.Property;
import com.accommodation.model.Review;
import com.accommodation.service.PropertyService;
import com.accommodation.service.ReviewService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/seeker/property-details")
public class PropertyDetailsServlet extends HttpServlet {

    private PropertyService propertyService;
    private ReviewService reviewService;

    @Override
    public void init() {
        propertyService = new PropertyService();
        reviewService = new ReviewService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String role = (String) session.getAttribute("role");

        if (!"SEEKER".equals(role)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId"))
            );

            Property property =
                    propertyService.getAvailablePropertyById(propertyId);

            if (property == null) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/seeker/properties?notFound=true"
                );
                return;
            }

            List<Review> reviews =
                    reviewService.getReviewsByProperty(propertyId);

            double averageRating =
                    reviewService.getAverageRating(propertyId);

            int reviewCount =
                    reviewService.getReviewCount(propertyId);

            boolean hasReviewed =
                    reviewService.hasUserReviewed(userId, propertyId);

            request.setAttribute("property", property);
            request.setAttribute("reviews", reviews);
            request.setAttribute("averageRating", averageRating);
            request.setAttribute("reviewCount", reviewCount);
            request.setAttribute("hasReviewed", hasReviewed);

            String reviewMessage =
                    (String) session.getAttribute("reviewMessage");

            if (reviewMessage != null) {
                request.setAttribute("reviewMessage", reviewMessage);
                session.removeAttribute("reviewMessage");
            }

            request.getRequestDispatcher(
                    "/property-details.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties"
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load property details and reviews.", e
            );
        }
    }
}