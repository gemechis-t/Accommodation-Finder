<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.accommodation.model.Property" %>

<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Property> properties =
            (List<Property>) request.getAttribute("properties");

    if (properties == null) {
        properties = new java.util.ArrayList<>();
    }

    Map<Integer, Double> averageRatings =
            (Map<Integer, Double>) request.getAttribute("averageRatings");

    Map<Integer, Integer> reviewCounts =
            (Map<Integer, Integer>) request.getAttribute("reviewCounts");

    String city = request.getAttribute("city") != null
            ? (String) request.getAttribute("city") : "";

    String propertyType = request.getAttribute("propertyType") != null
            ? (String) request.getAttribute("propertyType") : "";

    String minPrice = request.getAttribute("minPrice") != null
            ? (String) request.getAttribute("minPrice") : "";

    String maxPrice = request.getAttribute("maxPrice") != null
            ? (String) request.getAttribute("maxPrice") : "";

    String bedrooms = request.getAttribute("bedrooms") != null
            ? (String) request.getAttribute("bedrooms") : "";

    String filterError = (String) request.getAttribute("filterError");

    String favoriteMessage =
            (String) session.getAttribute("favoriteMessage");

    String inquiryMessage =
            (String) session.getAttribute("inquiryMessage");

    session.removeAttribute("favoriteMessage");
    session.removeAttribute("inquiryMessage");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Available Properties</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="container">

    <header>
        <h1>Available Properties</h1>

        <nav>
            <a href="<%= request.getContextPath() %>/seeker-dashboard.jsp">
                Dashboard
            </a>

            <a href="<%= request.getContextPath() %>/seeker/favorites">
                My Favorites
            </a>

            <a href="<%= request.getContextPath() %>/seeker/my-inquiries">
                My Inquiries
            </a>

            <a href="<%= request.getContextPath() %>/logout">
                Logout
            </a>
        </nav>
    </header>

    <p>Find accommodation that matches your needs.</p>

    <% if (favoriteMessage != null) { %>
        <div class="message success">
            <%= favoriteMessage %>
        </div>
    <% } %>

    <% if (inquiryMessage != null) { %>
        <div class="message success">
            <%= inquiryMessage %>
        </div>
    <% } %>

    <% if (filterError != null) { %>
        <div class="message error">
            <%= filterError %>
        </div>
    <% } %>

    <div class="filter-box">

        <h2>Search and Filter Properties</h2>

        <form action="<%= request.getContextPath() %>/seeker/properties"
              method="get">

            <div class="filter-form">

                <div>
                    <label>City</label>
                    <input type="text"
                           name="city"
                           placeholder="Enter city"
                           value="<%= city %>">
                </div>

                <div>
                    <label>Property Type</label>

                    <select name="propertyType">
                        <option value="">All Types</option>

                        <option value="HOUSE"
                            <%= "HOUSE".equals(propertyType) ? "selected" : "" %>>
                            House
                        </option>

                        <option value="APARTMENT"
                            <%= "APARTMENT".equals(propertyType) ? "selected" : "" %>>
                            Apartment
                        </option>

                        <option value="ROOM"
                            <%= "ROOM".equals(propertyType) ? "selected" : "" %>>
                            Room
                        </option>

                        <option value="VILLA"
                            <%= "VILLA".equals(propertyType) ? "selected" : "" %>>
                            Villa
                        </option>
                    </select>
                </div>

                <div>
                    <label>Minimum Price</label>
                    <input type="number"
                           name="minPrice"
                           min="0"
                           step="0.01"
                           placeholder="Minimum price"
                           value="<%= minPrice %>">
                </div>

                <div>
                    <label>Maximum Price</label>
                    <input type="number"
                           name="maxPrice"
                           min="0"
                           step="0.01"
                           placeholder="Maximum price"
                           value="<%= maxPrice %>">
                </div>

                <div>
                    <label>Minimum Bedrooms</label>
                    <input type="number"
                           name="bedrooms"
                           min="0"
                           placeholder="Bedrooms"
                           value="<%= bedrooms %>">
                </div>

            </div>

            <button type="submit" class="search-button">
                Search
            </button>

            <a href="<%= request.getContextPath() %>/seeker/properties"
               class="button clear-button">
                Clear Filters
            </a>

        </form>

    </div>

    <h2>Search Results (<%= properties.size() %>)</h2>

    <% if (properties.isEmpty()) { %>

        <div class="empty">
            <h3>No available properties found.</h3>
            <p>Try changing your search filters or check again later.</p>
        </div>

    <% } else { %>

        <div class="property-list">

            <% for (Property property : properties) {

                int propertyId = property.getPropertyId();

                double averageRating = averageRatings != null &&
                        averageRatings.containsKey(propertyId)
                        ? averageRatings.get(propertyId) : 0.0;

                int reviewCount = reviewCounts != null &&
                        reviewCounts.containsKey(propertyId)
                        ? reviewCounts.get(propertyId) : 0;

                int fullStars = (int) Math.round(averageRating);

                if (fullStars < 0) {
                    fullStars = 0;
                }

                if (fullStars > 5) {
                    fullStars = 5;
                }
            %>

                <div class="property-card">

                    <% if (property.getImagePath() != null &&
                            !property.getImagePath().trim().isEmpty()) { %>

                        <img
                            class="property-image"
                            src="<%= request.getContextPath() %>/property-image/<%= property.getImagePath() %>"
                            alt="Image of <%= property.getTitle() %>"
                            loading="lazy"
                        >

                    <% } else { %>

                        <div class="image-placeholder">
                            No property image available
                        </div>

                    <% } %>

                    <div class="property-content">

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

                        <div class="rating-box">

                            <% if (reviewCount > 0) { %>

                                <div class="rating-stars">
                                    <%= "★".repeat(fullStars) %><%= "☆".repeat(5 - fullStars) %>
                                </div>

                                <p class="rating-number">
                                    <%= String.format("%.1f", averageRating) %> / 5
                                </p>

                                <p class="review-count">
                                    Based on <%= reviewCount %>
                                    review<%= reviewCount == 1 ? "" : "s" %>
                                </p>

                            <% } else { %>

                                <p class="no-rating">
                                    No reviews yet. Be the first to review!
                                </p>

                            <% } %>

                        </div>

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
                            <strong>Description:</strong>
                            <%= property.getDescription() %>
                        </p>

                        <a class="button details-button"
                           href="<%= request.getContextPath() %>/seeker/property-details?propertyId=<%= propertyId %>">
                            View Details
                        </a>

                        <form class="favorite-form"
                              action="<%= request.getContextPath() %>/seeker/add-favorite"
                              method="post">

                            <input type="hidden"
                                   name="propertyId"
                                   value="<%= propertyId %>">

                            <button type="submit" class="favorite-button">
                                ♥ Add to Favorites
                            </button>

                        </form>

                    </div>

                </div>

            <% } %>

        </div>

    <% } %>

</div>

</body>
</html>