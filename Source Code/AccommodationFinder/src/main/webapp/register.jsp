<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account | Accommodation Finder</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body class="auth-page">
    <section class="auth-intro">
        <div class="brand"><i>&#8962;</i> Universal Accommodation Finder</div>
        <h1>Find a place that<br><span>feels like home.</span></h1>
        <p>Search houses, apartments, rooms and villas, send rental requests and talk to property owners in one place.</p>
        <ul><li>Houses</li><li>Apartments</li><li>Rooms</li><li>Villas</li></ul>
    </section>

    <main class="auth-card">
        <h2>Create account</h2>
        <p class="subtitle">Join Universal Accommodation Finder</p>

        <% if (request.getAttribute("error") != null) { %>
            <div class="error"><%= request.getAttribute("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/register"
          method="POST">

        <label>Full Name</label>

        <input type="text"
               name="fullName"
               required
               maxlength="100">

        <label>Email Address</label>

        <input type="email"
               name="email"
               required
               maxlength="150">

        <label>Phone Number</label>

        <input type="tel"
               name="phone"
               maxlength="20">

        <label>Password</label>

        <input type="password"
               name="password"
               required
               minlength="8">

        <label>Confirm Password</label>

        <input type="password"
               name="confirmPassword"
               required
               minlength="8">

        <button type="submit">
            Create Account
        </button>

    </form>

        <p class="switch">Already have an account?
            <a href="${pageContext.request.contextPath}/login.jsp">Log in</a></p>
    </main>
</body>
</html>
