package com.accommodation.controller;

import com.accommodation.service.SystemManagementService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

@WebServlet("/admin/system-management")
public class SystemManagementServlet extends HttpServlet {

    private SystemManagementService systemManagementService;

    @Override
    public void init() throws ServletException {
        systemManagementService = new SystemManagementService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Restrict access to administrators.
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            Map<String, String> systemInformation =
                    systemManagementService.getSystemInformation();

            request.setAttribute(
                    "systemInformation",
                    systemInformation
            );

            request.getRequestDispatcher(
                    "/system-management.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve system information.", e
            );
        }
    }
}