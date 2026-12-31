<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.RentalRequest" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>

<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<RentalRequest> rentalRequests =
            (List<RentalRequest>) request.getAttribute("rentalRequests");

    if (rentalRequests == null) {
        rentalRequests = new java.util.ArrayList<>();
    }

    NumberFormat currencyFormat = NumberFormat.getNumberInstance(Locale.US);
    currencyFormat.setMinimumFractionDigits(2);
    currencyFormat.setMaximumFractionDigits(2);
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Rental History</title>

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

    <h1>My Rental History</h1>

    <p>View all your rental applications and their current status.</p>

    <h3>Total Requests: <%= rentalRequests.size() %></h3>

    <% if (rentalRequests.isEmpty()) { %>

        <div class="empty-message">
            <h2>No Rental History</h2>
            <p>You have not submitted any rental requests yet.</p>
        </div>

    <% } else { %>

        <% for (RentalRequest rentalRequest : rentalRequests) { %>

            <div class="request-card">

                <h2>
                    <%= rentalRequest.getPropertyTitle() != null
                            ? rentalRequest.getPropertyTitle()
                            : "Property #" + rentalRequest.getPropertyId() %>
                </h2>

                <div class="property-details">

                    <p>
                        <strong>Property ID:</strong>
                        <%= rentalRequest.getPropertyId() %>
                    </p>

                    <p>
                        <strong>Property Type:</strong>
                        <%= rentalRequest.getPropertyType() != null
                                ? rentalRequest.getPropertyType()
                                : "Not available" %>
                    </p>

                    <p>
                        <strong>Location:</strong>
                        <%= rentalRequest.getLocation() != null
                                ? rentalRequest.getLocation()
                                : "Not available" %>,
                        <%= rentalRequest.getCity() != null
                                ? rentalRequest.getCity()
                                : "Not available" %>
                    </p>

                    <p class="price">
                        Monthly Price:
                        <%= rentalRequest.getMonthlyPrice() != null
                                ? currencyFormat.format(
                                    rentalRequest.getMonthlyPrice()
                                  ) + " ETB"
                                : "Not available" %>
                    </p>

                    <p>
                        <strong>Bedrooms:</strong>
                        <%= rentalRequest.getBedrooms() %>
                    </p>

                    <p>
                        <strong>Bathrooms:</strong>
                        <%= rentalRequest.getBathrooms() %>
                    </p>

                </div>

                <p>
                    <strong>Request ID:</strong>
                    <%= rentalRequest.getRequestId() %>
                </p>

                <p>
                    <strong>Submitted:</strong>
                    <%= rentalRequest.getCreatedAt() %>
                </p>

                <p>
                    <strong>Your Message:</strong><br>

                    <%= rentalRequest.getMessage() == null ||
                            rentalRequest.getMessage().trim().isEmpty()
                            ? "No message provided."
                            : rentalRequest.getMessage() %>
                </p>

                <p>
                    <strong>Status:</strong>

                    <% if ("PENDING".equals(rentalRequest.getStatus())) { %>

                        <span class="status pending">PENDING</span>

                    <% } else if ("ACCEPTED".equals(rentalRequest.getStatus())) { %>

                        <span class="status accepted">ACCEPTED</span>

                    <% } else if ("REJECTED".equals(rentalRequest.getStatus())) { %>

                        <span class="status rejected">REJECTED</span>

                    <% } else { %>

                        <span class="status">
                            <%= rentalRequest.getStatus() %>
                        </span>

                    <% } %>
                </p>

            </div>

        <% } %>

    <% } %>

    <a class="back-button"
       href="<%= request.getContextPath() %>/seeker-dashboard.jsp">
        Back to Dashboard
    </a>

</div>

</body>
</html>