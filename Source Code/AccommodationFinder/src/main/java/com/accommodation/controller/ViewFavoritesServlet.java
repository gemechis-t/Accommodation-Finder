package com.accommodation.controller;

import com.accommodation.service.FavoriteService;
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

@WebServlet("/seeker/favorites")
public class ViewFavoritesServlet extends HttpServlet {

    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify that the user is a logged-in Seeker
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId")));

            List<Property> favorites =
                    favoriteService.getFavoritesByUser(userId);

            request.setAttribute("favorites", favorites);

            request.getRequestDispatcher(
                            "/favorites.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve favorite properties.", e);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID.");
        }
    }
}