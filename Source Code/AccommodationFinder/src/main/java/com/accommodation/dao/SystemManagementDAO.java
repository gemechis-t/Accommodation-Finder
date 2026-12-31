package com.accommodation.dao;

import com.accommodation.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class SystemManagementDAO {

    public Map<String, String> getSystemInformation()
            throws SQLException {

        Map<String, String> information = new LinkedHashMap<>();

        information.put("applicationName",
                "Universal Accommodation Finder and Rental Management System");

        information.put("javaVersion",
                System.getProperty("java.version"));

        information.put("javaVendor",
                System.getProperty("java.vendor"));

        information.put("operatingSystem",
                System.getProperty("os.name"));

        information.put("operatingSystemVersion",
                System.getProperty("os.version"));

        information.put("serverInfo",
                getServletServerInfo());

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            DatabaseMetaData metadata =
                    connection.getMetaData();

            information.put("databaseStatus", "CONNECTED");

            information.put("databaseName",
                    metadata.getDatabaseProductName());

            information.put("databaseVersion",
                    metadata.getDatabaseProductVersion());

            information.put("databaseUrl",
                    metadata.getURL());

            information.put("databaseDriver",
                    metadata.getDriverName());

        } catch (SQLException e) {

            information.put("databaseStatus", "DISCONNECTED");

            throw e;
        }

        return information;
    }

    private String getServletServerInfo() {

        return "Apache Tomcat / Servlet Container";
    }
}