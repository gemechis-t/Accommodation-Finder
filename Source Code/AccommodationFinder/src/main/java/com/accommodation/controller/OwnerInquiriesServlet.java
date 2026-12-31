package com.accommodation.controller;

import com.accommodation.model.Inquiry;
import com.accommodation.service.InquiryService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/owner/my-inquiries")
public class OwnerInquiriesServlet extends HttpServlet {

    private final InquiryService inquiryService = new InquiryService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify owner login
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {

            int ownerId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId")));

            List<Inquiry> inquiries =
                    inquiryService.getInquiriesByOwner(ownerId);

            request.setAttribute("inquiries", inquiries);

            request.getRequestDispatcher("/owner-inquiries.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve owner inquiries.", e);
        }
    }
}