<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>

<%!
public String escapeHTML(Object value) {
    if (value == null) return "";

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
        !"AGENT".equals(session.getAttribute("role"))) {

    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

Map<String, Integer> statistics =
        (Map<String, Integer>) request.getAttribute("statistics");

List<Map<String, Object>> properties =
        (List<Map<String, Object>>) request.getAttribute("properties");

List<Map<String, Object>> customers =
        (List<Map<String, Object>>) request.getAttribute("customers");

List<Map<String, Object>> rentalRequests =
        (List<Map<String, Object>>) request.getAttribute("rentalRequests");

Integer unreadNotifications =
        (Integer) request.getAttribute("unreadNotifications");

if (unreadNotifications == null) {
    unreadNotifications = 0;
}

if (statistics == null) {
    response.sendRedirect(request.getContextPath() + "/agent/dashboard");
    return;
}

int totalProperties = statistics.getOrDefault("totalProperties", 0);
int totalCustomers = statistics.getOrDefault("totalCustomers", 0);
int totalRequests = statistics.getOrDefault("totalRequests", 0);
int pendingRequests = statistics.getOrDefault("pendingRequests", 0);
%>

<!DOCTYPE html>
<html>
<head>

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Agent Dashboard</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>

<h2>Accommodation Finder - Agent Panel</h2>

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

<h1>
Welcome, <%= escapeHTML(session.getAttribute("fullName")) %>!
</h1>

<p>Monitor your assigned properties and customers.</p>

<!-- STATISTICS -->

<div class="stats-grid">

<div class="stat-card">
<h3>Assigned Properties</h3>
<div class="number"><%= totalProperties %></div>
</div>

<div class="stat-card">
<h3>Total Customers</h3>
<div class="number"><%= totalCustomers %></div>
</div>

<div class="stat-card">
<h3>Total Rental Requests</h3>
<div class="number"><%= totalRequests %></div>
</div>

<div class="stat-card">
<h3>Pending Requests</h3>
<div class="number"><%= pendingRequests %></div>
</div>

</div>

<!-- PROPERTIES -->

<div class="card">

<h2>My Assigned Properties</h2>

<div class="table-wrapper">

<table>

<tr>
<th>Property</th>
<th>City</th>
<th>Location</th>
<th>Monthly Price</th>
<th>Bedrooms</th>
<th>Status</th>
</tr>

<% if (properties != null && !properties.isEmpty()) {
    for (Map<String, Object> property : properties) {
%>

<tr>

<td><%= escapeHTML(property.get("title")) %></td>

<td><%= escapeHTML(property.get("city")) %></td>

<td><%= escapeHTML(property.get("location")) %></td>

<td><%= escapeHTML(property.get("price")) %> ETB</td>

<td><%= property.get("bedrooms") %></td>

<td><%= escapeHTML(property.get("status")) %></td>

</tr>

<%
    }
} else {
%>

<tr>
<td colspan="6" class="empty">
No properties have been assigned to you yet.
</td>
</tr>

<% } %>

</table>

</div>
</div>

<!-- CUSTOMERS -->

<div class="card">

<h2>My Customers</h2>

<div class="table-wrapper">

<table>

<tr>
<th>Customer ID</th>
<th>Customer Name</th>
<th>Email</th>
<th>Phone</th>
<th>Property</th>
</tr>

<% if (customers != null && !customers.isEmpty()) {
    for (Map<String, Object> customer : customers) {
%>

<tr>

<td><%= customer.get("userId") %></td>

<td><%= escapeHTML(customer.get("fullName")) %></td>

<td><%= escapeHTML(customer.get("email")) %></td>

<td><%= escapeHTML(customer.get("phone")) %></td>

<td><%= escapeHTML(customer.get("propertyTitle")) %></td>

</tr>

<%
    }
} else {
%>

<tr>
<td colspan="5" class="empty">
No customers found.
</td>
</tr>

<% } %>

</table>

</div>
</div>

<!-- RENTAL REQUESTS -->

<div class="card">

<h2>Rental Requests</h2>

<div class="table-wrapper">

<table>

<tr>
<th>Request ID</th>
<th>Property</th>
<th>Seeker</th>
<th>Email</th>
<th>Owner</th>
<th>Status</th>
<th>Date</th>
</tr>

<% if (rentalRequests != null && !rentalRequests.isEmpty()) {
    for (Map<String, Object> rental : rentalRequests) {

        String status = String.valueOf(rental.get("status"));
%>

<tr>

<td>#<%= rental.get("requestId") %></td>

<td><%= escapeHTML(rental.get("propertyTitle")) %></td>

<td><%= escapeHTML(rental.get("seekerName")) %></td>

<td><%= escapeHTML(rental.get("seekerEmail")) %></td>

<td><%= escapeHTML(rental.get("ownerName")) %></td>

<td>
<span class="badge <%= status %>">
<%= escapeHTML(status) %>
</span>
</td>

<td><%= escapeHTML(rental.get("createdAt")) %></td>

</tr>

<%
    }
} else {
%>

<tr>
<td colspan="7" class="empty">
No rental requests found.
</td>
</tr>

<% } %>

</table>

</div>

<p>
Agents can monitor rental requests. Owners remain responsible
for accepting or rejecting requests.
</p>

</div>

</div>

</body>
</html>