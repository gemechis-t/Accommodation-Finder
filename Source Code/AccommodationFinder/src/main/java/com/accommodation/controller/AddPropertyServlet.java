package com.accommodation.controller;

import com.accommodation.model.Property;
import com.accommodation.service.PropertyService;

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
import java.util.UUID;

@WebServlet("/owner/add-property")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class AddPropertyServlet extends HttpServlet {

    private PropertyService propertyService;

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;

    private static final int MAX_IMAGE_WIDTH = 8000;
    private static final int MAX_IMAGE_HEIGHT = 8000;
    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    private static final Path UPLOAD_DIRECTORY =
            Paths.get(
                    System.getProperty("user.home"),
                    "AccommodationFinderUploads"
            ).toAbsolutePath().normalize();

    @Override
    public void init() {
        propertyService = new PropertyService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);

        if (!isOwner(request.getSession(false))) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        request.getRequestDispatcher("/add-property.jsp")
                .forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        setSecurityHeaders(response);
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (!isOwner(session)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        int ownerId = (Integer) session.getAttribute("userId");

        String savedFileName = null;

        try {

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String propertyType = request.getParameter("propertyType");
            String location = request.getParameter("location");
            String city = request.getParameter("city");

            String priceInput = request.getParameter("price");
            String bedroomsInput = request.getParameter("bedrooms");
            String bathroomsInput = request.getParameter("bathrooms");

            if (priceInput == null || bedroomsInput == null
                    || bathroomsInput == null) {

                throw new IllegalArgumentException(
                        "Please complete all required fields."
                );
            }

            BigDecimal price = new BigDecimal(priceInput.trim());

            int bedrooms = Integer.parseInt(bedroomsInput.trim());
            int bathrooms = Integer.parseInt(bathroomsInput.trim());

            String imagePath = null;

            Part imagePart = request.getPart("propertyImage");

            if (imagePart != null && imagePart.getSize() > 0) {

                if (imagePart.getSize() > MAX_IMAGE_SIZE) {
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
                            "Only JPG and PNG images are currently supported."
                    );
                }

                Files.createDirectories(UPLOAD_DIRECTORY);

                savedFileName = UUID.randomUUID() + extension;

                Path destination = UPLOAD_DIRECTORY
                        .resolve(savedFileName)
                        .normalize();

                if (!destination.startsWith(UPLOAD_DIRECTORY)) {
                    throw new IllegalArgumentException(
                            "Invalid image destination."
                    );
                }

                try (InputStream input = imagePart.getInputStream()) {
                    Files.copy(input, destination);
                }

                if (!isValidImage(destination, extension)) {

                    Files.deleteIfExists(destination);
                    savedFileName = null;

                    throw new IllegalArgumentException(
                            "The uploaded file is not a valid image."
                    );
                }

                imagePath = savedFileName;
            }

            Property property = new Property(
                    ownerId,
                    title,
                    description,
                    propertyType,
                    price,
                    location,
                    city,
                    bedrooms,
                    bathrooms,
                    "AVAILABLE"
            );

            property.setImagePath(imagePath);

            boolean success = propertyService.addProperty(property);

            if (success) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/owner/my-properties?success=true"
                );

                return;
            }

            deleteUploadedFile(savedFileName);

            request.setAttribute(
                    "error",
                    "Unable to save property. Please try again."
            );

            request.getRequestDispatcher("/add-property.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {

            deleteUploadedFile(savedFileName);

            request.setAttribute(
                    "error",
                    "Please enter valid numbers for price, bedrooms and bathrooms."
            );

            request.getRequestDispatcher("/add-property.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {

            deleteUploadedFile(savedFileName);

            request.setAttribute("error", e.getMessage());

            request.getRequestDispatcher("/add-property.jsp")
                    .forward(request, response);

        } catch (ServletException e) {

            deleteUploadedFile(savedFileName);

            throw e;

        } catch (Exception e) {

            deleteUploadedFile(savedFileName);

            log("Error adding property.", e);

            request.setAttribute(
                    "error",
                    "An error occurred while adding the property. Please try again."
            );

            request.getRequestDispatcher("/add-property.jsp")
                    .forward(request, response);
        }
    }

    private boolean isOwner(HttpSession session) {

        return session != null
                && session.getAttribute("userId") instanceof Integer
                && "OWNER".equals(session.getAttribute("role"));
    }

    private boolean isValidImage(Path file, String extension)
            throws IOException {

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

        // Decode the image to reject corrupted or fake image files.
        BufferedImage image = ImageIO.read(file.toFile());

        if (image == null) {
            return false;
        }

        int width = image.getWidth();
        int height = image.getHeight();

        if (width <= 0 || height <= 0) {
            return false;
        }

        if (width > MAX_IMAGE_WIDTH || height > MAX_IMAGE_HEIGHT) {
            return false;
        }

        return (long) width * height <= MAX_IMAGE_PIXELS;
    }

    private void deleteUploadedFile(String fileName) {

        if (fileName == null) {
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

    private void setSecurityHeaders(HttpServletResponse response) {

        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
    }
}