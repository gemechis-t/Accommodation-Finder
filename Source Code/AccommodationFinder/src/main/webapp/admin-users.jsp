<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.User" %>

<%!
    public String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
%>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
        return;
    }

    List<User> users =
            (List<User>) request.getAttribute("users");

    String search =
            (String) request.getAttribute("search");

    String selectedRole =
            (String) request.getAttribute("selectedRole");

    String selectedStatus =
            (String) request.getAttribute("selectedStatus");

    if (selectedRole == null) selectedRole = "ALL";
    if (selectedStatus == null) selectedStatus = "ALL";

    String result = request.getParameter("result");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin User Management</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h1>Admin User Management</h1>
    <p>View, search, activate and deactivate user accounts.</p>
</header>

<div class="container">

    <div class="top-links">
        <a href="<%= request.getContextPath() %>/admin-dashboard.jsp">
            Admin Dashboard
        </a>

        <a href="<%= request.getContextPath() %>/logout">
            Logout
        </a>
    </div>

    <% if ("success".equals(result)) { %>
        <div class="message success">
            User account status updated successfully.
        </div>
    <% } else if ("failed".equals(result)) { %>
        <div class="message error">
            Could not update the account. The user may not exist or may be an administrator.
        </div>
    <% } else if ("invalid".equals(result)) { %>
        <div class="message error">
            Invalid user information or account status.
        </div>
    <% } else if ("self".equals(result)) { %>
        <div class="message error">
            You cannot deactivate your own administrator account.
        </div>
    <% } %>

    <div class="card">

        <h2>Search and Filter Users</h2>

        <form method="get"
              action="<%= request.getContextPath() %>/admin/users"
              class="filters">

            <input type="text"
                   name="search"
                   placeholder="Search name or email"
                   value="<%= escapeHtml(search) %>">

            <select name="role">

                <option value="ALL"
                    <%= "ALL".equals(selectedRole) ? "selected" : "" %>>
                    All Roles
                </option>

                <option value="SEEKER"
                    <%= "SEEKER".equals(selectedRole) ? "selected" : "" %>>
                    Seeker
                </option>

                <option value="OWNER"
                    <%= "OWNER".equals(selectedRole) ? "selected" : "" %>>
                    Owner
                </option>

                <option value="AGENT"
                    <%= "AGENT".equals(selectedRole) ? "selected" : "" %>>
                    Agent
                </option>

                <option value="ADMIN"
                    <%= "ADMIN".equals(selectedRole) ? "selected" : "" %>>
                    Admin
                </option>

            </select>

            <select name="status">

                <option value="ALL"
                    <%= "ALL".equals(selectedStatus) ? "selected" : "" %>>
                    All Statuses
                </option>

                <option value="ACTIVE"
                    <%= "ACTIVE".equals(selectedStatus) ? "selected" : "" %>>
                    Active
                </option>

                <option value="INACTIVE"
                    <%= "INACTIVE".equals(selectedStatus) ? "selected" : "" %>>
                    Inactive
                </option>

            </select>

            <button type="submit" class="search-btn">
                Search
            </button>

            <a href="<%= request.getContextPath() %>/admin/users"
               class="reset-btn">
                Reset
            </a>

        </form>

    </div>

    <div class="card">

        <h2>Registered Users</h2>

        <div class="table-wrapper">

            <table>

                <thead>
                <tr>
                    <th>ID</th>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Role</th>
                    <th>Account Status</th>
                    <th>Action</th>
                </tr>
                </thead>

                <tbody>

                <% if (users != null && !users.isEmpty()) { %>

                    <% for (User user : users) { %>

                        <tr>

                            <td><%= user.getUserId() %></td>

                            <td>
                                <%= escapeHtml(user.getFullName()) %>
                            </td>

                            <td>
                                <%= escapeHtml(user.getEmail()) %>
                            </td>

                            <td>
                                <%= escapeHtml(user.getPhone()) %>
                            </td>

                            <td>
                                <%= escapeHtml(user.getRole()) %>
                            </td>

                            <td>
                                <span class="badge
                                    <%= "ACTIVE".equals(user.getAccountStatus())
                                            ? "active" : "inactive" %>">

                                    <%= escapeHtml(user.getAccountStatus()) %>

                                </span>
                            </td>

                            <td>

                                <% if ("ADMIN".equals(user.getRole())) { %>

                                    <span class="admin-label">
                                        Protected Admin
                                    </span>

                                <% } else { %>

                                    <form method="post"
                                          action="<%= request.getContextPath() %>/admin/update-user-status"
                                          onsubmit="return confirm('Are you sure you want to change this account status?');">

                                        <input type="hidden"
                                               name="userId"
                                               value="<%= user.getUserId() %>">

                                        <% if ("ACTIVE".equals(user.getAccountStatus())) { %>

                                            <input type="hidden"
                                                   name="status"
                                                   value="INACTIVE">

                                            <button type="submit"
                                                    class="deactivate-btn">
                                                Deactivate
                                            </button>

                                        <% } else { %>

                                            <input type="hidden"
                                                   name="status"
                                                   value="ACTIVE">

                                            <button type="submit"
                                                    class="activate-btn">
                                                Activate
                                            </button>

                                        <% } %>

                                    </form>

                                <% } %>

                            </td>

                        </tr>

                    <% } %>

                <% } else { %>

                    <tr>
                        <td colspan="7" class="empty">
                            No users found.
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