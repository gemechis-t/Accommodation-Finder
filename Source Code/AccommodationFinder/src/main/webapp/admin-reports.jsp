<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Report" %>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Report> reports =
            (List<Report>) request.getAttribute("reports");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Reports - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h2>Accommodation Finder - Reports</h2>

    <a href="<%= request.getContextPath() %>/admin-dashboard.jsp">
        Admin Dashboard
    </a>
</header>

<div class="container">

    <a class="back-link"
       href="<%= request.getContextPath() %>/admin-dashboard.jsp">
        &larr; Back to Dashboard
    </a>

    <h1>Property Reports</h1>

    <p>Review reports submitted by property seekers.</p>

    <%
        String update = request.getParameter("update");

        if ("success".equals(update)) {
    %>

        <div class="message">
            Report status updated successfully.
        </div>

    <% } else if ("failed".equals(update)) { %>

        <div style="color:#dc3545;margin-bottom:20px;">
            Unable to update report status.
        </div>

    <% } else if ("invalid".equals(update)) { %>

        <div style="color:#dc3545;margin-bottom:20px;">
            Invalid report status.
        </div>

    <% } %>

    <% if (reports != null && !reports.isEmpty()) { %>

        <% for (Report report : reports) { %>

            <div class="report-card">

                <h2>
                    Report #<%= report.getReportId() %>
                </h2>

                <p>
                    <strong>Property:</strong>
                    <%= report.getPropertyTitle() %>
                </p>

                <p>
                    <strong>Property ID:</strong>
                    <%= report.getPropertyId() %>
                </p>

                <p>
                    <strong>Reported By:</strong>
                    <%= report.getUserName() %>
                </p>

                <p>
                    <strong>Report Date:</strong>
                    <%= report.getCreatedAt() %>
                </p>

                <p><strong>Reason:</strong></p>

                <div class="reason"><%= report.getReason() %></div>

                <p>
                    <strong>Current Status:</strong>

                    <span class="status <%= report.getStatus() %>">
                        <%= report.getStatus() %>
                    </span>
                </p>

                <form method="post"
                      action="<%= request.getContextPath() %>/admin/update-report-status">

                    <input type="hidden"
                           name="reportId"
                           value="<%= report.getReportId() %>">

                    <label for="status<%= report.getReportId() %>">
                        Update Report Status:
                    </label>

                    <br><br>

                    <select
                        id="status<%= report.getReportId() %>"
                        name="status"
                        required>

                        <option value="REVIEWED"
                            <%= "REVIEWED".equals(report.getStatus())
                                    ? "selected" : "" %>>
                            REVIEWED
                        </option>

                        <option value="RESOLVED"
                            <%= "RESOLVED".equals(report.getStatus())
                                    ? "selected" : "" %>>
                            RESOLVED
                        </option>

                    </select>

                    <button type="submit">
                        Update Status
                    </button>

                </form>

            </div>

        <% } %>

    <% } else { %>

        <div class="empty">
            <h2>No Reports Found</h2>
            <p>There are currently no property reports.</p>
        </div>

    <% } %>

</div>

</body>
</html>