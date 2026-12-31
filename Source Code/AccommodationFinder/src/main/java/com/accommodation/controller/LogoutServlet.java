package com.accommodation.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        logoutUser(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        logoutUser(request, response);
    }

    private void logoutUser(HttpServletRequest request,
                            HttpServletResponse response)
            throws IOException {

        // Prevent browser caching after logout
        response.setHeader("Cache-Control",
                "no-cache, no-store, must-revalidate");

        response.setHeader("Pragma", "no-cache");

        response.setDateHeader("Expires", 0);

        // Retrieve existing session without creating a new one
        HttpSession session = request.getSession(false);

        // Completely invalidate the session
        if (session != null) {
            session.invalidate();
        }

        // Redirect to login page
        response.sendRedirect(
                request.getContextPath() + "/login.jsp?logout=true"
        );
    }
}