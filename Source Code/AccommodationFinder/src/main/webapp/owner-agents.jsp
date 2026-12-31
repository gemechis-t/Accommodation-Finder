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
        !"OWNER".equals(session.getAttribute("role"))) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

List<Map<String, Object>> agents =
        (List<Map<String, Object>>) request.getAttribute("agents");

List<Map<String, Object>> properties =
        (List<Map<String, Object>>) request.getAttribute("properties");

List<Map<String, Object>> assignments =
        (List<Map<String, Object>>) request.getAttribute("assignments");

String result = request.getParameter("result");
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<title>Manage Agents</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h2>Agent Management</h2>
    <a class="back"
       href="<%= request.getContextPath() %>/owner-dashboard.jsp">
        Back to Dashboard
    </a>
</header>

<div class="container">

<% if ("success".equals(result)) { %>
    <p class="success">Operation completed successfully.</p>
<% } else if ("failed".equals(result)) { %>
    <p class="error">Operation failed. Please check your information.</p>
<% } else if ("invalid".equals(result)) { %>
    <p class="error">Invalid assignment information.</p>
<% } %>

<div class="card">

<h2>Assign an Agent</h2>

<form method="post"
      action="<%= request.getContextPath() %>/owner/assign-agent">

<input type="hidden" name="action" value="assign">

<label>Select Property</label><br>

<select name="propertyId" required>

<option value="">Choose Property</option>

<% if (properties != null) {
    for (Map<String, Object> property : properties) {
        if (!"INACTIVE".equals(property.get("status"))) {
%>

<option value="<%= property.get("propertyId") %>">
    <%= escapeHTML(property.get("title")) %>
    - <%= escapeHTML(property.get("city")) %>
    (<%= escapeHTML(property.get("status")) %>)
</option>

<%
        }
    }
}
%>

</select>

<br>

<label>Select Agent</label><br>

<select name="agentId" required>

<option value="">Choose Agent</option>

<% if (agents != null) {
    for (Map<String, Object> agent : agents) {
%>

<option value="<%= agent.get("agentId") %>">
    <%= escapeHTML(agent.get("fullName")) %>
    - <%= escapeHTML(agent.get("email")) %>
</option>

<%
    }
}
%>

</select>

<br>

<button type="submit">Assign Agent</button>

</form>

</div>

<div class="card">

<h2>Agent Assignments</h2>

<div class="table-wrapper">

<table>

<thead>
<tr>
    <th>Property</th>
    <th>City</th>
    <th>Agent</th>
    <th>Email</th>
    <th>Assignment Status</th>
    <th>Action</th>
</tr>
</thead>

<tbody>

<% if (assignments != null && !assignments.isEmpty()) {
    for (Map<String, Object> assignment : assignments) {
        String status = String.valueOf(
                assignment.get("assignmentStatus"));
%>

<tr>

<td><%= escapeHTML(assignment.get("propertyTitle")) %></td>

<td><%= escapeHTML(assignment.get("city")) %></td>

<td><%= escapeHTML(assignment.get("agentName")) %></td>

<td><%= escapeHTML(assignment.get("agentEmail")) %></td>

<td>
<span class="badge <%= status %>">
    <%= status %>
</span>
</td>

<td>

<% if ("ACTIVE".equals(status)) { %>

<form method="post"
      action="<%= request.getContextPath() %>/owner/assign-agent"
      onsubmit="return confirm('Deactivate this agent assignment?');">

<input type="hidden" name="action" value="deactivate">

<input type="hidden"
       name="assignmentId"
       value="<%= assignment.get("assignmentId") %>">

<button type="submit">Deactivate</button>

</form>

<% } else { %>
Inactive
<% } %>

</td>

</tr>

<%
    }
} else {
%>

<tr>
<td colspan="6">No agent assignments found.</td>
</tr>

<% } %>

</tbody>
</table>

</div>
</div>

</div>

</body>
</html>