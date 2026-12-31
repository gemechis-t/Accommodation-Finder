<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.accommodation.model.Property" %>

<%
if (session.getAttribute("userId") == null ||
        !"OWNER".equals(session.getAttribute("role"))) {
    response.sendRedirect(request.getContextPath() + "/login.jsp");
    return;
}

List<Property> properties =
        (List<Property>) request.getAttribute("properties");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Properties - Accommodation Finder</title>

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">

    <script>
        function confirmDelete() {
            return confirm(
                "Are you sure you want to deactivate this property? It will no longer be available to seekers."
            );
        }

        function confirmImageDelete() {
            return confirm(
                "Are you sure you want to remove this property's image?"
            );
        }
    </script>
</head>

<body>

<div class="navbar">
    <h2>Accommodation Finder</h2>
</div>

<div class="container">

    <h1>My Properties</h1>

    <p>
        Welcome,
        <%= session.getAttribute("fullName") %>
    </p>

    <a class="back"
       href="${pageContext.request.contextPath}/owner-dashboard.jsp">
        ← Back to Dashboard
    </a>

    <br>

    <a class="button"
       href="${pageContext.request.contextPath}/owner/add-property">
        + Add New Property
    </a>

    <hr>

    <% if ("true".equals(request.getParameter("success"))) { %>
        <div class="message success">
            Property successfully registered!
        </div>
    <% } %>

    <% if ("true".equals(request.getParameter("updated"))) { %>
        <div class="message success">
            Property successfully updated!
        </div>
    <% } %>

    <% if ("true".equals(request.getParameter("deleted"))) { %>
        <div class="message success">
            Property successfully deactivated!
            It is no longer available to seekers.
        </div>
    <% } %>

    <% if ("true".equals(request.getParameter("deleteError"))) { %>
        <div class="message error">
            Unable to deactivate property. Please try again.
        </div>
    <% } %>

    <% if ("true".equals(request.getParameter("imageDeleted"))) { %>
        <div class="message success">
            Property image successfully removed!
        </div>
    <% } %>

    <% if ("true".equals(request.getParameter("imageDeleteError"))) { %>
        <div class="message error">
            Unable to remove property image. Please try again.
        </div>
    <% } %>

    <% if (properties == null || properties.isEmpty()) { %>

        <div class="empty">
            <h2>No Properties Found</h2>
            <p>You haven't registered any properties yet.</p>

            <a class="button"
               href="${pageContext.request.contextPath}/owner/add-property">
                Register Your First Property
            </a>
        </div>

    <% } else { %>

        <h2>Total Properties: <%= properties.size() %></h2>

        <% for (Property property : properties) { %>

            <div class="property-card">

                <h2><%= property.getTitle() %></h2>

                <% if (property.getImagePath() != null &&
                        !property.getImagePath().trim().isEmpty()) { %>

                    <img class="property-image"
                         src="${pageContext.request.contextPath}/property-image/<%= property.getImagePath() %>"
                         alt="Property image">

                <% } else { %>

                    <p>No property image uploaded.</p>

                <% } %>

                <p>
                    <strong>Property ID:</strong>
                    <%= property.getPropertyId() %>
                </p>

                <p>
                    <strong>Type:</strong>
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

                <p class="price">
                    ETB <%= property.getPrice() %> / Month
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

                <p>
                    <strong>Status:</strong>

                    <% if ("INACTIVE".equals(property.getStatus())) { %>

                        <span class="inactive-status">
                            INACTIVE
                        </span>

                    <% } else { %>

                        <span class="status">
                            <%= property.getStatus() %>
                        </span>

                    <% } %>
                </p>

                <div class="actions">

                    <a class="button edit-button"
                       href="${pageContext.request.contextPath}/owner/edit-property?propertyId=<%= property.getPropertyId() %>">
                        Edit Property
                    </a>

                    <% if (property.getImagePath() != null &&
                            !property.getImagePath().trim().isEmpty()) { %>

                        <form action="${pageContext.request.contextPath}/owner/delete-property-image"
                              method="post"
                              onsubmit="return confirmImageDelete();">

                            <input type="hidden"
                                   name="propertyId"
                                   value="<%= property.getPropertyId() %>">

                            <button type="submit"
                                    class="image-delete-button">
                                Delete Image
                            </button>

                        </form>

                    <% } %>

                    <% if (!"INACTIVE".equals(property.getStatus())) { %>

                        <form action="${pageContext.request.contextPath}/owner/delete-property"
                              method="post"
                              onsubmit="return confirmDelete();">

                            <input type="hidden"
                                   name="propertyId"
                                   value="<%= property.getPropertyId() %>">

                            <button type="submit" class="delete-button">
                                Deactivate Property
                            </button>

                        </form>

                    <% } else { %>

                        <span class="inactive-status">
                            Property Deactivated
                        </span>

                    <% } %>

                </div>

            </div>

        <% } %>

    <% } %>

</div>

</body>
</html>