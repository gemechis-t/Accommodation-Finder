package com.accommodation.controller;

import com.accommodation.dao.UserDAO;
import com.accommodation.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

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
        String role = request.getParameter("role");
        String accountStatus = request.getParameter("status");

        if (role == null || role.isEmpty()) {
            role = "ALL";
        }

        if (accountStatus == null || accountStatus.isEmpty()) {
            accountStatus = "ALL";
        }

        try {

            List<User> users = userDAO.getAllUsersForAdmin(
                    search,
                    role,
                    accountStatus
            );

            request.setAttribute("users", users);
            request.setAttribute("search", search);
            request.setAttribute("selectedRole", role);
            request.setAttribute("selectedStatus", accountStatus);

            request.getRequestDispatcher("/admin-users.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load user management page.",
                    e
            );
        }
    }
}
