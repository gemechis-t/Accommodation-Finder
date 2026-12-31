package com.accommodation.controller;

import com.accommodation.model.Review;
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

@WebServlet("/owner/property-reviews")
public class OwnerReviewsServlet extends HttpServlet {

    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {

            int ownerId = Integer.parseInt(
                    session.getAttribute("userId").toString());

            List<Review> reviews =
                    reviewService.getReviewsByOwner(ownerId);

            request.setAttribute("reviews", reviews);

            request.getRequestDispatcher("/owner-reviews.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");

        } catch (SQLException | IllegalArgumentException e) {

            throw new ServletException(
                    "Unable to retrieve property reviews.", e);
        }
    }
}