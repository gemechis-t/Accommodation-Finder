<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.RentalRequest" %>

<%
    if (session.getAttribute("userId") == null ||
            !"SEEKER".equals(session.getAttribute("role"))) {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
        return;
    }

    List<RentalRequest> rentalRequests =
            (List<RentalRequest>) request.getAttribute("rentalRequests");

    if (rentalRequests == null) {
        rentalRequests = new java.util.ArrayList<>();
    }

    String statusMessage = request.getParameter("submitted");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Rental Requests</title>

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

    <h1>My Rental Requests</h1>

    <p>Track the status of your property rental applications.</p>

    <% if ("true".equals(statusMessage)) { %>

        <div class="success-message">
            Your rental request was submitted successfully!
        </div>

    <% } %>

    <p>
        <strong>Total Requests:</strong>
        <%= rentalRequests.size() %>
    </p>

    <% if (rentalRequests.isEmpty()) { %>

        <div class="empty-message">

            <h2>No Rental Requests Yet</h2>

            <p>
                You have not submitted any rental requests.
                Browse available properties to get started.
            </p>

            <a class="button"
               href="<%= request.getContextPath() %>/seeker/properties">
                Browse Properties
            </a>

        </div>

    <% } else { %>

        <% for (RentalRequest rentalRequest : rentalRequests) { %>

            <div class="request-card">

                <h2>
                    Rental Request #<%= rentalRequest.getRequestId() %>
                </h2>

                <p>
                    <strong>Property ID:</strong>
                    <%= rentalRequest.getPropertyId() %>
                </p>

                <p>
                    <strong>Your Message:</strong><br>
                    <%= rentalRequest.getMessage() == null ||
                            rentalRequest.getMessage().trim().isEmpty()
                            ? "No message provided."
                            : rentalRequest.getMessage() %>
                </p>

                <p>
                    <strong>Submitted:</strong>
                    <%= rentalRequest.getCreatedAt() %>
                </p>

                <p>
                    <strong>Request Status:</strong>

                    <% if ("PENDING".equals(rentalRequest.getStatus())) { %>

                        <span class="status pending">PENDING</span>

                    <% } else if ("ACCEPTED".equals(rentalRequest.getStatus())) { %>

                        <span class="status accepted">ACCEPTED</span>

                    <% } else if ("REJECTED".equals(rentalRequest.getStatus())) { %>

                        <span class="status rejected">REJECTED</span>

                    <% } %>

                </p>

            </div>

        <% } %>

    <% } %>

</div>

</body>
</html>