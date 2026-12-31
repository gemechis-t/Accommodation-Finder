<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="com.accommodation.model.RentalRequest" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
        return;
    }

    List<RentalRequest> rentalRequests =
            (List<RentalRequest>) request.getAttribute("rentalRequests");

    if (rentalRequests == null) {
        rentalRequests = new ArrayList<>();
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
    <title>Owner Rental History</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="container">

    <h1>Owner Rental History</h1>

    <p>View rental requests, property information, and seeker contact details.</p>

    <h3>Total Rental Requests: <%= rentalRequests.size() %></h3>

    <% if (rentalRequests.isEmpty()) { %>

        <div class="empty">
            <h2>No Rental History</h2>
            <p>You have not received any rental requests yet.</p>
        </div>

    <% } else { %>

        <% for (RentalRequest rentalRequest : rentalRequests) { %>

            <div class="request-card">

                <h2>
                    <%= rentalRequest.getPropertyTitle() != null
                            ? rentalRequest.getPropertyTitle()
                            : "Property #" + rentalRequest.getPropertyId() %>
                </h2>

                <div class="section">

                    <h3>Property Information</h3>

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

                <div class="section">

                    <h3>Seeker Information</h3>

                    <p>
                        <strong>Seeker ID:</strong>
                        <%= rentalRequest.getSeekerId() %>
                    </p>

                    <p>
                        <strong>Full Name:</strong>
                        <%= rentalRequest.getSeekerName() != null
                                ? rentalRequest.getSeekerName()
                                : "Not available" %>
                    </p>

                    <p>
                        <strong>Email:</strong>
                        <%= rentalRequest.getSeekerEmail() != null
                                ? rentalRequest.getSeekerEmail()
                                : "Not available" %>
                    </p>

                    <p>
                        <strong>Phone:</strong>
                        <%= rentalRequest.getSeekerPhone() != null &&
                                !rentalRequest.getSeekerPhone().trim().isEmpty()
                                ? rentalRequest.getSeekerPhone()
                                : "Not available" %>
                    </p>

                </div>

                <div class="section">

                    <h3>Rental Request Information</h3>

                    <p>
                        <strong>Request ID:</strong>
                        <%= rentalRequest.getRequestId() %>
                    </p>

                    <p>
                        <strong>Message:</strong><br>

                        <%= rentalRequest.getMessage() == null ||
                                rentalRequest.getMessage().trim().isEmpty()
                                ? "No message provided."
                                : rentalRequest.getMessage() %>
                    </p>

                    <p>
                        <strong>Date Submitted:</strong>
                        <%= rentalRequest.getCreatedAt() != null
                                ? rentalRequest.getCreatedAt()
                                : "Not available" %>
                    </p>

                    <p>
                        <strong>Status:</strong>

                        <% if ("PENDING".equals(rentalRequest.getStatus())) { %>

                            <span class="status PENDING">PENDING</span>

                        <% } else if ("ACCEPTED".equals(rentalRequest.getStatus())) { %>

                            <span class="status ACCEPTED">ACCEPTED</span>

                        <% } else if ("REJECTED".equals(rentalRequest.getStatus())) { %>

                            <span class="status REJECTED">REJECTED</span>

                        <% } else { %>

                            <span class="status">
                                <%= rentalRequest.getStatus() != null
                                        ? rentalRequest.getStatus()
                                        : "UNKNOWN" %>
                            </span>

                        <% } %>
                    </p>

                </div>

            </div>

        <% } %>

    <% } %>

    <a class="back-button"
       href="<%= request.getContextPath() %>/owner-dashboard.jsp">
        Back to