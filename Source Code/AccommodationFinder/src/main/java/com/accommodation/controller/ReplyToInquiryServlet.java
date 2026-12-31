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

@WebServlet("/owner/reply-inquiry")
public class ReplyToInquiryServlet extends HttpServlet {

    private final InquiryService inquiryService = new InquiryService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether the user is logged in as an owner
        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        try {
            // Get the logged-in owner's ID
            int ownerId = Integer.parseInt(
                    session.getAttribute("userId").toString());

            // Get inquiry ID and reply message
            int inquiryId = Integer.parseInt(
                    request.getParameter("inquiryId"));

            String reply = request.getParameter("reply");

            // Save the owner's reply
            boolean success = inquiryService.replyToInquiry(
                    inquiryId,
                    ownerId,
                    reply
            );

            if (success) {
                session.setAttribute(
                        "inquiryMessage",
                        "Your reply was sent successfully."
                );
            } else {
                session.setAttribute(
                        "inquiryMessage",
                        "Unable to reply. Check that this inquiry belongs to your property."
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/owner/my-inquiries");

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "inquiryMessage",
                    "Invalid inquiry information."
            );

            response.sendRedirect(
                    request.getContextPath() + "/owner/my-inquiries");

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "inquiryMessage",
                    e.getMessage()
            );

            response.sendRedirect(
                    request.getContextPath() + "/owner/my-inquiries");

        } catch (SQLException e) {

            throw new ServletException(
                    "Error saving owner inquiry reply.", e);
        }
    }
}