package com.accommodation.controller;

import com.accommodation.model.Property;
import com.accommodation.service.PropertyService;
import com.accommodation.service.ReviewService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/seeker/properties")
public class AvailablePropertiesServlet extends HttpServlet {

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
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String city = request.getParameter("city");
        String propertyType = request.getParameter("propertyType");
        String minPriceText = request.getParameter("minPrice");
        String maxPriceText = request.getParameter("maxPrice");
        String bedroomsText = request.getParameter("bedrooms");

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        Integer bedrooms = null;

        try {

            if (minPriceText != null && !minPriceText.trim().isEmpty()) {
                minPrice = new BigDecimal(minPriceText.trim());
            }

            if (maxPriceText != null && !maxPriceText.trim().isEmpty()) {
                maxPrice = new BigDecimal(maxPriceText.trim());
            }

            if (bedroomsText != null && !bedroomsText.trim().isEmpty()) {
                bedrooms = Integer.parseInt(bedroomsText.trim());
            }

            List<Property> properties;

            boolean hasFilters =
                    (city != null && !city.trim().isEmpty()) ||
                            (propertyType != null && !propertyType.trim().isEmpty()) ||
                            minPrice != null ||
                            maxPrice != null ||
                            bedrooms != null;

            if (hasFilters) {

                properties = propertyService.searchAvailableProperties(
                        city,
                        propertyType,
                        minPrice,
                        maxPrice,
                        bedrooms
                );

            } else {

                properties = propertyService.getAvailableProperties();
            }

            // Retrieve ratings and review counts for every property.
            Map<Integer, Double> averageRatings = new HashMap<>();
            Map<Integer, Integer> reviewCounts = new HashMap<>();

            for (Property property : properties) {

                int propertyId = property.getPropertyId();

                averageRatings.put(
                        propertyId,
                        reviewService.getAverageRating(propertyId)
                );

                reviewCounts.put(
                        propertyId,
                        reviewService.getReviewCount(propertyId)
                );
            }

            request.setAttribute("properties", properties);
            request.setAttribute("averageRatings", averageRatings);
            request.setAttribute("reviewCounts", reviewCounts);

        } catch (NumberFormatException e) {

            request.setAttribute(
                    "filterError",
                    "Please enter valid numbers for price and bedrooms."
            );

            try {
                request.setAttribute(
                        "properties",
                        propertyService.getAvailableProperties()
                );
            } catch (SQLException databaseError) {
                handleDatabaseError(databaseError, response);
                return;
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute("filterError", e.getMessage());

            try {
                request.setAttribute(
                        "properties",
                        propertyService.getAvailableProperties()
                );
            } catch (SQLException databaseError) {
                handleDatabaseError(databaseError, response);
                return;
            }

        } catch (SQLException e) {

            handleDatabaseError(e, response);
            return;
        }

        request.setAttribute("city", city);
        request.setAttribute("propertyType", propertyType);
        request.setAttribute("minPrice", minPriceText);
        request.setAttribute("maxPrice", maxPriceText);
        request.setAttribute("bedrooms", bedroomsText);

        request.getRequestDispatcher("/available-properties.jsp")
                .forward(request, response);
    }

    private void handleDatabaseError(
            SQLException e,
            HttpServletResponse response
    ) throws IOException {

        getServletContext().log(
                "Error retrieving available properties",
                e
        );

        response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to retrieve available properties."
        );
    }
}