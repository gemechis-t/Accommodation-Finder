package com.accommodation.controller;

import com.accommodation.model.RentalRequest;
import com.accommodation.service.RentalRequestService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/owner/rental-history")
public class OwnerRentalHistoryServlet extends HttpServlet {

    private final RentalRequestService rentalRequestService =
            new RentalRequestService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int ownerId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            List<RentalRequest> rentalRequests =
                    rentalRequestService.getRequestsByOwner(ownerId);

            request.setAttribute("rentalRequests", rentalRequests);

            request.getRequestDispatcher(
                    "/owner/rental-history.jsp"
            ).forward(request, response);

        } catch (SQLException | IllegalArgumentException e) {
            throw new ServletException(
                    "Unable to load owner rental history.", e
            );
        }
    }
}