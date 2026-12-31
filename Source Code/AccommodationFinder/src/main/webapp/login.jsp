<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | Accommodation Finder</title>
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
        <h2>Welcome back</h2>
        <p class="subtitle">Log in to continue to your account.</p>

        <% if ("true".equals(request.getParameter("registered"))) { %>
            <p class="success">Registration successful! Please log in.</p>
        <% } %>
        <% if ("true".equals(request.getParameter("logout"))) { %>
            <p class="success">You have been logged out.</p>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <form action="${pageContext.request.contextPath}/login" method="POST">
            <label for="email">Email address</label>
            <input type="email" id="email" name="email" placeholder="you@example.com" required>

            <label for="password">Password</label>
            <input type="password" id="password" name="password" placeholder="Enter your password" required>

            <button type="submit">Log in</button>
        </form>

        <p class="switch">Don't have an account?
            <a href="${pageContext.request.contextPath}/register">Register here</a></p>
    </main>
</body>
</html>
