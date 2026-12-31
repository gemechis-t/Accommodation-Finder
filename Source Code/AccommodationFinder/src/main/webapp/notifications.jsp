<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Notification" %>

<%!
    public String escapeHTML(Object value) {
        if (value == null) {
            return "";
        }

        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>

<%
    if (session.getAttribute("userId") == null ||
            session.getAttribute("role") == null) {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp");
        return;
    }

    String role = String.valueOf(session.getAttribute("role"));

    String dashboardUrl;

    switch (role) {
        case "SEEKER":
            dashboardUrl = "/seeker-dashboard.jsp";
            break;

        case "OWNER":
            dashboardUrl = "/owner-dashboard.jsp";
            break;

        case "AGENT":
            dashboardUrl = "/agent/dashboard";
            break;

        case "ADMIN":
            dashboardUrl = "/admin-dashboard.jsp";
            break;

        default:
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
    }

    List<Notification> notifications =
            (List<Notification>) request.getAttribute("notifications");

    Integer unreadCount =
            (Integer) request.getAttribute("unreadCount");

    if (notifications == null) {
        notifications = new java.util.ArrayList<>();
    }

    if (unreadCount == null) {
        unreadCount = 0;
    }

    String result = request.getParameter("result");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>My Notifications - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h2>My Notifications</h2>

    <a href="<%= request.getContextPath() + dashboardUrl %>">
        Back to Dashboard
    </a>
</header>

<div class="container">

    <div class="summary">

        <div>
            <h2>Notification Center</h2>

            <p>
                Stay updated about your accommodation activities.
            </p>
        </div>

        <div class="count">
            <%= unreadCount %> Unread
        </div>

        <% if (unreadCount > 0) { %>

            <form method="post"
                  action="<%= request.getContextPath() %>/notifications">

                <input type="hidden"
                       name="action"
                       value="markAllRead">

                <button type="submit" class="all-btn">
                    Mark All as Read
                </button>

            </form>

        <% } %>

    </div>

    <% if ("success".equals(result)) { %>

        <div class="message">
            Notification action completed successfully.
        </div>

    <% } else if ("failed".equals(result)) { %>

        <div class="message error">
            Unable to complete the notification action.
        </div>

    <% } else if ("invalid".equals(result)) { %>

        <div class="message error">
            Invalid notification action.
        </div>

    <% } %>

    <% if (notifications.isEmpty()) { %>

        <div class="empty">

            <h2>No Notifications Yet</h2>

            <p>
                You will see your important updates here.
            </p>

        </div>

    <% } else { %>

        <% for (Notification notification : notifications) { %>

            <div class="notification
                <%= notification.isRead() ? "" : "unread" %>">

                <h3>
                    <%= escapeHTML(notification.getTitle()) %>

                    <% if (!notification.isRead()) { %>

                        <span class="badge unread-badge">
                            UNREAD
                        </span>

                    <% } else { %>

                        <span class="badge read-badge">
                            READ
                        </span>

                    <% } %>

                </h3>

                <p>
                    <%= escapeHTML(notification.getMessage()) %>
                </p>

                <div class="meta">

                    Type:
                    <%= escapeHTML(notification.getNotificationType()) %>

                    <br>

                    Date:
                    <%= notification.getCreatedAt() == null
                            ? "Not available"
                            : escapeHTML(notification.getCreatedAt()) %>

                </div>

                <div class="actions">

                    <% if (!notification.isRead()) { %>

                        <form method="post"
                              action="<%= request.getContextPath() %>/notifications">

                            <input type="hidden"
                                   name="action"
                                   value="markRead">

                            <input type="hidden"
                                   name="notificationId"
                                   value="<%= notification.getNotificationId() %>">

                            <button type="submit" class="read-btn">
                                Mark as Read
                            </button>

                        </form>

                    <% } %>

                    <form method="post"
                          action="<%= request.getContextPath() %>/notifications"
                          onsubmit="return confirm('Are you sure you want to delete this notification?');">

                        <input type="hidden"
                               name="action"
                               value="delete">

                        <input type="hidden"
                               name="notificationId"
                               value="<%= notification.getNotificationId() %>">

                        <button type="submit" class="delete-btn">
                            Delete
                        </button>

                    </form>

                </div>

            </div>

        <% } %>

    <% } %>

</div>

</body>
</html>