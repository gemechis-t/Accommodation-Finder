package com.accommodation.service;

import com.accommodation.dao.UserDAO;
import com.accommodation.model.User;
import com.accommodation.util.PasswordUtil;

import java.sql.SQLException;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    // 1. Register a new user
    public boolean registerUser(
            String fullName,
            String email,
            String password,
            String phone
    ) throws SQLException {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        fullName = fullName.trim();
        email = email.trim().toLowerCase();
        phone = phone == null ? null : phone.trim();

        if (userDAO.emailExists(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered."
            );
        }

        String hashedPassword = PasswordUtil.hashPassword(password);

        User user = new User(
                fullName,
                email,
                hashedPassword,
                phone,
                "SEEKER"
        );

        return userDAO.saveUser(user);
    }

    // 2. Authenticate an existing user
    public User authenticateUser(
            String email,
            String password
    ) throws SQLException {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        email = email.trim().toLowerCase();

        User user = userDAO.findByEmail(email);

        if (user == null) {
            return null;
        }

        // Reject inactive accounts
        if (!"ACTIVE".equals(user.getAccountStatus())) {
            return null;
        }

        boolean passwordMatches =
                PasswordUtil.checkPassword(
                        password,
                        user.getPassword()
                );

        if (passwordMatches) {
            return user;
        }

        return null;
    }
}