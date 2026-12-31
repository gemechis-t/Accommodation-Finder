package com.accommodation.controller;

import com.accommodation.service.FavoriteService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seeker/remove-favorite")
public class RemoveFavoriteServlet extends HttpServlet {

    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId"))
            );

            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            if (userId <= 0 || propertyId <= 0) {
                throw new IllegalArgumentException("Invalid ID.");
            }

            boolean removed = favoriteService.removeFavorite(
                    userId,
                    propertyId
            );

            if (removed) {
                session.setAttribute(
                        "favoriteMessage",
                        "Property successfully removed from favorites."
                );
            } else {
                session.setAttribute(
                        "favoriteMessage",
                        "Property was not found in your favorites."
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/seeker/favorites"
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "favoriteMessage",
                    "Invalid property ID. Please try again."
            );

            response.sendRedirect(
                    request.getContextPath() + "/seeker/favorites"
            );

        } catch (SQLException e) {

            getServletContext().log("Error removing favorite property.", e);

            throw new ServletException(
                    "Unable to remove favorite property.", e
            );
        }
    }
}