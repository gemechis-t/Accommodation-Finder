package com.accommodation.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet("/property-image/*")
public class PropertyImageServlet extends HttpServlet {

    private static final Path UPLOAD_DIRECTORY =
            Paths.get(
                    System.getProperty("user.home"),
                    "AccommodationFinderUploads"
            ).toAbsolutePath().normalize();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String fileName = request.getPathInfo();

        if (fileName == null || fileName.length() < 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        fileName = fileName.substring(1);

        // Accept only generated UUID filenames and supported extensions.
        if (!fileName.matches(
                "[a-fA-F0-9-]{36}\\.(jpg|png|webp)"
        )) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        Path imagePath = UPLOAD_DIRECTORY.resolve(fileName)
                .normalize();

        // Prevent access outside the upload directory.
        if (!imagePath.startsWith(UPLOAD_DIRECTORY) ||
                !Files.isRegularFile(imagePath)) {

            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType;

        if (fileName.endsWith(".jpg")) {
            contentType = "image/jpeg";
        } else if (fileName.endsWith(".png")) {
            contentType = "image/png";
        } else {
            contentType = "image/webp";
        }

        response.setContentType(contentType);
        response.setContentLengthLong(Files.size(imagePath));
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "public, max-age=3600");

        try (var output = response.getOutputStream()) {
            Files.copy(imagePath, output);
        }
    }
}