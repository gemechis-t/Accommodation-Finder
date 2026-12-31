package com.accommodation.controller;

import com.accommodation.model.Property;
import com.accommodation.service.PropertyService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/owner/my-properties")
public class MyPropertiesServlet extends HttpServlet {

    private PropertyService propertyService;

    @Override
    public void init() {
        propertyService = new PropertyService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check owner authentication
        if (session == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

            return;
        }

        try {

            // Get logged-in owner ID
            int ownerId = (Integer) session.getAttribute("userId");

            // Retrieve owner's properties
            List<Property> properties =
                    propertyService.getPropertiesByOwner(ownerId);

            // Send properties to JSP
            request.setAttribute("properties", properties);

            // Open My Properties page
            request.getRequestDispatcher("/my-properties.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Error retrieving owner properties", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to retrieve properties."
            );
        }
    }
}