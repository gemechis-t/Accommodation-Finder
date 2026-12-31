package com.accommodation.controller;

import com.accommodation.service.PropertyService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/owner/delete-property")
public class DeletePropertyServlet extends HttpServlet {

    private PropertyService propertyService;

    @Override
    public void init() {
        propertyService = new PropertyService();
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

        try {

            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId"));

            if (propertyId <= 0) {

                redirect(response, contextPath, false);
                return;
            }

            // PropertyService and DAO must verify ownership.
            boolean deleted = propertyService.deleteProperty(
                    propertyId,
                    ownerId
            );

            redirect(response, contextPath, deleted);

        } catch (IllegalArgumentException e) {

            redirect(response, contextPath, false);

        } catch (SQLException e) {

            getServletContext().log(
                    "Database error while deleting property.",
                    e
            );

            throw new ServletException(
                    "Unable to delete property.", e);
        }
    }

    private void redirect(
            HttpServletResponse response,
            String contextPath,
            boolean deleted)
            throws IOException {

        response.sendRedirect(
                contextPath + "/owner/my-properties?"
                        + (deleted ? "deleted=true" : "deleteError=true")
        );
    }
}