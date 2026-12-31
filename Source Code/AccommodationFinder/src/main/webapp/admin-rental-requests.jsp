<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.sql.Timestamp" %>

<%!
    public String escapeHtml(Object value) {
        if (value == null) return "";

        return value.toString()
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Map<String, Object>> rentalRequests =
            (List<Map<String, Object>>) request.getAttribute("rentalRequests");

    String search = (String) request.getAttribute("search");
    String selectedStatus = (String) request.getAttribute("selectedStatus");

    if (selectedStatus == null) selectedStatus = "ALL";
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Rental Management</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h1>Admin Rental Management</h1>
    <p>Monitor all rental requests across the platform.</p>
</header>

<div class="container">

    <div class="navigation">
        <a href="<%= request.getContextPath() %>/admin-dashboard.jsp">
            Admin Dashboard
        </a>

        <a href="<%= request.getContextPath() %>/logout">
            Logout
        </a>
    </div>

    <div class="card">

        <h2>Search and Filter Rental Requests</h2>

        <form method="get"
              action="<%= request.getContextPath() %>/admin/rental-requests"
              class="filters">

            <input type="text"
                   name="search"
                   placeholder="Search property, seeker or owner"
                   value="<%= escapeHtml(search) %>">

            <select name="status">

                <option value="ALL"
                    <%= "ALL".equals(selectedStatus) ? "selected" : "" %>>
                    All Statuses
                </option>

                <option value="PENDING"
                    <%= "PENDING".equals(selectedStatus) ? "selected" : "" %>>
                    Pending
                </option>

                <option value="ACCEPTED"
                    <%= "ACCEPTED".equals(selectedStatus) ? "selected" : "" %>>
                    Accepted
                </option>

                <option value="REJECTED"
                    <%= "REJECTED".equals(selectedStatus) ? "selected" : "" %>>
                    Rejected
                </option>

            </select>

            <button type="submit">Search</button>

            <a class="reset"
               href="<%= request.getContextPath() %>/admin/rental-requests">
                Reset
            </a>

        </form>

    </div>

    <div class="card">

        <h2>All Rental Requests</h2>

        <div class="table-wrapper">

            <table>

                <thead>
                <tr>
                    <th>Request ID</th>
                    <th>Property</th>
                    <th>Seeker Information</th>
                    <th>Owner Information</th>
                    <th>Request Message</th>
                    <th>Date</th>
                    <th>Status</th>
                </tr>
                </thead>

                <tbody>

                <% if (rentalRequests != null && !rentalRequests.isEmpty()) { %>

                    <% for (Map<String, Object> rental : rentalRequests) { %>

                        <%
                            String status = String.valueOf(rental.get("status"));
                            Timestamp createdAt = (Timestamp) rental.get("createdAt");
                            BigDecimal price = (BigDecimal) rental.get("monthlyPrice");
                        %>

                        <tr>

                            <td>
                                #<%= rental.get("requestId") %>
                            </td>

                            <td class="info">
                                <strong>
                                    <%= escapeHtml(rental.get("propertyTitle")) %>
                                </strong>
                                <br>
                                City: <%= escapeHtml(rental.get("city")) %>
                                <br>
                                Location: <%= escapeHtml(rental.get("location")) %>
                                <br>
                                Monthly Price:
                                <%= price == null ? "N/A" : escapeHtml(price.toPlainString()) %>
                            </td>

                            <td class="info">
                                <strong>
                                    <%= escapeHtml(rental.get("seekerName")) %>
                                </strong>
                                <br>
                                Email: <%= escapeHtml(rental.get("seekerEmail")) %>
                                <br>
                                Phone: <%= escapeHtml(rental.get("seekerPhone")) %>
                                <br>
                                ID: <%= rental.get("seekerId") %>
                            </td>

                            <td class="info">
                                <strong>
                                    <%= escapeHtml(rental.get("ownerName")) %>
                                </strong>
                                <br>
                                Email: <%= escapeHtml(rental.get("ownerEmail")) %>
                                <br>
                                Phone: <%= escapeHtml(rental.get("ownerPhone")) %>
                                <br>
                                ID: <%= rental.get("ownerId") %>
                            </td>

                            <td>
                                <%= escapeHtml(rental.get("message")) %>
                            </td>

                            <td>
                                <%= createdAt == null ? "N/A" : createdAt %>
                            </td>

                            <td>
                                <span class="badge <%= escapeHtml(status) %>">
                                    <%= escapeHtml(status) %>
                                </span>
                            </td>

                        </tr>

                    <% } %>

                <% } else { %>

                    <tr>
                        <td colspan="7" class="empty">
                            No rental requests found.
                        </td>
                    </tr>

                <% } %>

                </tbody>

            </table>

        </div>

    </div>

</div>

</body>
</html>