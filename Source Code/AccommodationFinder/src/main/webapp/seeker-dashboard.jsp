<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    int unreadNotifications = 0;

    try {
        Integer currentUserId = (Integer) session.getAttribute("userId");

        unreadNotifications =
                new com.accommodation.service.NotificationService()
                        .getUnreadCount(currentUserId);

    } catch (Exception e) {
        application.log("Unable to load seeker notification count.", e);
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Seeker Dashboard - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="navbar">

    <h2>Accommodation Finder</h2>

    <div class="navbar-links">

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

</div>

<div class="container">

    <h1>
        Welcome, <%= session.getAttribute("fullName") %>!
    </h1>

    <p>You are logged in as a Property Seeker.</p>

    <div class="card">
        <h2>Browse Properties</h2>

        <p>
            Search available houses, apartments, rooms and other
            rental properties.
        </p>

        <a href="<%= request.getContextPath() %>/seeker/properties">
            Browse Properties
        </a>
    </div>

    <div class="card">
        <h2>My Favorites</h2>

        <p>
            View the properties you have saved as favorites.
        </p>

        <a href="<%= request.getContextPath() %>/seeker/favorites">
            View Favorites
        </a>
    </div>

    <div class="card">
        <h2>My Rental Requests</h2>

        <p>
            View your rental request history and check the status
            of your applications.
        </p>

        <a href="<%= request.getContextPath() %>/seeker/rental-history">
            Rental History
        </a>
    </div>

    <div class="card">
        <h2>Notifications</h2>

        <p>
            Check updates about your rental requests and account.
        </p>

        <a href="<%= request.getContextPath() %>/notifications">
            View Notifications
        </a>
    </div>

</div>

<footer>
    Universal Accommodation Finder and Rental Management System
</footer>

</body>
</html>