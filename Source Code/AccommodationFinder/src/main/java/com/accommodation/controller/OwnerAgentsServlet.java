package com.accommodation.controller;

import com.accommodation.service.AgentManagementService;
import com.accommodation.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/owner/manage-agents")
public class OwnerAgentsServlet extends HttpServlet {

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
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        int ownerId = (Integer) session.getAttribute("userId");

        try {

            List<Map<String, Object>> agents =
                    agentService.getAvailableAgents();

            List<Map<String, Object>> assignments =
                    agentService.getOwnerAssignments(ownerId);

            List<Map<String, Object>> properties =
                    getOwnerProperties(ownerId);

            request.setAttribute("agents", agents);
            request.setAttribute("assignments", assignments);
            request.setAttribute("properties", properties);

            request.getRequestDispatcher("/owner-agents.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load agent management information.", e);
        }
    }

    private List<Map<String, Object>> getOwnerProperties(int ownerId)
            throws SQLException {

        List<Map<String, Object>> properties = new ArrayList<>();

        String sql = "SELECT property_id, title, city, status " +
                "FROM properties WHERE owner_id = ? " +
                "ORDER BY created_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Map<String, Object> property = new LinkedHashMap<>();

                    property.put("propertyId",
                            rs.getInt("property_id"));

                    property.put("title",
                            rs.getString("title"));

                    property.put("city",
                            rs.getString("city"));

                    property.put("status",
                            rs.getString("status"));

                    properties.add(property);
                }
            }
        }

        return properties;
    }
}