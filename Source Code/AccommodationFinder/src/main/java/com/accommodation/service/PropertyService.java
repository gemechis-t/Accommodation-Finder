package com.accommodation.service;

import com.accommodation.dao.PropertyDAO;
import com.accommodation.model.Property;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Arrays;

public class PropertyService {

    private final PropertyDAO propertyDAO;

    private static final List<String> ALLOWED_PROPERTY_TYPES =
            Arrays.asList("HOUSE", "APARTMENT", "ROOM", "VILLA");

    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MAX_DESCRIPTION_LENGTH = 3000;
    private static final int MAX_LOCATION_LENGTH = 255;
    private static final int MAX_CITY_LENGTH = 100;
    private static final int MAX_BEDROOMS = 100;
    private static final int MAX_BATHROOMS = 100;

    public PropertyService() {
        this.propertyDAO = new PropertyDAO();
    }

    // 1. ADD PROPERTY
    public boolean addProperty(Property property) throws SQLException {

        validateProperty(property);

        if (property.getOwnerId() <= 0) {
            throw new IllegalArgumentException("Invalid property owner.");
        }

        property.setTitle(property.getTitle().trim());
        property.setDescription(normalize(property.getDescription()));
        property.setPropertyType(property.getPropertyType().trim().toUpperCase());
        property.setLocation(property.getLocation().trim());
        property.setCity(property.getCity().trim());
        property.setStatus("AVAILABLE");

        return propertyDAO.saveProperty(property);
    }

    // 2. VALIDATE PROPERTY DATA
    private void validateProperty(Property property) {

        if (property == null) {
            throw new IllegalArgumentException("Property information is required.");
        }

        // Title
        if (isBlank(property.getTitle())) {
            throw new IllegalArgumentException("Property title is required.");
        }

        if (property.getTitle().trim().length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(
                    "Property title cannot exceed 150 characters.");
        }

        // Description
        if (property.getDescription() != null &&
                property.getDescription().length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 3000 characters.");
        }

        // Property type
        if (isBlank(property.getPropertyType())) {
            throw new IllegalArgumentException("Property type is required.");
        }

        String type = property.getPropertyType().trim().toUpperCase();

        if (!ALLOWED_PROPERTY_TYPES.contains(type)) {
            throw new IllegalArgumentException("Invalid property type.");
        }

        // Location
        if (isBlank(property.getLocation())) {
            throw new IllegalArgumentException("Property location is required.");
        }

        if (property.getLocation().trim().length() > MAX_LOCATION_LENGTH) {
            throw new IllegalArgumentException(
                    "Location cannot exceed 255 characters.");
        }

        // City
        if (isBlank(property.getCity())) {
            throw new IllegalArgumentException("City is required.");
        }

        if (property.getCity().trim().length() > MAX_CITY_LENGTH) {
            throw new IllegalArgumentException(
                    "City cannot exceed 100 characters.");
        }

        // Monthly price
        BigDecimal price = property.getPrice();

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Monthly price must be greater than zero.");
        }

        if (price.scale() > 2) {
            throw new IllegalArgumentException(
                    "Monthly price cannot have more than two decimal places.");
        }

        // Bedrooms
        if (property.getBedrooms() < 0 ||
                property.getBedrooms() > MAX_BEDROOMS) {
            throw new IllegalArgumentException(
                    "Bedrooms must be between 0 and 100.");
        }

        // Bathrooms
        if (property.getBathrooms() < 0 ||
                property.getBathrooms() > MAX_BATHROOMS) {
            throw new IllegalArgumentException(
                    "Bathrooms must be between 0 and 100.");
        }
    }

    // 3. SEARCH AVAILABLE PROPERTIES
    public List<Property> searchAvailableProperties(
            String city,
            String propertyType,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer bedrooms
    ) throws SQLException {

        if (city != null && city.trim().length() > MAX_CITY_LENGTH) {
            throw new IllegalArgumentException("City name is too long.");
        }

        if (propertyType != null && !propertyType.trim().isEmpty()) {

            propertyType = propertyType.trim().toUpperCase();

            if (!ALLOWED_PROPERTY_TYPES.contains(propertyType)) {
                throw new IllegalArgumentException(
                        "Invalid property type filter.");
            }
        }

        if (minPrice != null &&
                minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be negative.");
        }

        if (maxPrice != null &&
                maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Maximum price cannot be negative.");
        }

        if (minPrice != null && maxPrice != null &&
                minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot exceed maximum price.");
        }

        if (bedrooms != null &&
                (bedrooms < 0 || bedrooms > MAX_BEDROOMS)) {
            throw new IllegalArgumentException(
                    "Invalid minimum bedroom value.");
        }

        return propertyDAO.searchAvailableProperties(
                normalize(city),
                propertyType,
                minPrice,
                maxPrice,
                bedrooms
        );
    }

    // 4. GET ALL PROPERTIES BELONGING TO AN OWNER
    public List<Property> getPropertiesByOwner(int ownerId)
            throws SQLException {

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        return propertyDAO.getPropertiesByOwner(ownerId);
    }

    // 5. GET ALL AVAILABLE PROPERTIES
    public List<Property> getAvailableProperties()
            throws SQLException {

        return propertyDAO.getAvailableProperties();
    }

    // 6. GET ONE AVAILABLE PROPERTY
    public Property getAvailablePropertyById(int propertyId)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        return propertyDAO.getAvailablePropertyById(propertyId);
    }

    // 7. DELETE / DEACTIVATE PROPERTY
    public boolean deleteProperty(int propertyId, int ownerId)
            throws SQLException {

        if (propertyId <= 0) {
            throw new IllegalArgumentException("Invalid property ID.");
        }

        if (ownerId <= 0) {
            throw new IllegalArgumentException("Invalid owner ID.");
        }

        return propertyDAO.deleteProperty(propertyId, ownerId);
    }

    // 8. HELPER: CHECK EMPTY VALUES
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // 9. HELPER: NORMALIZE OPTIONAL TEXT
    private String normalize(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }
}