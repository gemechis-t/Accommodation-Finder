package com.accommodation.dao;

import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminRentalDAO {

    public List<Map<String, Object>> getAllRentalRequests(
            String search,
            String status
    ) throws SQLException {

        List<Map<String, Object>> requests = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT
                    rr.request_id,
                    rr.property_id,
                    rr.seeker_id,
                    rr.owner_id,
                    rr.message,
                    rr.status,
                    rr.created_at,
                    p.title AS property_title,
                    p.city,
                    p.location,
                    p.monthly_price,
                    seeker.full_name AS seeker_name,
                    seeker.email AS seeker_email,
                    seeker.phone AS seeker_phone,
                    owner.full_name AS owner_name,
                    owner.email AS owner_email,
                    owner.phone AS owner_phone
                FROM rental_requests rr
                INNER JOIN properties p
                    ON rr.property_id = p.property_id
                INNER JOIN users seeker
                    ON rr.seeker_id = seeker.user_id
                INNER JOIN users owner
                    ON rr.owner_id = owner.user_id
                WHERE 1=1
                """);

        if (search != null && !search.trim().isEmpty()) {
            sql.append("""
                    AND (
                        p.title LIKE ?
                        OR seeker.full_name LIKE ?
                        OR seeker.email LIKE ?
                        OR owner.full_name LIKE ?
                        OR owner.email LIKE ?
                    )
                    """);
        }

        if (status != null && !status.equals("ALL")) {
            sql.append(" AND rr.status = ?");
        }

        sql.append(" ORDER BY rr.created_at DESC");

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int index = 1;

            if (search != null && !search.trim().isEmpty()) {

                String keyword = "%" + search.trim() + "%";

                for (int i = 0; i < 5; i++) {
                    statement.setString(index++, keyword);
                }
            }

            if (status != null && !status.equals("ALL")) {
                statement.setString(index++, status);
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Map<String, Object> rental = new LinkedHashMap<>();

                    rental.put("requestId",
                            resultSet.getInt("request_id"));

                    rental.put("propertyId",
                            resultSet.getInt("property_id"));

                    rental.put("seekerId",
                            resultSet.getInt("seeker_id"));

                    rental.put("ownerId",
                            resultSet.getInt("owner_id"));

                    rental.put("message",
                            resultSet.getString("message"));

                    rental.put("status",
                            resultSet.getString("status"));

                    rental.put("createdAt",
                            resultSet.getTimestamp("created_at"));

                    rental.put("propertyTitle",
                            resultSet.getString("property_title"));

                    rental.put("city",
                            resultSet.getString("city"));

                    rental.put("location",
                            resultSet.getString("location"));

                    rental.put("monthlyPrice",
                            resultSet.getBigDecimal("monthly_price"));

                    rental.put("seekerName",
                            resultSet.getString("seeker_name"));

                    rental.put("seekerEmail",
                            resultSet.getString("seeker_email"));

                    rental.put("seekerPhone",
                            resultSet.getString("seeker_phone"));

                    rental.put("ownerName",
                            resultSet.getString("owner_name"));

                    rental.put("ownerEmail",
                            resultSet.getString("owner_email"));

                    rental.put("ownerPhone",
                            resultSet.getString("owner_phone"));

                    requests.add(rental);
                }
            }
        }

        return requests;
    }
}