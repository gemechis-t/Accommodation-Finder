package com.accommodation.controller;

import com.accommodation.service.AgentManagementService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/agent/dashboard")
public class AgentDashboardServlet extends HttpServlet {

    private AgentManagementService agentService;

    @Override
    public void init() {
        agentService = new AgentManagementService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"AGENT".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        int agentId = (Integer) session.getAttribute("userId");

        try {

            request.setAttribute(
                    "statistics",
                    agentService.getAgentStatistics(agentId));

            request.setAttribute(
                    "properties",
                    agentService.getAgentProperties(agentId));

            request.setAttribute(
                    "customers",
                    agentService.getAgentCustomers(agentId));

            request.setAttribute(
                    "rentalRequests",
                    agentService.getAgentRentalRequests(agentId));

            request.getRequestDispatcher("/agent-dashboard.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load agent dashboard.", e);
        }
    }
}