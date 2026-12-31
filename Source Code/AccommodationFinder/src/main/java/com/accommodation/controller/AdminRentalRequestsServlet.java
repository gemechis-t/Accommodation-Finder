package com.accommodation.controller;

import com.accommodation.dao.AdminRentalDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/rental-requests")
public class AdminRentalRequestsServlet extends HttpServlet {

    private final AdminRentalDAO rentalDAO = new AdminRentalDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String search = request.getParameter("search");
        String status = request.getParameter("status");

        if (status == null || status.isEmpty()) {
            status = "ALL";
        }

        if (!status.equals("ALL") &&
                !status.equals("PENDING") &&
                !status.equals("ACCEPTED") &&
                !status.equals("REJECTED")) {

            status = "ALL";
        }

        try {

            List<Map<String, Object>> rentalRequests =
                    rentalDAO.getAllRentalRequests(search, status);

            request.setAttribute("rentalRequests", rentalRequests);
            request.setAttribute("search", search);
            request.setAttribute("selectedStatus", status);

            request.getRequestDispatcher(
                    "/admin-rental-requests.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load rental requests.",
                    e
            );
        }
    }
}