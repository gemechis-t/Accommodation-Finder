<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    if (session.getAttribute("userId") == null ||
        !"OWNER".equals(session.getAttribute("role"))) {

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
        application.log("Unable to load owner notification count.", e);
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Owner Dashboard - Accommodation Finder</title>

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

    <h1>Welcome, <%= session.getAttribute("fullName") %>!</h1>

    <p>You are logged in as a Property Owner.</p>

    <div class="card">
        <h2>Add Property</h2>

        <p>Register a new house, apartment or rental property.</p>

        <a href="${pageContext.request.contextPath}/owner/add-property">
            Add New Property
        </a>
    </div>

    <div class="card">
        <h2>My Properties</h2>

        <p>View and manage your registered properties.</p>

        <a href="${pageContext.request.contextPath}/owner/my-properties">
            Manage Properties
        </a>
    </div>

    <div class="card">
        <h2>Rental Requests</h2>

        <p>View rental applications submitted by seekers.</p>

        <a href="${pageContext.request.contextPath}/owner/rental-requests">
            View Rental Requests
        </a>
    </div>

    <div class="card">
        <h2>Rental Management</h2>

        <p>Manage incoming rental applications and their statuses.</p>

        <a href="${pageContext.request.contextPath}/owner/rental-requests">
            Manage Rentals
        </a>
    </div>

    <div class="card">
        <h2>Rental History</h2>

        <p>
            View all rental requests received for your properties,
            including pending, accepted and rejected requests.
        </p>

        <a href="${pageContext.request.contextPath}/owner/rental-history">
            View Rental History
        </a>
    </div>

    <div class="card">
        <h2>Received Inquiries</h2>

        <p>
            View messages and questions sent by seekers
            about your properties.
        </p>

        <a href="${pageContext.request.contextPath}/owner/my-inquiries">
            View Received Inquiries
        </a>
    </div>

    <div class="card review-card">
        <h2>⭐ Property Reviews</h2>

        <p>
            View ratings and feedback submitted by seekers
            about your properties. Read comments and monitor
            your overall property ratings.
        </p>

        <a href="${pageContext.request.contextPath}/owner/property-reviews">
            View Property Reviews
        </a>
    </div>

    <div class="card">

        <h2>Agent Management</h2>

        <p>
            Assign agents to your properties, view existing assignments,
            and manage agent responsibilities.
        </p>

        <a href="<%= request.getContextPath() %>/owner/manage-agents">
            Manage Agents
        </a>

    </div>

</div>

</body>
</html>