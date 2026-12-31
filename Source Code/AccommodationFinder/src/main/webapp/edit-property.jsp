<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.accommodation.model.Property" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    Property property =
            (Property) request.getAttribute("property");

    if (property == null) {
        response.sendRedirect(
                request.getContextPath() + "/owner/my-properties"
        );
        return;
    }

    String error = (String) request.getAttribute("error");

    String contextPath = request.getContextPath();

    String imagePath = property.getImagePath();
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Edit Property - Accommodation Finder</title>

    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>

<body>

<div class="container">

    <h1>Edit Property</h1>

    <p class="subtitle">
        Update your property information and optionally replace its image.
    </p>

    <% if (error != null) { %>
        <div class="error">
            <%= error %>
        </div>
    <% } %>

    <form action="<%= contextPath %>/owner/edit-property"
          method="POST"
          enctype="multipart/form-data">

        <input type="hidden"
               name="propertyId"
               value="<%= property.getPropertyId() %>">

        <div class="form-group">
            <label for="title">Property Title</label>

            <input type="text"
                   id="title"
                   name="title"
                   maxlength="150"
                   value="<%= property.getTitle() %>"
                   required>
        </div>

        <div class="form-group">
            <label for="description">Description</label>

            <textarea id="description"
                      name="description"
                      maxlength="3000"
                      required><%= property.getDescription() %></textarea>
        </div>

        <div class="form-group">
            <label for="propertyType">Property Type</label>

            <select id="propertyType"
                    name="propertyType"
                    required>

                <option value="HOUSE"
                    <%= "HOUSE".equals(property.getPropertyType()) ? "selected" : "" %>>
                    House
                </option>

                <option value="APARTMENT"
                    <%= "APARTMENT".equals(property.getPropertyType()) ? "selected" : "" %>>
                    Apartment
                </option>

                <option value="ROOM"
                    <%= "ROOM".equals(property.getPropertyType()) ? "selected" : "" %>>
                    Room
                </option>

                <option value="VILLA"
                    <%= "VILLA".equals(property.getPropertyType()) ? "selected" : "" %>>
                    Villa
                </option>

            </select>
        </div>

        <div class="form-group">
            <label for="location">Specific Location</label>

            <input type="text"
                   id="location"
                   name="location"
                   maxlength="255"
                   value="<%= property.getLocation() %>"
                   required>
        </div>

        <div class="form-group">
            <label for="city">City</label>

            <input type="text"
                   id="city"
                   name="city"
                   maxlength="100"
                   value="<%= property.getCity() %>"
                   required>
        </div>

        <div class="form-group">
            <label for="price">Monthly Price</label>

            <input type="number"
                   id="price"
                   name="price"
                   min="0.01"
                   step="0.01"
                   value="<%= property.getPrice() %>"
                   required>
        </div>

        <div class="row">

            <div class="form-group">
                <label for="bedrooms">Bedrooms</label>

                <input type="number"
                       id="bedrooms"
                       name="bedrooms"
                       min="0"
                       max="100"
                       value="<%= property.getBedrooms() %>"
                       required>
            </div>

            <div class="form-group">
                <label for="bathrooms">Bathrooms</label>

                <input type="number"
                       id="bathrooms"
                       name="bathrooms"
                       min="0"
                       max="100"
                       value="<%= property.getBathrooms() %>"
                       required>
            </div>

        </div>

        <div class="form-group">

            <label>Current Property Image</label>

            <% if (imagePath != null && !imagePath.trim().isEmpty()) { %>

                <div class="current-image">
                    <img src="<%= contextPath %>/property-image/<%= imagePath %>"
                         alt="Current property image">
                </div>

            <% } else { %>

                <p class="help-text">
                    This property currently has no image.
                </p>

            <% } %>

        </div>

        <div class="form-group">

            <label for="propertyImage">
                Replace Property Image (Optional)
            </label>

            <input type="file"
                   id="propertyImage"
                   name="propertyImage"
                   accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp">

            <p class="help-text">
                Supported formats: JPG, JPEG, PNG, WEBP.
                Maximum size: 5 MB.
                Leave empty to keep the current image.
            </p>

            <img id="imagePreview"
                 alt="New image preview">

        </div>

        <div class="buttons">

            <button type="submit">
                Save Changes
            </button>

            <a class="cancel-button"
               href="<%= contextPath %>/owner/my-properties">
                Cancel
            </a>

        </div>

    </form>

</div>

<script>
    const imageInput = document.getElementById("propertyImage");
    const imagePreview = document.getElementById("imagePreview");

    imageInput.addEventListener("change", function () {

        const file = this.files[0];

        if (!file) {
            imagePreview.style.display = "none";
            imagePreview.src = "";
            return;
        }

        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.type)) {
            alert("Please select a JPG, PNG, or WEBP image.");
            this.value = "";
            imagePreview.style.display = "none";
            return;
        }

        if (file.size > 5 * 1024 * 1024) {
            alert("Image size must not exceed 5 MB.");
            this.value = "";
            imagePreview.style.display = "none";
            return;
        }

        imagePreview.src = URL.createObjectURL(file);
        imagePreview.style.display = "block";
    });
</script>

</body>
</html>