package com.accommodation.service;

import com.accommodation.dao.SystemManagementDAO;

import java.sql.SQLException;
import java.util.Map;

public class SystemManagementService {

    private final SystemManagementDAO systemManagementDAO;

    public SystemManagementService() {
        this.systemManagementDAO = new SystemManagementDAO();
    }

    public Map<String, String> getSystemInformation()
            throws SQLException {

        return systemManagementDAO.getSystemInformation();
    }
}