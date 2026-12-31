package com.accommodation.controller;

import com.accommodation.dao.PropertyDAO;
import com.accommodation.model.Property;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/properties")
public class AdminPropertiesServlet extends HttpServlet {

    private PropertyDAO propertyDAO;

    @Override
    public void init() {
        propertyDAO = new PropertyDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String search = request.getParameter("search");
        String city = request.getParameter("city");
        String status = request.getParameter("status");

        try {

            List<Property> properties =
                    propertyDAO.getAllPropertiesForAdmin(
                            search, city, status
                    );

            request.setAttribute("properties", properties);
            request.setAttribute("search", search);
            request.setAttribute("city", city);
            request.setAttribute("status", status);

            request.getRequestDispatcher("/admin-properties.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            getServletContext().log(
                    "Error loading admin properties", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load properties."
            );
        }
    }
}
