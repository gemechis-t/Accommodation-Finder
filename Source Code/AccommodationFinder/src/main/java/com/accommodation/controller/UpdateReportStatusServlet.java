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

@WebServlet("/admin/update-report-status")
public class UpdateReportStatusServlet extends HttpServlet {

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
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            int reportId = Integer.parseInt(
                    request.getParameter("reportId")
            );

            String status = request.getParameter("status");

            if (reportId <= 0 ||
                    !("REVIEWED".equals(status) ||
                            "RESOLVED".equals(status))) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/reports?update=invalid"
                );
                return;
            }

            boolean updated = reportDAO.updateReportStatus(
                    reportId,
                    status
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/reports?update="
                            + (updated ? "success" : "failed")
            );

        } catch (NumberFormatException | SQLException e) {

            getServletContext().log("Error updating report status", e);

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/reports?update=failed"
            );
        }
    }
}