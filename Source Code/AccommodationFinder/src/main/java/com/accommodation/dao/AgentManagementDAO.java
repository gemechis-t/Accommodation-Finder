package com.accommodation.dao;

import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AgentManagementDAO {

    // Validate database IDs.
    private void validateId(int id, String fieldName) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid " + fieldName + "."
            );
        }
    }

    // 1. Get all active agents.
    public List<Map<String, Object>> getAvailableAgents()
            throws SQLException {

        List<Map<String, Object>> agents = new ArrayList<>();

        String sql = "SELECT user_id, full_name, email, phone " +
                "FROM users " +
                "WHERE role = 'AGENT' AND account_status = 'ACTIVE' " +
                "ORDER BY full_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> agent = new LinkedHashMap<>();

                agent.put("agentId", rs.getInt("user_id"));
                agent.put("fullName", rs.getString("full_name"));
                agent.put("email", rs.getString("email"));
                agent.put("phone", rs.getString("phone"));

                agents.add(agent);
            }
        }

        return agents;
    }

    // 2. Get an owner's agent assignments.
    public List<Map<String, Object>> getOwnerAssignments(int ownerId)
            throws SQLException {

        validateId(ownerId, "owner ID");

        List<Map<String, Object>> assignments = new ArrayList<>();

        String sql = "SELECT apa.assignment_id, apa.property_id, " +
                "apa.agent_id, apa.status AS assignment_status, " +
                "apa.assigned_at, p.title, p.city, " +
                "p.status AS property_status, " +
                "u.full_name AS agent_name, u.email AS agent_email " +
                "FROM agent_property_assignments apa " +
                "JOIN properties p ON apa.property_id = p.property_id " +
                "JOIN users u ON apa.agent_id = u.user_id " +
                "WHERE apa.owner_id = ? " +
                "ORDER BY apa.assigned_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ownerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("assignmentId", rs.getInt("assignment_id"));
                    item.put("propertyId", rs.getInt("property_id"));
                    item.put("agentId", rs.getInt("agent_id"));
                    item.put("assignmentStatus",
                            rs.getString("assignment_status"));
                    item.put("assignedAt", rs.getTimestamp("assigned_at"));
                    item.put("propertyTitle", rs.getString("title"));
                    item.put("city", rs.getString("city"));
                    item.put("propertyStatus",
                            rs.getString("property_status"));
                    item.put("agentName", rs.getString("agent_name"));
                    item.put("agentEmail", rs.getString("agent_email"));

                    assignments.add(item);
                }
            }
        }

        return assignments;
    }

    // 3. Assign an active agent to an owner's property.
    public boolean assignAgent(int ownerId, int propertyId, int agentId)
            throws SQLException {

        validateId(ownerId, "owner ID");
        validateId(propertyId, "property ID");
        validateId(agentId, "agent ID");

        String sql = "INSERT INTO agent_property_assignments " +
                "(property_id, owner_id, agent_id, status) " +
                "SELECT p.property_id, p.owner_id, u.user_id, 'ACTIVE' " +
                "FROM properties p " +
                "JOIN users u ON u.user_id = ? " +
                "WHERE p.property_id = ? " +
                "AND p.owner_id = ? " +
                "AND u.role = 'AGENT' " +
                "AND u.account_status = 'ACTIVE' " +
                "ON DUPLICATE KEY UPDATE status = 'ACTIVE'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, agentId);
            ps.setInt(2, propertyId);
            ps.setInt(3, ownerId);

            return ps.executeUpdate() > 0;
        }
    }

    // 4. Deactivate an agent assignment.
    public boolean deactivateAssignment(int ownerId, int assignmentId)
            throws SQLException {

        validateId(ownerId, "owner ID");
        validateId(assignmentId, "assignment ID");

        String sql = "UPDATE agent_property_assignments " +
                "SET status = 'INACTIVE' " +
                "WHERE assignment_id = ? " +
                "AND owner_id = ? " +
                "AND status = 'ACTIVE'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, assignmentId);
            ps.setInt(2, ownerId);

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Get agent dashboard statistics.
    public Map<String, Integer> getAgentStatistics(int agentId)
            throws SQLException {

        validateId(agentId, "agent ID");

        Map<String, Integer> stats = new LinkedHashMap<>();

        String sql =
                "SELECT " +
                        "(SELECT COUNT(*) FROM agent_property_assignments " +
                        "WHERE agent_id = ? AND status = 'ACTIVE') AS totalProperties, " +

                        "(SELECT COUNT(DISTINCT rr.seeker_id) " +
                        "FROM rental_requests rr " +
                        "JOIN agent_property_assignments apa " +
                        "ON rr.property_id = apa.property_id " +
                        "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE') AS totalCustomers, " +

                        "(SELECT COUNT(*) FROM rental_requests rr " +
                        "JOIN agent_property_assignments apa " +
                        "ON rr.property_id = apa.property_id " +
                        "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE') AS totalRequests, " +

                        "(SELECT COUNT(*) FROM rental_requests rr " +
                        "JOIN agent_property_assignments apa " +
                        "ON rr.property_id = apa.property_id " +
                        "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE' " +
                        "AND rr.status = 'PENDING') AS pendingRequests";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= 4; i++) {
                ps.setInt(i, agentId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalProperties",
                            rs.getInt("totalProperties"));

                    stats.put("totalCustomers",
                            rs.getInt("totalCustomers"));

                    stats.put("totalRequests",
                            rs.getInt("totalRequests"));

                    stats.put("pendingRequests",
                            rs.getInt("pendingRequests"));
                }
            }
        }

        return stats;
    }

    // 6. Get properties assigned to an agent.
    public List<Map<String, Object>> getAgentProperties(int agentId)
            throws SQLException {

        validateId(agentId, "agent ID");

        List<Map<String, Object>> properties = new ArrayList<>();

        String sql = "SELECT p.property_id, p.title, p.description, " +
                "p.property_type, p.location, p.city, p.monthly_price, " +
                "p.bedrooms, p.bathrooms, p.status, p.image_path, " +
                "u.full_name AS owner_name, u.email AS owner_email " +
                "FROM agent_property_assignments apa " +
                "JOIN properties p ON apa.property_id = p.property_id " +
                "JOIN users u ON apa.owner_id = u.user_id " +
                "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE' " +
                "ORDER BY apa.assigned_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, agentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> property = new LinkedHashMap<>();

                    property.put("propertyId", rs.getInt("property_id"));
                    property.put("title", rs.getString("title"));
                    property.put("description", rs.getString("description"));
                    property.put("propertyType", rs.getString("property_type"));
                    property.put("location", rs.getString("location"));
                    property.put("city", rs.getString("city"));
                    property.put("price", rs.getBigDecimal("monthly_price"));
                    property.put("bedrooms", rs.getInt("bedrooms"));
                    property.put("bathrooms", rs.getInt("bathrooms"));
                    property.put("status", rs.getString("status"));
                    property.put("imagePath", rs.getString("image_path"));
                    property.put("ownerName", rs.getString("owner_name"));
                    property.put("ownerEmail", rs.getString("owner_email"));

                    properties.add(property);
                }
            }
        }

        return properties;
    }

    // 7. Get customers interested in an agent's properties.
    public List<Map<String, Object>> getAgentCustomers(int agentId)
            throws SQLException {

        validateId(agentId, "agent ID");

        List<Map<String, Object>> customers = new ArrayList<>();

        String sql = "SELECT DISTINCT u.user_id, u.full_name, u.email, " +
                "u.phone, p.title AS property_title " +
                "FROM rental_requests rr " +
                "JOIN users u ON rr.seeker_id = u.user_id " +
                "JOIN properties p ON rr.property_id = p.property_id " +
                "JOIN agent_property_assignments apa " +
                "ON apa.property_id = rr.property_id " +
                "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE' " +
                "ORDER BY u.full_name";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, agentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> customer = new LinkedHashMap<>();

                    customer.put("userId", rs.getInt("user_id"));
                    customer.put("fullName", rs.getString("full_name"));
                    customer.put("email", rs.getString("email"));
                    customer.put("phone", rs.getString("phone"));
                    customer.put("propertyTitle",
                            rs.getString("property_title"));

                    customers.add(customer);
                }
            }
        }

        return customers;
    }

    // 8. Get rental requests for an agent's assigned properties.
    public List<Map<String, Object>> getAgentRentalRequests(int agentId)
            throws SQLException {

        validateId(agentId, "agent ID");

        List<Map<String, Object>> requests = new ArrayList<>();

        String sql = "SELECT rr.request_id, rr.property_id, " +
                "rr.seeker_id, rr.owner_id, rr.message, rr.status, " +
                "rr.created_at, p.title AS property_title, " +
                "u.full_name AS seeker_name, u.email AS seeker_email, " +
                "owner.full_name AS owner_name " +
                "FROM rental_requests rr " +
                "JOIN properties p ON rr.property_id = p.property_id " +
                "JOIN users u ON rr.seeker_id = u.user_id " +
                "JOIN users owner ON rr.owner_id = owner.user_id " +
                "JOIN agent_property_assignments apa " +
                "ON apa.property_id = rr.property_id " +
                "WHERE apa.agent_id = ? AND apa.status = 'ACTIVE' " +
                "ORDER BY rr.created_at DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, agentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> request = new LinkedHashMap<>();

                    request.put("requestId", rs.getInt("request_id"));
                    request.put("propertyId", rs.getInt("property_id"));
                    request.put("seekerId", rs.getInt("seeker_id"));
                    request.put("ownerId", rs.getInt("owner_id"));
                    request.put("message", rs.getString("message"));
                    request.put("status", rs.getString("status"));
                    request.put("createdAt", rs.getTimestamp("created_at"));
                    request.put("propertyTitle",
                            rs.getString("property_title"));
                    request.put("seekerName", rs.getString("seeker_name"));
                    request.put("seekerEmail", rs.getString("seeker_email"));
                    request.put("ownerName", rs.getString("owner_name"));

                    requests.add(request);
                }
            }
        }

        return requests;
    }
}
