package com.accommodation.controller;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request =
                (HttpServletRequest) servletRequest;

        HttpServletResponse response =
                (HttpServletResponse) servletResponse;

        String path = request.getServletPath();

        // Allow public pages and authentication endpoints.
        if (isPublicResource(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Prevent browser caching of protected pages.
        response.setHeader("Cache-Control",
                "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);

        // Require authentication.
        if (session == null ||
                session.getAttribute("userId") == null ||
                session.getAttribute("role") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");

            return;
        }

        String role = String.valueOf(
                session.getAttribute("role"));

        // Enforce role-specific dashboard and URL access.
        if (path.startsWith("/seeker/") ||
                path.equals("/seeker-dashboard.jsp")) {

            if (!"SEEKER".equals(role)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Access denied.");
                return;
            }

        } else if (path.startsWith("/owner/") ||
                path.equals("/owner-dashboard.jsp")) {

            if (!"OWNER".equals(role)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Access denied.");
                return;
            }

        } else if (path.startsWith("/agent/") ||
                path.equals("/agent-dashboard.jsp")) {

            if (!"AGENT".equals(role)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Access denied.");
                return;
            }

        } else if (path.startsWith("/admin/") ||
                path.equals("/admin-dashboard.jsp")) {

            if (!"ADMIN".equals(role)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Access denied.");
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicResource(String path) {

        return path.equals("/") ||
                path.equals("/index.jsp") ||
                path.equals("/login.jsp") ||
                path.equals("/register.jsp") ||
                path.equals("/login") ||
                path.equals("/register") ||
                path.equals("/logout") ||
                path.startsWith("/css/") ||
                path.startsWith("/js/") ||
                path.startsWith("/images/") ||
                path.startsWith("/fonts/") ||
                path.equals("/favicon.ico");
    }
}