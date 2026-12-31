package com.accommodation.controller;

import com.accommodation.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() {
        userService = new UserService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);

        request.getRequestDispatcher("/register.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);
        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String phone = request.getParameter("phone");

        try {

            if (password == null || confirmPassword == null
                    || !password.equals(confirmPassword)) {

                showError(request, response,
                        "Passwords do not match.");
                return;
            }

            boolean registered = userService.registerUser(
                    fullName,
                    email,
                    password,
                    phone
            );

            if (registered) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/login.jsp?registered=true"
                );

            } else {

                showError(request, response,
                        "Registration failed. Please try again.");
            }

        } catch (IllegalArgumentException e) {

            showError(request, response, e.getMessage());

        } catch (SQLException e) {

            getServletContext().log(
                    "Database error during registration.", e);

            showError(request, response,
                    "A database error occurred. Please try again.");
        }
    }

    private void showError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);

        request.getRequestDispatcher("/register.jsp")
                .forward(request, response);
    }

    private void setSecurityHeaders(HttpServletResponse response) {

        response.setHeader("Cache-Control",
                "no-store, no-cache, must-revalidate");

        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
    }
}