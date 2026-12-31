<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Map<String, Integer> statistics =
            (Map<String, Integer>) request.getAttribute("statistics");

    Integer unreadNotifications =
            (Integer) request.getAttribute("unreadNotifications");

    if (unreadNotifications == null) {
        unreadNotifications = 0;
    }

    // Direct visits to this JSP must go through the statistics servlet.
    if (statistics == null) {
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        return;
    }

    int totalUsers = statistics.getOrDefault("totalUsers", 0);
    int activeUsers = statistics.getOrDefault("activeUsers", 0);
    int inactiveUsers = statistics.getOrDefault("inactiveUsers", 0);

    int totalProperties = statistics.getOrDefault("totalProperties", 0);
    int availableProperties = statistics.getOrDefault("availableProperties", 0);
    int rentedProperties = statistics.getOrDefault("rentedProperties", 0);
    int inactiveProperties = statistics.getOrDefault("inactiveProperties", 0);

    int totalRentalRequests = statistics.getOrDefault("totalRentalRequests", 0);
    int pendingRequests = statistics.getOrDefault("pendingRequests", 0);
    int acceptedRequests = statistics.getOrDefault("acceptedRequests", 0);
    int rejectedRequests = statistics.getOrDefault("rejectedRequests", 0);

    int totalReports = statistics.getOrDefault("totalReports", 0);
    int pendingReports = statistics.getOrDefault("pendingReports", 0);
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Admin Dashboard - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>

    <h1>Accommodation Finder - Admin Dashboard</h1>

    <div class="header-links">

        <a href="<%= request.getContextPath() %>/notifications">
            Notifications

            <% if (unreadNotifications > 0) { %>
                <span class="notification-badge">
                    <%= unreadNotifications %>
                </span>
            <% } %>
        </a>

        <a class="logout"
           href="<%= request.getContextPath() %>/logout">
            Logout
        </a>

    </div>

</header>

<div class="container">

    <div class="section">
        <h2>Platform Statistics</h2>

        <div class="stats-grid">

            <div class="stat-card users">
                <h3>Total Users</h3>
                <div class="stat-number"><%= totalUsers %></div>
                <div class="stat-details">
                    Active Users: <%= activeUsers %><br>
                    Inactive Users: <%= inactiveUsers %>
                </div>
            </div>

            <div class="stat-card properties">
                <h3>Total Properties</h3>
                <div class="stat-number"><%= totalProperties %></div>
                <div class="stat-details">
                    Available: <%= availableProperties %><br>
                    Rented: <%= rentedProperties %><br>
                    Inactive: <%= inactiveProperties %>
                </div>
            </div>

            <div class="stat-card rentals">
                <h3>Total Rental Requests</h3>
                <div class="stat-number"><%= totalRentalRequests %></div>
                <div class="stat-details">
                    Pending: <%= pendingRequests %><br>
                    Accepted: <%= acceptedRequests %><br>
                    Rejected: <%= rejectedRequests %>
                </div>
            </div>

            <div class="stat-card reports">
                <h3>Total Reports</h3>
                <div class="stat-number"><%= totalReports %></div>
                <div class="stat-details">
                    Pending Reports: <%= pendingReports %>
                </div>
            </div>

        </div>
    </div>

    <div class="section">
        <h2>Management</h2>

        <div class="actions-grid">

            <a class="action-card"
               href="<%= request.getContextPath() %>/admin/users">
                <h3>Manage Users</h3>
                <p>Search users, view account information, and activate or deactivate accounts.</p>
            </a>

            <a class="action-card"
               href="<%= request.getContextPath() %>/admin/properties">
                <h3>Manage Properties</h3>
                <p>View properties, search listings, and deactivate inappropriate properties.</p>
            </a>

            <a class="action-card"
               href="<%= request.getContextPath() %>/admin/rental-requests">
                <h3>Manage Bookings</h3>
                <p>Monitor rental requests and view seeker, owner, and property information.</p>
            </a>

            <a class="action-card"
               href="<%= request.getContextPath() %>/admin/reports">
                <h3>Manage Reports</h3>
                <p>Review submitted reports and update their investigation status.</p>
            </a>

            <a class="action-card"
               href="<%= request.getContextPath() %>/admin/system-management">

                <h3>System Management</h3>

                <p>
                    Monitor database connectivity, application information,
                    Java environment, server details, and system status.
                </p>

            </a>
        </div>
    </div>

</div>

<footer>
    Universal Accommodation Finder and Rental Management System
</footer>

</body>
</html>