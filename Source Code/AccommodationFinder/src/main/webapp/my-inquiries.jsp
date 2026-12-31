<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Inquiry" %>
<%!
    private String escapeHtml(Object value) {
        if (value == null) return "";
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Inquiry> inquiries = (List<Inquiry>) request.getAttribute("inquiries");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Inquiries | Accommodation Finder</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
<header>
    <h1>My Inquiries</h1>
    <nav>
        <a href="<%= request.getContextPath() %>/seeker-dashboard.jsp">Dashboard</a>
        <a href="<%= request.getContextPath() %>/seeker/properties">Browse Properties</a>
        <a class="logout" href="<%= request.getContextPath() %>/logout">Logout</a>
    </nav>
</header>

<div class="container">
    <% if (inquiries == null || inquiries.isEmpty()) { %>
        <div class="empty">
            <h3>No inquiries yet</h3>
            <p>Open a property and send the owner a question. It will appear here.</p>
        </div>
    <% } else { %>
        <% for (Inquiry inquiry : inquiries) { %>
            <div class="inquiry-card">
                <h3><%= escapeHtml(inquiry.getPropertyTitle()) %></h3>
                <p class="message-box"><%= escapeHtml(inquiry.getMessage()) %></p>
                <p class="date">Sent on: <%= escapeHtml(inquiry.getCreatedAt()) %></p>

                <% if (inquiry.getOwnerReply() != null && !inquiry.getOwnerReply().trim().isEmpty()) { %>
                    <div class="reply-box">
                        <strong>Owner's reply:</strong>
                        <p><%= escapeHtml(inquiry.getOwnerReply()) %></p>
                        <p class="date">Replied on: <%= escapeHtml(inquiry.getRepliedAt()) %></p>
                    </div>
                <% } else { %>
                    <p class="date">Waiting for the owner's reply.</p>
                <% } %>
            </div>
        <% } %>
    <% } %>
</div>
</body>
</html>
