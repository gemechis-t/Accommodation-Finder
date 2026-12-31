package com.accommodation.dao;

import com.accommodation.model.User;
import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private static final String[] ALLOWED_ROLES = {
            "SEEKER", "OWNER", "AGENT", "ADMIN"
    };

    // Check whether an email already exists.
    public boolean emailExists(String email) throws SQLException {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        String sql = """
                SELECT user_id
                FROM users
                WHERE email = ?
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email.trim());

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    // Save a newly registered user.
    public boolean saveUser(User user) throws SQLException {

        if (user == null
                || user.getFullName() == null
                || user.getEmail() == null
                || user.getPassword() == null
                || user.getRole() == null) {

            throw new IllegalArgumentException(
                    "Required user information is missing."
            );
        }

        String sql = """
                INSERT INTO users
                (full_name, email, password, phone, role)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(1, user.getFullName().trim());
            statement.setString(2, user.getEmail().trim());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getPhone());
            statement.setString(5, user.getRole());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted > 0) {

                try (ResultSet generatedKeys =
                             statement.getGeneratedKeys()) {

                    if (generatedKeys.next()) {
                        user.setUserId(generatedKeys.getInt(1));
                    }
                }

                return true;
            }

            return false;
        }
    }

    // Find a user by email for login.
    public User findByEmail(String email) throws SQLException {

        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        String sql = """
                SELECT user_id, full_name, email, password,
                       phone, role, account_status
                FROM users
                WHERE email = ?
                LIMIT 1
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email.trim());

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    User user = new User();

                    user.setUserId(resultSet.getInt("user_id"));
                    user.setFullName(resultSet.getString("full_name"));
                    user.setEmail(resultSet.getString("email"));
                    user.setPassword(resultSet.getString("password"));
                    user.setPhone(resultSet.getString("phone"));
                    user.setRole(resultSet.getString("role"));

                    user.setAccountStatus(
                            resultSet.getString("account_status")
                    );

                    return user;
                }
            }
        }

        return null;
    }

    // Get all users for admin management with search and filters.
    public List<User> getAllUsersForAdmin(
            String search,
            String role,
            String accountStatus
    ) throws SQLException {

        List<User> users = new ArrayList<>();

        if (search != null && search.length() > 100) {
            throw new IllegalArgumentException(
                    "Search text is too long."
            );
        }

        if (role != null
                && !"ALL".equals(role)
                && !isValidRole(role)) {

            throw new IllegalArgumentException(
                    "Invalid user role filter."
            );
        }

        if (accountStatus != null
                && !"ALL".equals(accountStatus)
                && !"ACTIVE".equals(accountStatus)
                && !"INACTIVE".equals(accountStatus)) {

            throw new IllegalArgumentException(
                    "Invalid account status filter."
            );
        }

        StringBuilder sql = new StringBuilder(
                "SELECT user_id, full_name, email, phone, role, "
                        + "account_status, created_at "
                        + "FROM users WHERE 1=1"
        );

        if (search != null && !search.trim().isEmpty()) {
            sql.append(" AND (full_name LIKE ? OR email LIKE ?)");
        }

        if (role != null && !role.equals("ALL")) {
            sql.append(" AND role = ?");
        }

        if (accountStatus != null && !accountStatus.equals("ALL")) {
            sql.append(" AND account_status = ?");
        }

        sql.append(" ORDER BY user_id DESC");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int index = 1;

            if (search != null && !search.trim().isEmpty()) {

                String keyword = "%" + search.trim() + "%";

                statement.setString(index++, keyword);
                statement.setString(index++, keyword);
            }

            if (role != null && !role.equals("ALL")) {
                statement.setString(index++, role);
            }

            if (accountStatus != null && !accountStatus.equals("ALL")) {
                statement.setString(index++, accountStatus);
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    User user = new User();

                    user.setUserId(resultSet.getInt("user_id"));
                    user.setFullName(resultSet.getString("full_name"));
                    user.setEmail(resultSet.getString("email"));
                    user.setPhone(resultSet.getString("phone"));
                    user.setRole(resultSet.getString("role"));

                    user.setAccountStatus(
                            resultSet.getString("account_status")
                    );

                    users.add(user);
                }
            }
        }

        return users;
    }

    // Activate or deactivate a non-admin account.
    public boolean updateAccountStatus(
            int userId,
            String accountStatus
    ) throws SQLException {

        if (userId <= 0
                || (!"ACTIVE".equals(accountStatus)
                && !"INACTIVE".equals(accountStatus))) {

            return false;
        }

        String sql = """
                UPDATE users
                SET account_status = ?
                WHERE user_id = ?
                AND role <> 'ADMIN'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, accountStatus);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    private boolean isValidRole(String role) {

        for (String allowedRole : ALLOWED_ROLES) {

            if (allowedRole.equals(role)) {
                return true;
            }
        }

        return false;
    }
}