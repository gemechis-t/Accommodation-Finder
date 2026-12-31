<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Review" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<Review> reviews =
            (List<Review>) request.getAttribute("reviews");

    if (reviews == null) {
        reviews = new java.util.ArrayList<>();
    }

    double totalRating = 0;

    for (Review review : reviews) {
        totalRating += review.getRating();
    }

    double averageRating = reviews.isEmpty()
            ? 0.0
            : totalRating / reviews.size();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Property Reviews</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h1>Property Reviews</h1>
    <p>See what seekers think about your properties</p>
</header>

<nav>
    <a href="<%= request.getContextPath() %>/owner-dashboard.jsp">Dashboard</a>
    <a href="<%= request.getContextPath() %>/owner/my-properties">My Properties</a>
    <a href="<%= request.getContextPath() %>/owner/my-inquiries">Received Inquiries</a>
    <a href="<%= request.getContextPath() %>/logout">Logout</a>
</nav>

<div class="container">

    <a class="back-button"
       href="<%= request.getContextPath() %>/owner-dashboard.jsp">
        Back to Dashboard
    </a>

    <div class="summary">

        <h2>Overall Feedback</h2>

        <div class="average">
            <%= String.format("%.1f", averageRating) %> / 5.0
        </div>

        <p>Total Reviews: <strong><%= reviews.size() %></strong></p>

        <p>
            Average rating across all reviews received for your properties.
        </p>

    </div>

    <h2>Reviews from Seekers</h2>

    <% if (reviews.isEmpty()) { %>

        <div class="empty">
            <h3>No Reviews Yet</h3>
            <p>You have not received any property reviews yet.</p>
        </div>

    <% } else { %>

        <% for (Review review : reviews) { %>

            <div class="review-card">

                <div class="property-title">
                    <%= review.getPropertyTitle() == null
                            ? "Property"
                            : review.getPropertyTitle() %>
                </div>

                <p>
                    <strong>Reviewer:</strong>
                    <%= review.getUserName() == null
                            ? "Unknown"
                            : review.getUserName() %>
                </p>

                <div class="stars">
                    <% for (int i = 1; i <= 5; i++) { %>
                        <%= i <= review.getRating() ? "★" : "☆" %>
                    <% } %>

                    (<%= review.getRating() %>/5)
                </div>

                <div class="review-message">
                    <strong>Comment:</strong><br>

                    <%= review.getReviewText() == null
                            ? "No written comment."
                            : review.getReviewText() %>
                </div>

                <div class="review-date">
                    Submitted:
                    <%= review.getCreatedAt() == null
                            ? "Date unavailable"
                            : review.getCreatedAt() %>
                </div>

            </div>

        <% } %>

    <% } %>

</div>

<footer>
    Universal Accommodation Finder and Rental Management System
</footer>

</body>
</html>