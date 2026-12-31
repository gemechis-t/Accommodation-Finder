<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Inquiry" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Inquiry> inquiries =
            (List<Inquiry>) request.getAttribute("inquiries");

    String inquiryMessage =
            (String) session.getAttribute("inquiryMessage");

    session.removeAttribute("inquiryMessage");

    int totalInquiries = inquiries == null ? 0 : inquiries.size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Received Inquiries</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h1>Received Inquiries</h1>
    <p>Manage messages from people interested in your properties.</p>
</header>

<nav>
    <a href="<%= request.getContextPath() %>/owner-dashboard.jsp">
        Dashboard
    </a>

    <a href="<%= request.getContextPath() %>/owner/my-properties">
        My Properties
    </a>

    <a href="<%= request.getContextPath() %>/logout">
        Logout
    </a>
</nav>

<div class="container">

    <% if (inquiryMessage != null && !inquiryMessage.trim().isEmpty()) { %>
        <div class="alert">
            <%= inquiryMessage %>
        </div>
    <% } %>

    <div class="summary">
        <h2>Property Inquiries</h2>
        <p>
            <strong>Total inquiries received:</strong>
            <%= totalInquiries %>
        </p>
    </div>

    <% if (inquiries == null || inquiries.isEmpty()) { %>

        <div class="empty">
            <h3>No Inquiries Yet</h3>
            <p>You have not received any messages from seekers.</p>
        </div>

    <% } else { %>

        <% for (Inquiry inquiry : inquiries) { %>

            <div class="inquiry-card">

                <h3>
                    <%= inquiry.getPropertyTitle() == null
                            ? "Property"
                            : inquiry.getPropertyTitle() %>
                </h3>

                <p>
                    <strong>Inquiry ID:</strong>
                    <%= inquiry.getInquiryId() %>
                </p>

                <p>
                    <strong>Property ID:</strong>
                    <%= inquiry.getPropertyId() %>
                </p>

                <p>
                    <strong>Seeker:</strong>
                    <%= inquiry.getSeekerName() == null
                            ? "Unknown"
                            : inquiry.getSeekerName() %>
                </p>

                <p><strong>Seeker's Message:</strong></p>

                <div class="message-box">
                    <%= inquiry.getMessage() %>
                </div>

                <p class="date">
                    <strong>Received on:</strong>
                    <%= inquiry.getCreatedAt() %>
                </p>

                <% if (inquiry.getOwnerReply() != null &&
                        !inquiry.getOwnerReply().trim().isEmpty()) { %>

                    <div class="reply-box">

                        <strong>Your Reply:</strong>

                        <p>
                            <%= inquiry.getOwnerReply() %>
                        </p>

                        <p class="date">
                            <strong>Replied on:</strong>
                            <%= inquiry.getRepliedAt() %>
                        </p>

                    </div>

                <% } else { %>

                    <p class="date">
                        You have not replied to this inquiry yet.
                    </p>

                <% } %>

                <hr>

                <h3>Reply to This Seeker</h3>

                <form method="post"
                      action="<%= request.getContextPath() %>/owner/reply-inquiry">

                    <input type="hidden"
                           name="inquiryId"
                           value="<%= inquiry.getInquiryId() %>">

                    <textarea name="reply"
                              placeholder="Write your reply here..."
                              maxlength="5000"
                              required></textarea>

                    <button type="submit">
                        Send Reply
                    </button>

                </form>

            </div>

        <% } %>

    <% } %>

</div>

</body>
</html>