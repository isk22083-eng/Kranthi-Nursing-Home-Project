
package com.kranthi.servlet;

import java.io.IOException;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.kranthi.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin-update-appointment")
public class AdminAppointmentStatusServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify admin login
        if (session == null ||
                session.getAttribute("adminId") == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect("admin-login.html");
            return;
        }

        // =====================================
        // CSRF TOKEN VALIDATION
        // =====================================

        String sessionToken =
                (String) session.getAttribute("csrfToken");

        String requestToken =
                request.getParameter("csrfToken");

        if (sessionToken == null ||
                requestToken == null ||
                !MessageDigest.isEqual(
                        sessionToken.getBytes(
                                java.nio.charset.StandardCharsets.UTF_8),
                        requestToken.getBytes(
                                java.nio.charset.StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid security token. Please refresh the dashboard."
            );
            return;
        }

        // =====================================
        // GET FORM DATA
        // =====================================

        String appointmentIdText =
                request.getParameter("appointmentId");

        String status =
                request.getParameter("status");

        // Validate appointment ID
        int appointmentId;

        try {

            appointmentId = Integer.parseInt(appointmentIdText);

            if (appointmentId <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid appointment ID."
                );
                return;
            }

        } catch (Exception e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid appointment ID."
            );
            return;
        }

        // Allow only approved or rejected status
        if (!"APPROVED".equals(status) &&
                !"REJECTED".equals(status)) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid appointment status."
            );
            return;
        }

        String sql =
                "UPDATE appointments SET status = ? " +
                "WHERE appointment_id = ? AND status = 'PENDING'";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Database connection unavailable."
                );
                return;
            }

            try (PreparedStatement ps =
                    con.prepareStatement(sql)) {

                ps.setString(1, status);
                ps.setInt(2, appointmentId);

                int updated = ps.executeUpdate();

                if (updated == 1) {

                    response.sendRedirect(
                            "admin-dashboard?updated=success"
                    );

                } else {

                    response.sendRedirect(
                            "admin-dashboard?updated=failed"
                    );
                }
            }

        } catch (Exception e) {

            getServletContext().log(
                    "Appointment status update failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to update appointment."
            );
        }
    }
}
