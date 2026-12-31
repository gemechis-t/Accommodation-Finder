package com.accommodation.controller;

import com.accommodation.dao.PropertyDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/deactivate-property")
public class AdminDeactivatePropertyServlet extends HttpServlet {

    private PropertyDAO propertyDAO;

    @Override
    public void init() {
        propertyDAO = new PropertyDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        try {

            int propertyId = Integer.parseInt(
                    request.getParameter("propertyId")
            );

            if (propertyId <= 0) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/properties?result=invalid"
                );
                return;
            }

            boolean deactivated =
                    propertyDAO.deactivatePropertyByAdmin(propertyId);

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/properties?result="
                            + (deactivated ? "success" : "failed")
            );

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/properties?result=invalid"
            );

        } catch (SQLException e) {

            getServletContext().log(
                    "Error deactivating property by admin", e
            );

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/properties?result=failed"
            );
        }
    }
}
