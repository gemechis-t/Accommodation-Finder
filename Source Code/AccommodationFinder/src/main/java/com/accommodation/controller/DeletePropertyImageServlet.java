package com.accommodation.controller;

import com.accommodation.dao.PropertyDAO;
import com.accommodation.model.Property;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/owner/delete-property-image")
public class DeletePropertyImageServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();

    private static final Path UPLOAD_DIRECTORY =
            Paths.get(
                    System.getProperty("user.home"),
                    "AccommodationFinderUploads"
            ).toAbsolutePath().normalize();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("userId") == null ||
                !"OWNER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int ownerId = (Integer) session.getAttribute("userId");

            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            // Find the property belonging to this owner.
            List<Property> properties =
                    propertyDAO.getPropertiesByOwner(ownerId);

            Property property = null;

            for (Property item : properties) {

                if (item.getPropertyId() == propertyId) {
                    property = item;
                    break;
                }
            }

            if (property == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String oldImagePath = property.getImagePath();

            if (oldImagePath == null ||
                    oldImagePath.trim().isEmpty()) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/my-properties?imageDeleted=true"
                );
                return;
            }

            // Remove the image reference from the database first.
            boolean updated = propertyDAO.updatePropertyImage(
                    propertyId,
                    ownerId,
                    null
            );

            if (updated) {

                // Delete only application-generated image filenames.
                if (oldImagePath.matches(
                        "[a-fA-F0-9-]{36}\\.(jpg|png|webp)"
                )) {

                    Path imageFile = UPLOAD_DIRECTORY
                            .resolve(oldImagePath)
                            .normalize();

                    if (imageFile.startsWith(UPLOAD_DIRECTORY)) {
                        try {
                            Files.deleteIfExists(imageFile);

                        } catch (IOException e) {
                            log("Database image reference removed, but physical image deletion failed.", e);
                        }
                    }
                }

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/my-properties?imageDeleted=true"
                );

            } else {

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/my-properties?imageDeleteError=true"
                );
            }

        } catch (NumberFormatException e) {

            response.sendError(HttpServletResponse.SC_BAD_REQUEST);

        } catch (SQLException e) {

            log("Database error while deleting property image", e);

            response.sendRedirect(
                    request.getContextPath()
                            + "/owner/my-properties?imageDeleteError=true"
            );
        }
    }
}