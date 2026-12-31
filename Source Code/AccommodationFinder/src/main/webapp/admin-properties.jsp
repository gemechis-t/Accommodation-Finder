<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Property" %>

<%
    if (session.getAttribute("userId") == null ||
            !"ADMIN".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Property> properties =
            (List<Property>) request.getAttribute("properties");

    String search = request.getAttribute("search") == null
            ? "" : (String) request.getAttribute("search");

    String city = request.getAttribute("city") == null
            ? "" : (String) request.getAttribute("city");

    String status = request.getAttribute("status") == null
            ? "" : (String) request.getAttribute("status");

    String result = request.getParameter("result");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Property Management</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="container">

    <% if ("success".equals(result)) { %>

        <div class="message success">
            Property successfully deactivated.
        </div>

    <% } else if ("failed".equals(result)) { %>

        <div class="message error">
            Property could not be deactivated. It may already be inactive.
        </div>

    <% } else if ("invalid".equals(result)) { %>

        <div class="message error">
            Invalid property ID.
        </div>

    <% } %>

    <h1>Property Management</h1>

    <a class="back"
       href="<%= request.getContextPath() %>/admin-dashboard.jsp">
        ← Back to Admin Dashboard
    </a>

    <form class="filters"
          method="get"
          action="<%= request.getContextPath() %>/admin/properties">

        <input type="text"
               name="search"
               placeholder="Search property title"
               value="<%= search %>">

        <input type="text"
               name="city"
               placeholder="Filter by city"
               value="<%= city %>">

        <select name="status">

            <option value="">All Statuses</option>

            <option value="AVAILABLE"
                <%= "AVAILABLE".equals(status) ? "selected" : "" %>>
                Available
            </option>

            <option value="RENTED"
                <%= "RENTED".equals(status) ? "selected" : "" %>>
                Rented
            </option>

            <option value="INACTIVE"
                <%= "INACTIVE".equals(status) ? "selected" : "" %>>
                Inactive
            </option>

        </select>

        <button type="submit">Search</button>

        <a href="<%= request.getContextPath() %>/admin/properties">
            Reset
        </a>

    </form>

    <%
        if (properties == null || properties.isEmpty()) {
    %>

        <div class="empty">
            <h3>No properties found.</h3>
        </div>

    <%
        } else {

            for (Property property : properties) {
    %>

        <div class="property-card">

            <div>

                <% if (property.getImagePath() != null &&
                        !property.getImagePath().trim().isEmpty()) { %>

                    <img class="property-image"
                         src="<%= request.getContextPath() %>/property-image/<%= property.getImagePath() %>"
                         alt="Property image">

                <% } else { %>

                    <div class="property-image"
                         style="background:#e5e7eb;display:flex;align-items:center;justify-content:center;">
                        No Image
                    </div>

                <% } %>

            </div>

            <div class="details">

                <h3><%= property.getTitle() %></h3>

                <p>
                    <strong>Property ID:</strong>
                    <%= property.getPropertyId() %>
                </p>

                <p>
                    <strong>Type:</strong>
                    <%= property.getPropertyType() %>
                </p>

                <p>
                    <strong>City:</strong>
                    <%= property.getCity() %>
                </p>

                <p>
                    <strong>Location:</strong>
                    <%= property.getLocation() %>
                </p>

                <p>
                    <strong>Price:</strong>
                    <%= property.getPrice() %>
                </p>

                <p>
                    <strong>Status:</strong>

                    <span class="status <%= property.getStatus() %>">
                        <%= property.getStatus() %>
                    </span>
                </p>

                <% if (!"INACTIVE".equals(property.getStatus())) { %>

                    <form method="post"
                          action="<%= request.getContextPath() %>/admin/deactivate-property"
                          onsubmit="return confirm('Are you sure you want to deactivate this property?');">

                        <input type="hidden"
                               name="propertyId"
                               value="<%= property.getPropertyId() %>">

                        <button type="submit"
                                class="deactivate-button">
                            Deactivate Property
                        </button>

                    </form>

                <% } else { %>

                    <p style="color:red;font-weight:bold;">
                        This property is inactive.
                    </p>

                <% } %>

            </div>

        </div>

    <%
            }
        }
    %>

    <a class="dashboard-button"
       href="<%= request.getContextPath() %>/admin-dashboard.jsp">
        Admin Dashboard
    </a>

</div>

</body>
</html>