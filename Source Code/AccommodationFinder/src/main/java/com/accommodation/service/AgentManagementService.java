package com.accommodation.service;

import com.accommodation.dao.AgentManagementDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AgentManagementService {

    private final AgentManagementDAO agentDAO;

    public AgentManagementService() {
        this.agentDAO = new AgentManagementDAO();
    }

    public List<Map<String, Object>> getAvailableAgents()
            throws SQLException {

        return agentDAO.getAvailableAgents();
    }

    public List<Map<String, Object>> getOwnerAssignments(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        return agentDAO.getOwnerAssignments(ownerId);
    }

    public boolean assignAgent(int ownerId, int propertyId, int agentId)
            throws SQLException {

        if (ownerId <= 0 || propertyId <= 0 || agentId <= 0) {
            throw new IllegalArgumentException("Invalid assignment information.");
        }

        return agentDAO.assignAgent(ownerId, propertyId, agentId);
    }

    public boolean deactivateAssignment(int ownerId, int assignmentId)
            throws SQLException {

        if (ownerId <= 0 || assignmentId <= 0) {
            throw new IllegalArgumentException("Invalid assignment information.");
        }

        return agentDAO.deactivateAssignment(ownerId, assignmentId);
    }

    public Map<String, Integer> getAgentStatistics(int agentId)
            throws SQLException {

        return agentDAO.getAgentStatistics(agentId);
    }

    public List<Map<String, Object>> getAgentProperties(int agentId)
            throws SQLException {

        return agentDAO.getAgentProperties(agentId);
    }

    public List<Map<String, Object>> getAgentCustomers(int agentId)
            throws SQLException {

        return agentDAO.getAgentCustomers(agentId);
    }

    public List<Map<String, Object>> getAgentRentalRequests(int agentId)
            throws SQLException {

        return agentDAO.getAgentRentalRequests(agentId);
    }
}