<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Property" %>

<%
    if (session.getAttribute("userId") == null ||
        !"SEEKER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Property> favorites =
        (List<Property>) request.getAttribute("favorites");

    if (favorites == null) {
        favorites = new java.util.ArrayList<>();
    }

    String message =
        (String) session.getAttribute("favoriteMessage");

    session.removeAttribute("favoriteMessage");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Favorite Properties</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="container">

    <header>
        <h1>My Favorite Properties</h1>

        <nav>
            <a href="<%= request.getContextPath() %>/seeker-dashboard.jsp">Dashboard</a>
            <a href="<%= request.getContextPath() %>/seeker/properties">Browse Properties</a>
            <a href="<%= request.getContextPath() %>/logout">Logout</a>
        </nav>
    </header>

    <% if (message != null) { %>
        <div class="message">
            <%= message %>
        </div>
    <% } %>

    <h2>Saved Properties (<%= favorites.size() %>)</h2>

    <% if (favorites.isEmpty()) { %>

        <div class="empty">
            <h3>No favorite properties yet.</h3>
            <p>Browse available properties and save your favorites.</p>

            <a class="button details"
               href="<%= request.getContextPath() %>/seeker/properties">
                Browse Properties
            </a>
        </div>

    <% } else { %>

        <div class="property-list">

            <% for (Property property : favorites) { %>

                <div class="property-card">

                    <h3><%= property.getTitle() %></h3>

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

                    <p class="price">
                        <%= property.getPrice() %> ETB / month
                    </p>

                    <p>
                        <strong>Bedrooms:</strong>
                        <%= property.getBedrooms() %>
                    </p>

                    <p>
                        <strong>Bathrooms:</strong>
                        <%= property.getBathrooms() %>
                    </p>

                    <p>
                        <strong>Status:</strong>
                        <%= property.getStatus() %>
                    </p>

                    <a class="button details"
                       href="<%= request.getContextPath() %>/seeker/property-details?propertyId=<%= property.getPropertyId() %>">
                        View Details
                    </a>

                    <form action="<%= request.getContextPath() %>/seeker/remove-favorite"
                          method="post">

                        <input type="hidden"
                               name="propertyId"
                               value="<%= property.getPropertyId() %>">

                        <button type="submit" class="button remove">
                            Remove from Favorites
                        </button>

                    </form>

                </div>

            <% } %>

        </div>

    <% } %>

</div>

</body>
</html>