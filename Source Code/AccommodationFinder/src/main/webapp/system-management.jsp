<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Map<String, String> info =
            (Map<String, String>) request.getAttribute("systemInformation");

    if (info == null) {
        response.sendRedirect(
                request.getContextPath() + "/admin/system-management");
        return;
    }

    String databaseStatus = info.getOrDefault("databaseStatus", "UNKNOWN");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>System Management - Admin</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h1>System Management</h1>

    <a href="<%= request.getContextPath() %>/admin/dashboard">
        Back to Admin Dashboard
    </a>
</header>

<div class="container">

    <div class="intro">
        <h2>System Information & Monitoring</h2>

        <p>
            Monitor application environment, database connectivity,
            server information, and technical system details.
        </p>
    </div>

    <div class="status-card">

        <h3>Database Connection Status</h3>

        <p>
            Current database status:
            <span class="status">
                <%= databaseStatus %>
            </span>
        </p>

        <p>
            This status reflects the database connection
            checked when this page was loaded.
        </p>

    </div>

    <div class="information-grid">

        <div class="info-card">

            <h3>Application Information</h3>

            <div class="info-item">
                <strong>Application Name</strong>
                <span><%= info.get("applicationName") %></span>
            </div>

            <div class="info-item">
                <strong>Server Information</strong>
                <span><%= info.get("serverInfo") %></span>
            </div>

        </div>

        <div class="info-card">

            <h3>Java Environment</h3>

            <div class="info-item">
                <strong>Java Version</strong>
                <span><%= info.get("javaVersion") %></span>
            </div>

            <div class="info-item">
                <strong>Java Vendor</strong>
                <span><%= info.get("javaVendor") %></span>
            </div>

        </div>

        <div class="info-card">

            <h3>Operating System</h3>

            <div class="info-item">
                <strong>Operating System</strong>
                <span><%= info.get("operatingSystem") %></span>
            </div>

            <div class="info-item">
                <strong>OS Version</strong>
                <span><%= info.get("operatingSystemVersion") %></span>
            </div>

        </div>

        <div class="info-card">

            <h3>Database Information</h3>

            <div class="info-item">
                <strong>Database Name</strong>
                <span><%= info.get("databaseName") %></span>
            </div>

            <div class="info-item">
                <strong>Database Version</strong>
                <span><%= info.get("databaseVersion") %></span>
            </div>

            <div class="info-item">
                <strong>JDBC Driver</strong>
                <span><%= info.get("databaseDriver") %></span>
            </div>

            <div class="info-item">
                <strong>Connection URL</strong>
                <span><%= info.get("databaseUrl") %></span>
            </div>

        </div>

    </div>

    <div class="actions">

        <a class="button"
           href="<%= request.getContextPath() %>/admin/system-management">
            Refresh System Information
        </a>

    </div>

</div>

<footer>
    Universal Accommodation Finder and Rental Management System
</footer>

</body>
</html>