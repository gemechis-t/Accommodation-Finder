<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    if (session.getAttribute("userId") == null ||
            !"OWNER".equals(session.getAttribute("role"))) {

        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String error = (String) request.getAttribute("error");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Property - Accommodation Finder</title>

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

    <a class="back-link"
       href="<%= request.getContextPath() %>/owner-dashboard.jsp">
        &larr; Back to Dashboard
    </a>

    <h1>Add New Property</h1>

    <p class="subtitle">
        Enter your property information and upload a property image.
    </p>

    <% if (error != null) { %>

        <div class="error">
            <%= error %>
        </div>

    <% } %>

    <form action="<%= request.getContextPath() %>/owner/add-property"
          method="post"
          enctype="multipart/form-data">

        <div class="form-group">
            <label for="title">Property Title</label>

            <input type="text"
                   id="title"
                   name="title"
                   maxlength="150"
                   placeholder="Example: Modern Apartment in Bole"
                   required>
        </div>

        <div class="form-group">
            <label for="description">Property Description</label>

            <textarea id="description"
                      name="description"
                      maxlength="3000"
                      placeholder="Describe your property..."
                      required></textarea>
        </div>

        <div class="form-group">
            <label for="propertyType">Property Type</label>

            <select id="propertyType"
                    name="propertyType"
                    required>

                <option value="">Select Property Type</option>
                <option value="APARTMENT">Apartment</option>
                <option value="HOUSE">House</option>
                <option value="VILLA">Villa</option>
                <option value="ROOM">Room</option>

            </select>
        </div>

        <div class="form-group">
            <label for="price">Monthly Price (ETB)</label>

            <input type="number"
                   id="price"
                   name="price"
                   min="0.01"
                   step="0.01"
                   placeholder="Example: 15000"
                   required>
        </div>

        <div class="form-group">
            <label for="location">Location</label>

            <input type="text"
                   id="location"
                   name="location"
                   maxlength="255"
                   placeholder="Example: Bole"
                   required>
        </div>

        <div class="form-group">
            <label for="city">City</label>

            <input type="text"
                   id="city"
                   name="city"
                   maxlength="100"
                   placeholder="Example: Addis Ababa"
                   required>
        </div>

        <div class="form-group">
            <label for="bedrooms">Number of Bedrooms</label>

            <input type="number"
                   id="bedrooms"
                   name="bedrooms"
                   min="0"
                   max="100"
                   required>
        </div>

        <div class="form-group">
            <label for="bathrooms">Number of Bathrooms</label>

            <input type="number"
                   id="bathrooms"
                   name="bathrooms"
                   min="0"
                   max="100"
                   required>
        </div>

        <div class="form-group">

            <label for="propertyImage">
                Property Image (Optional)
            </label>

            <input type="file"
                   id="propertyImage"
                   name="propertyImage"
                   accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp">

            <p class="image-help">
                Supported formats: JPG, JPEG, PNG, WEBP.
                Maximum size: 5 MB.
            </p>

            <img id="imagePreview"
                 class="preview"
                 alt="Selected property image preview">

        </div>

        <button type="submit">
            Add Property
        </button>

    </form>

</div>

<script>
    const imageInput = document.getElementById("propertyImage");
    const imagePreview = document.getElementById("imagePreview");

    imageInput.addEventListener("change", function () {

        const file = this.files[0];

        if (!file) {
            imagePreview.style.display = "none";
            imagePreview.removeAttribute("src");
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

        const imageURL = URL.createObjectURL(file);

        imagePreview.src = imageURL;
        imagePreview.style.display = "block";

        imagePreview.onload = function () {
            URL.revokeObjectURL(imageURL);
        };
    });
</script>

</body>
</html>