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

@WebServlet("/owner/rental-requests")
public class ViewOwnerRequestsServlet extends HttpServlet {

    private final RentalRequestService rentalRequestService =
            new RentalRequestService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether the user is logged in as an OWNER
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            // Get the owner's ID from the session
            int ownerId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            // Retrieve rental requests belonging to this owner
            List<RentalRequest> rentalRequests =
                    rentalRequestService.getRequestsByOwner(ownerId);

            // Send requests to the JSP page
            request.setAttribute("rentalRequests", rentalRequests);

            // Forward to the owner requests page
            request.getRequestDispatcher("/owner-requests.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve owner rental requests.", e
            );
        }
    }
}