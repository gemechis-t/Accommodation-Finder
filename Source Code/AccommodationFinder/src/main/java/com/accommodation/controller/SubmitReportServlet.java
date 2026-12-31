package com.accommodation.controller;

import com.accommodation.dao.ReportDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seeker/report-property")
public class SubmitReportServlet extends HttpServlet {

    private ReportDAO reportDAO;

    @Override
    public void init() {
        reportDAO = new ReportDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        int propertyId = -1;

        try {
            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId"))
            );

            propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            String reason = request.getParameter("reason");

            if (userId <= 0 || propertyId <= 0) {
                throw new IllegalArgumentException("Invalid ID.");
            }

            if (reason == null ||
                    reason.trim().length() < 10 ||
                    reason.trim().length() > 2000) {

                session.setAttribute(
                        "reportMessage",
                        "Your report must contain between 10 and 2000 characters."
                );

                response.sendRedirect(
                        request.getContextPath()
                                + "/seeker/property-details?propertyId="
                                + propertyId
                                + "&reportStatus=invalid"
                );
                return;
            }

            boolean saved = reportDAO.saveReport(
                    userId,
                    propertyId,
                    reason.trim()
            );

            String status = saved ? "success" : "failed";

            response.sendRedirect(
                    request.getContextPath()
                            + "/seeker/property-details?propertyId="
                            + propertyId
                            + "&reportStatus="
                            + status
            );

        } catch (IllegalArgumentException e) {

            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties"
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Error submitting property report.", e
            );

            throw new ServletException(
                    "Unable to submit property report.", e
            );
        }
    }
}