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

@WebServlet("/owner/assign-agent")
public class AssignAgentServlet extends HttpServlet {

    private AgentManagementService agentService;

    @Override
    public void init() {
        agentService = new AgentManagementService();
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String contextPath = request.getContextPath();

        HttpSession session = request.getSession(false);

        if (session == null
                || !(session.getAttribute("userId") instanceof Integer)
                || !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int ownerId = (Integer) session.getAttribute("userId");

        String action = request.getParameter("action");

        try {

            boolean success;

            if ("assign".equals(action)) {

                int propertyId = Integer.parseInt(
                        request.getParameter("propertyId"));

                int agentId = Integer.parseInt(
                        request.getParameter("agentId"));

                if (propertyId <= 0 || agentId <= 0) {
                    redirect(response, contextPath, "invalid");
                    return;
                }

                success = agentService.assignAgent(
                        ownerId,
                        propertyId,
                        agentId
                );

            } else if ("deactivate".equals(action)) {

                int assignmentId = Integer.parseInt(
                        request.getParameter("assignmentId"));

                if (assignmentId <= 0) {
                    redirect(response, contextPath, "invalid");
                    return;
                }

                success = agentService.deactivateAssignment(
                        ownerId,
                        assignmentId
                );

            } else {

                redirect(response, contextPath, "invalid");
                return;
            }

            redirect(
                    response,
                    contextPath,
                    success ? "success" : "failed"
            );

        } catch (IllegalArgumentException e) {

            redirect(response, contextPath, "invalid");

        } catch (SQLException e) {

            getServletContext().log(
                    "Database error during agent assignment.",
                    e
            );

            throw new ServletException(
                    "Unable to process agent assignment.", e);
        }
    }

    private void redirect(
            HttpServletResponse response,
            String contextPath,
            String result)
            throws IOException {

        response.sendRedirect(
                contextPath + "/owner/manage-agents?result=" + result
        );
    }
}