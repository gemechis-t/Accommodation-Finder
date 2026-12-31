<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Property" %>
<%@ page import="com.accommodation.model.Review" %>

<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Property property =
            (Property) request.getAttribute("property");

    if (property == null) {
        response.sendRedirect(
                request.getContextPath() + "/seeker/properties"
        );
        return;
    }

    List<Review> reviews =
            (List<Review>) request.getAttribute("reviews");

    Double averageRating =
            (Double) request.getAttribute("averageRating");

    Integer reviewCount =
            (Integer) request.getAttribute("reviewCount");

    Boolean hasReviewed =
            (Boolean) request.getAttribute("hasReviewed");

    String reviewMessage =
            (String) request.getAttribute("reviewMessage");

    if (averageRating == null) averageRating = 0.0;
    if (reviewCount == null) reviewCount = 0;
    if (hasReviewed == null) hasReviewed = false;
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Property Details - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h2>Accommodation Finder</h2>

    <nav>
        <a href="<%= request.getContextPath() %>/seeker-dashboard.jsp">
            Dashboard
        </a>

        <a href="<%= request.getContextPath() %>/logout">
            Logout
        </a>
    </nav>
</header>

<div class="container">

    <a class="back-link"
       href="<%= request.getContextPath() %>/seeker/properties">
        &larr; Back to Available Properties
    </a>

    <div class="property-box">

        <h1><%= property.getTitle() %></h1>

        <% if (property.getImagePath() != null &&
                !property.getImagePath().trim().isEmpty()) { %>

            <img
                class="property-image"
                src="<%= request.getContextPath() %>/property-image/<%= property.getImagePath() %>"
                alt="Property image">

        <% } else { %>

            <div class="image-placeholder">
                No property image available
            </div>

        <% } %>

        <div class="price">
            ETB <%= property.getPrice() %> / month
        </div>

        <div class="info">

            <p>
                <strong>Property ID:</strong>
                <%= property.getPropertyId() %>
            </p>

            <p>
                <strong>Property Type:</strong>
                <%= property.getPropertyType() %>
            </p>

            <p>
                <strong>Location:</strong>
                <%= property.getLocation() %>
            </p>

            <p>
                <strong>City:</strong>
                <%= property.getCity() %>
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
                <strong>Description:</strong><br>
                <span class="description"><%= property.getDescription() %></span>
            </p>

            <p>
                <strong>Status:</strong>
                <span class="status">
                    <%= property.getStatus() %>
                </span>
            </p>

        </div>
    </div>

    <div class="review-box">

        <h2>Property Ratings and Reviews</h2>

        <div class="rating-summary">

            <div class="average-rating">
                <%= String.format("%.1f", averageRating) %> / 5
            </div>

            <div class="stars">
                <%
                    int roundedRating = (int) Math.round(averageRating);

                    for (int i = 1; i <= 5; i++) {
                        if (i <= roundedRating) {
                %>
                    ★
                <%
                        } else {
                %>
                    ☆
                <%
                        }
                    }
                %>
            </div>

            <p>
                Based on <strong><%= reviewCount %></strong>
                review(s).
            </p>

        </div>

        <% if (reviewMessage != null) { %>
            <div class="review-message">
                <%= reviewMessage %>
            </div>
        <% } %>

        <h2>Write Your Review</h2>

        <% if (hasReviewed) { %>

            <div class="already-reviewed">
                You have already reviewed this property.
                Thank you for sharing your experience!
            </div>

        <% } else { %>

            <form method="post"
                  action="<%= request.getContextPath() %>/seeker/submit-review">

                <input type="hidden"
                       name="propertyId"
                       value="<%= property.getPropertyId() %>">

                <label for="rating">Select Your Rating</label>

                <select id="rating" name="rating" required>
                    <option value="">Choose a rating</option>
                    <option value="5">★★★★★ - Excellent (5)</option>
                    <option value="4">★★★★ - Very Good (4)</option>
                    <option value="3">★★★ - Good (3)</option>
                    <option value="2">★★ - Fair (2)</option>
                    <option value="1">★ - Poor (1)</option>
                </select>

                <label for="reviewText">Write Your Review</label>

                <textarea
                    id="reviewText"
                    name="reviewText"
                    maxlength="2000"
                    required
                    placeholder="Share your experience about this property..."></textarea>

                <button type="submit">Submit Review</button>

            </form>

        <% } %>

        <hr style="margin: 30px 0;">

        <h2>Customer Reviews</h2>

        <% if (reviews != null && !reviews.isEmpty()) { %>

            <% for (Review review : reviews) { %>

                <div class="review-card">

                    <h3><%= review.getUserName() %></h3>

                    <div class="stars">
                        <%
                            for (int i = 1; i <= 5; i++) {
                                if (i <= review.getRating()) {
                        %>
                            ★
                        <%
                                } else {
                        %>
                            ☆
                        <%
                                }
                            }
                        %>
                    </div>

                    <p><%= review.getReviewText() %></p>

                    <div class="review-date">
                        Posted: <%= review.getCreatedAt() %>
                    </div>

                </div>

            <% } %>

        <% } else { %>

            <p class="no-reviews">
                No reviews have been submitted for this property yet.
                Be the first to share your experience!
            </p>

        <% } %>

    </div>

    <div class="request-box">

        <h2>Request This Property</h2>

        <p>
            Interested in renting this property?
            Submit a rental request to the property owner.
        </p>

        <form method="post"
              action="<%= request.getContextPath() %>/seeker/create-rental-request">

            <input type="hidden"
                   name="propertyId"
                   value="<%= property.getPropertyId() %>">

            <label for="rentalMessage">
                Message to Property Owner
            </label>

            <textarea
                id="rentalMessage"
                name="message"
                maxlength="2000"
                required
                placeholder="Hello, I am interested in renting this property. Please contact me with more information."></textarea>

            <button type="submit">Submit Rental Request</button>

        </form>

    </div>

    <div class="inquiry-box">

        <h2>Contact Property Owner</h2>

        <p>
            Do you have questions about this property?
            Send an inquiry to the owner.
        </p>

        <form method="post"
              action="<%= request.getContextPath() %>/seeker/send-inquiry">

            <input type="hidden"
                   name="propertyId"
                   value="<%= property.getPropertyId() %>">

            <label for="inquiryMessage">Your Inquiry</label>

            <textarea
                id="inquiryMessage"
                name="message"
                maxlength="5000"
                required
                placeholder="Hello, I am interested in this property. I would like to know more information..."></textarea>

            <button type="submit" class="inquiry-button">
                Send Inquiry
            </button>

        </form>

    </div>

    <!-- REPORT PROPERTY SECTION -->

    <div class="report-box">

        <h2>Report This Property</h2>

        <p>
            Is this property suspicious, misleading, or potentially fraudulent?
            You can report it to our administration team.
        </p>

        <% String reportStatus = request.getParameter("reportStatus"); %>

        <% if ("success".equals(reportStatus)) { %>

            <div class="report-message">
                Your report has been submitted successfully.
            </div>

        <% } else if ("failed".equals(reportStatus)) { %>

            <div class="report-error">
                Unable to submit your report. The property may no longer be available.
            </div>

        <% } else if ("invalid".equals(reportStatus)) { %>

            <div class="report-error">
                Please provide a valid reason between 10 and 2000 characters.
            </div>

        <% } %>

        <form method="post"
              action="<%= request.getContextPath() %>/seeker/report-property">

            <input type="hidden"
                   name="propertyId"
                   value="<%= property.getPropertyId() %>">

            <label for="reason">Reason for Reporting</label>

            <textarea
                id="reason"
                name="reason"
                minlength="10"
                maxlength="2000"
                required
                placeholder="Explain why you are reporting this property..."></textarea>

            <button type="submit" class="report-button">
                Report Property
            </button>

        </form>

    </div>

</div>

</body>
</html>