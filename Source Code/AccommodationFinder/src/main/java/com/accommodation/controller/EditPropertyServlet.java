package com.accommodation.controller;

import com.accommodation.dao.PropertyDAO;
import com.accommodation.model.Property;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@WebServlet("/owner/edit-property")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class EditPropertyServlet extends HttpServlet {

    private final PropertyDAO propertyDAO = new PropertyDAO();

    private static final Path UPLOAD_DIRECTORY =
            Paths.get(
                    System.getProperty("user.home"),
                    "AccommodationFinderUploads"
            ).toAbsolutePath().normalize();

    private static final long MAX_IMAGE_PIXELS = 40_000_000L;
    private static final int MAX_IMAGE_DIMENSION = 8000;

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        setSecurityHeaders(response);

        HttpSession session = request.getSession(false);

        if (!isOwner(session)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {
            int ownerId = (Integer) session.getAttribute("userId");
            int propertyId = parsePositiveId(
                    request.getParameter("propertyId")
            );

            Property property = findOwnedProperty(propertyId, ownerId);

            if (property == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("property", property);

            request.getRequestDispatcher("/edit-property.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);

        } catch (SQLException e) {
            log("Error loading property for editing", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        setSecurityHeaders(response);

        HttpSession session = request.getSession(false);

        if (!isOwner(session)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        String newFileName = null;

        int ownerId = (Integer) session.getAttribute("userId");
        int propertyId;

        Property existingProperty;

        try {
            propertyId = parsePositiveId(
                    request.getParameter("propertyId")
            );

            existingProperty = findOwnedProperty(propertyId, ownerId);

            if (existingProperty == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String propertyType = request.getParameter("propertyType");
            String location = request.getParameter("location");
            String city = request.getParameter("city");

            if (isBlank(title)
                    || isBlank(description)
                    || isBlank(propertyType)
                    || isBlank(location)
                    || isBlank(city)) {

                throw new IllegalArgumentException(
                        "Please complete all required fields."
                );
            }

            title = title.trim();
            description = description.trim();
            propertyType = propertyType.trim();
            location = location.trim();
            city = city.trim();

            if (title.length() > 150
                    || description.length() > 3000
                    || location.length() > 255
                    || city.length() > 100) {

                throw new IllegalArgumentException(
                        "One or more fields exceed the allowed length."
                );
            }

            if (!propertyType.matches("HOUSE|APARTMENT|ROOM|VILLA")) {
                throw new IllegalArgumentException(
                        "Please select a valid property type."
                );
            }

            BigDecimal price = new BigDecimal(
                    request.getParameter("price").trim()
            );

            int bedrooms = Integer.parseInt(
                    request.getParameter("bedrooms")
            );

            int bathrooms = Integer.parseInt(
                    request.getParameter("bathrooms")
            );

            if (price.compareTo(BigDecimal.ZERO) <= 0
                    || price.scale() > 2
                    || bedrooms < 0 || bedrooms > 100
                    || bathrooms < 0 || bathrooms > 100) {

                throw new IllegalArgumentException(
                        "Please enter valid price, bedroom, and bathroom values."
                );
            }

            // Keep the existing image if no replacement is uploaded.
            String imagePath = existingProperty.getImagePath();

            Part imagePart = request.getPart("propertyImage");

            if (imagePart != null && imagePart.getSize() > 0) {

                if (imagePart.getSize() > 5 * 1024 * 1024) {
                    throw new IllegalArgumentException(
                            "Image must not exceed 5 MB."
                    );
                }

                String contentType = imagePart.getContentType();
                String extension;

                if ("image/jpeg".equalsIgnoreCase(contentType)) {
                    extension = ".jpg";
                } else if ("image/png".equalsIgnoreCase(contentType)) {
                    extension = ".png";
                } else {
                    throw new IllegalArgumentException(
                            "Only JPG, JPEG, and PNG images are allowed."
                    );
                }

                Files.createDirectories(UPLOAD_DIRECTORY);

                newFileName = UUID.randomUUID() + extension;

                Path destination = UPLOAD_DIRECTORY
                        .resolve(newFileName)
                        .normalize();

                if (!destination.startsWith(UPLOAD_DIRECTORY)) {
                    throw new IllegalArgumentException(
                            "Invalid upload destination."
                    );
                }

                try (InputStream input = imagePart.getInputStream()) {
                    Files.copy(input, destination);
                }

                if (!isValidImage(destination, extension)) {
                    deleteUploadedFile(newFileName);
                    newFileName = null;

                    throw new IllegalArgumentException(
                            "The uploaded file is not a valid JPG or PNG image."
                    );
                }

                imagePath = newFileName;
            }

            Property updatedProperty = new Property();

            updatedProperty.setPropertyId(propertyId);
            updatedProperty.setOwnerId(ownerId);
            updatedProperty.setTitle(title);
            updatedProperty.setDescription(description);
            updatedProperty.setPropertyType(propertyType);
            updatedProperty.setLocation(location);
            updatedProperty.setCity(city);
            updatedProperty.setPrice(price);
            updatedProperty.setBedrooms(bedrooms);
            updatedProperty.setBathrooms(bathrooms);
            updatedProperty.setImagePath(imagePath);

            boolean updated = propertyDAO.updateProperty(updatedProperty);

            if (!updated) {
                deleteUploadedFile(newFileName);

                request.setAttribute(
                        "error",
                        "The property could not be updated. Please try again."
                );

                request.setAttribute("property", existingProperty);

                request.getRequestDispatcher("/edit-property.jsp")
                        .forward(request, response);

                return;
            }

            // Delete the old image only after the database update succeeds.
            if (newFileName != null
                    && existingProperty.getImagePath() != null
                    && !existingProperty.getImagePath().equals(newFileName)) {

                deleteUploadedFile(existingProperty.getImagePath());
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/owner/my-properties?updated=true"
            );

        } catch (NumberFormatException e) {

            deleteUploadedFile(newFileName);
            forwardWithError(
                    request,
                    response,
                    ownerId,
                    request.getParameter("propertyId"),
                    "Please enter valid numbers for price, bedrooms, and bathrooms."
            );

        } catch (IllegalArgumentException e) {

            deleteUploadedFile(newFileName);
            forwardWithError(
                    request,
                    response,
                    ownerId,
                    request.getParameter("propertyId"),
                    e.getMessage()
            );

        } catch (SQLException e) {

            deleteUploadedFile(newFileName);
            log("Database error while updating property", e);

            forwardWithError(
                    request,
                    response,
                    ownerId,
                    request.getParameter("propertyId"),
                    "A database error occurred while updating the property."
            );

        } catch (Exception e) {

            deleteUploadedFile(newFileName);
            log("Unexpected error while updating property", e);

            forwardWithError(
                    request,
                    response,
                    ownerId,
                    request.getParameter("propertyId"),
                    "An unexpected error occurred while updating the property."
            );
        }
    }

    private boolean isOwner(HttpSession session) {
        return session != null
                && session.getAttribute("userId") instanceof Integer
                && "OWNER".equals(session.getAttribute("role"));
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private int parsePositiveId(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        int id = Integer.parseInt(value);

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return id;
    }

    private Property findOwnedProperty(int propertyId, int ownerId)
            throws SQLException {

        List<Property> properties =
                propertyDAO.getPropertiesByOwner(ownerId);

        for (Property property : properties) {
            if (property.getPropertyId() == propertyId) {
                return property;
            }
        }

        return null;
    }

    private boolean isValidImage(Path file, String extension)
            throws IOException {

        // Verify the file signature first.
        byte[] header = new byte[8];

        try (InputStream input = Files.newInputStream(file)) {

            int bytesRead = input.read(header);

            if (".jpg".equals(extension)) {
                if (bytesRead < 3
                        || (header[0] & 0xFF) != 0xFF
                        || (header[1] & 0xFF) != 0xD8
                        || (header[2] & 0xFF) != 0xFF) {
                    return false;
                }

            } else if (".png".equals(extension)) {

                if (bytesRead < 8
                        || (header[0] & 0xFF) != 0x89
                        || header[1] != 0x50
                        || header[2] != 0x4E
                        || header[3] != 0x47
                        || header[4] != 0x0D
                        || header[5] != 0x0A
                        || header[6] != 0x1A
                        || header[7] != 0x0A) {
                    return false;
                }

            } else {
                return false;
            }
        }

        // Decode the image to reject files that only imitate image signatures.
        BufferedImage image = ImageIO.read(file.toFile());

        if (image == null) {
            return false;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        return width > 0
                && height > 0
                && width <= MAX_IMAGE_DIMENSION
                && height <= MAX_IMAGE_DIMENSION
                && (long) width * height <= MAX_IMAGE_PIXELS;
    }

    private void deleteUploadedFile(String fileName) {

        if (fileName == null
                || !fileName.matches("[a-fA-F0-9-]{36}\\.(jpg|png)")) {
            return;
        }

        try {
            Path file = UPLOAD_DIRECTORY
                    .resolve(fileName)
                    .normalize();

            if (file.startsWith(UPLOAD_DIRECTORY)) {
                Files.deleteIfExists(file);
            }

        } catch (IOException e) {
            log("Could not delete uploaded image: " + fileName, e);
        }
    }

    private void forwardWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            int ownerId,
            String propertyIdValue,
            String errorMessage
    ) throws ServletException, IOException {

        request.setAttribute("error", errorMessage);

        try {
            int propertyId = parsePositiveId(propertyIdValue);

            Property property = findOwnedProperty(propertyId, ownerId);

            if (property == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            request.setAttribute("property", property);

            request.getRequestDispatcher("/edit-property.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException | SQLException e) {
            log("Could not reload property after update error", e);
            response.sendRedirect(
                    request.getContextPath() + "/owner/my-properties"
            );
        }
    }

    private void setSecurityHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("X-Content-Type-Options", "nosniff");
    }
}