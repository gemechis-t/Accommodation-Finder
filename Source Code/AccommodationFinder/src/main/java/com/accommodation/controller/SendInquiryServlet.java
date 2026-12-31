package com.accommodation.controller;

import com.accommodation.service.InquiryService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/seeker/send-inquiry")
public class SendInquiryServlet extends HttpServlet {

    private final InquiryService inquiryService = new InquiryService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify that the user is a logged-in seeker
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"SEEKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {

            int userId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId")));

            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId"));

            String message = request.getParameter("message");

            boolean created = inquiryService.createInquiry(
                    userId,
                    propertyId,
                    message
            );

            if (created) {
                session.setAttribute(
                        "inquiryMessage",
                        "Your inquiry was sent successfully.");
            } else {
                session.setAttribute(
                        "inquiryMessage",
                        "Unable to send your inquiry. Please try again.");
            }

            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties");

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "inquiryMessage",
                    e.getMessage());

            response.sendRedirect(
                    request.getContextPath() + "/seeker/properties");

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to save your inquiry.", e);
        }
    }
}