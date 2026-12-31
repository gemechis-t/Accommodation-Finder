package com.accommodation.controller;

import com.accommodation.model.User;
import com.accommodation.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserService userService;

    private static final int SESSION_TIMEOUT = 20 * 60;

    @Override
    public void init() {
        userService = new UserService();
    }

    // Display login page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        request.getRequestDispatcher("/login.jsp")
                .forward(request, response);
    }

    // Process login form
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Validate login input
        if (email == null || email.trim().isEmpty() ||
                password == null || password.isEmpty()) {

            request.setAttribute("error",
                    "Please enter both email and password.");

            request.getRequestDispatcher("/login.jsp")
                    .forward(request, response);

            return;
        }

        email = email.trim();

        try {

            User user = userService.authenticateUser(email, password);

            if (user != null) {

                // Create or retrieve session
                HttpSession session = request.getSession(true);

                // Prevent session fixation
                request.changeSessionId();

                // Configure session timeout
                session.setMaxInactiveInterval(SESSION_TIMEOUT);

                // Store authenticated user information
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("fullName", user.getFullName());
                session.setAttribute("email", user.getEmail());
                session.setAttribute("role", user.getRole());

                // Redirect according to user role
                switch (user.getRole()) {

                    case "SEEKER":

                        response.sendRedirect(
                                request.getContextPath() +
                                        "/seeker-dashboard.jsp");
                        break;

                    case "OWNER":

                        response.sendRedirect(
                                request.getContextPath() +
                                        "/owner-dashboard.jsp");
                        break;

                    case "AGENT":

                        response.sendRedirect(
                                request.getContextPath() +
                                        "/agent/dashboard");
                        break;

                    case "ADMIN":

                        response.sendRedirect(
                                request.getContextPath() +
                                        "/admin/dashboard");
                        break;

                    default:

                        session.invalidate();

                        response.sendRedirect(
                                request.getContextPath() +
                                        "/login.jsp?error=invalidrole");
                        break;
                }

            } else {

                request.setAttribute("error",
                        "Invalid email or password.");

                request.getRequestDispatcher("/login.jsp")
                        .forward(request, response);
            }

        } catch (SQLException e) {

            getServletContext().log("Login database error", e);

            request.setAttribute("error",
                    "A database error occurred. Please try again later.");

            request.getRequestDispatcher("/login.jsp")
                    .forward(request, response);
        }
    }
}