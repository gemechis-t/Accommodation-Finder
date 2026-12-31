<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.RentalRequest" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    List<RentalRequest> rentalRequests =
            (List<RentalRequest>) request.getAttribute("rentalRequests");

    if (rentalRequests == null) {
        rentalRequests = new java.util.ArrayList<>();
    }

    String updated = request.getParameter("updated");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rental Requests</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<header>
    <h2>Accommodation Finder</h2>

    <nav>
        <a href="<%= request.getContextPath() %>/owner-dashboard.jsp">
            Dashboard
        </a>

        <a href="<%= request.getContextPath() %>/logout">
            Logout
        </a>
    </nav>
</header>

<div class="container">

    <h1>Incoming Rental Requests</h1>

    <p>Manage rental applications submitted for your properties.</p>

    <% if ("true".equals(updated)) { %>
        <div class="success-message">
            Rental request status updated successfully!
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
                You have not received any rental requests.
                They will appear here when seekers apply for your properties.
            </p>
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
                    <strong>Seeker ID:</strong>
                    <%= rentalRequest.getSeekerId() %>
                </p>

                <p>
                    <strong>Message from Seeker:</strong><br>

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
                    <strong>Status:</strong>

                    <% if ("PENDING".equals(rentalRequest.getStatus())) { %>
                        <span class="status pending">PENDING</span>

                    <% } else if ("ACCEPTED".equals(rentalRequest.getStatus())) { %>
                        <span class="status accepted">ACCEPTED</span>

                    <% } else if ("REJECTED".equals(rentalRequest.getStatus())) { %>
                        <span class="status rejected">REJECTED</span>
                    <% } %>
                </p>

                <% if ("PENDING".equals(rentalRequest.getStatus())) { %>

                    <div class="actions">

                        <form method="post"
                              action="<%= request.getContextPath() %>/owner/update-rental-request">

                            <input type="hidden"
                                   name="requestId"
                                   value="<%= rentalRequest.getRequestId() %>">

                            <input type="hidden"
                                   name="status"
                                   value="ACCEPTED">

                            <button type="submit" class="accept-button">
                                Accept Request
                            </button>

                        </form>

                        <form method="post"
                              action="<%= request.getContextPath() %>/owner/update-rental-request">

                            <input type="hidden"
                                   name="requestId"
                                   value="<%= rentalRequest.getRequestId() %>">

                            <input type="hidden"
                                   name="status"
                                   value="REJECTED">

                            <button type="submit" class="reject-button">
                                Reject Request
                            </button>

                        </form>

                    </div>

                <% } %>

            </div>

        <% } %>

    <% } %>

</div>

</body>
</html>