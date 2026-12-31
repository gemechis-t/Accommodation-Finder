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

@WebServlet("/seeker/my-requests")
public class ViewSeekerRequestsServlet extends HttpServlet {

    private RentalRequestService rentalRequestService;

    @Override
    public void init() {
        rentalRequestService = new RentalRequestService();
    }

    // Display rental requests submitted by the seeker
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether the user is logged in
        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        // Only seekers can access this page
        String role = (String) session.getAttribute("role");

        if (!"SEEKER".equals(role)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            int seekerId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            // Retrieve the seeker's rental requests
            List<RentalRequest> requests =
                    rentalRequestService.getRequestsBySeeker(seekerId);

            // Send requests to the JSP page
            request.setAttribute("rentalRequests", requests);

            // Forward to the JSP page
            request.getRequestDispatcher(
                    "/my-requests.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve your rental requests.", e
            );
        }
    }
}