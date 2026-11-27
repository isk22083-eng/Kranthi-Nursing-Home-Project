
package com.kranthi.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;

import com.kranthi.util.DBConnection;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cancel-appointment")
public class PatientCancelAppointmentServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        // CHECK PATIENT LOGIN
        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("patientId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html"
            );
            return;
        }

        int patientId =
                (Integer) session.getAttribute("patientId");

        // VALIDATE CSRF TOKEN
        String sessionToken =
                (String) session.getAttribute("csrfToken");

        String requestToken =
                request.getParameter("csrfToken");

        if (sessionToken == null || requestToken == null ||
                !MessageDigest.isEqual(
                        sessionToken.getBytes(StandardCharsets.UTF_8),
                        requestToken.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid security token. Please refresh the dashboard."
            );
            return;
        }

        // GET APPOINTMENT ID
        String appointmentIdValue =
                request.getParameter("appointmentId");

        if (appointmentIdValue == null ||
                appointmentIdValue.isBlank()) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Appointment ID is required."
            );
            return;
        }

        try {

            int appointmentId = Integer.parseInt(appointmentIdValue);

            if (appointmentId <= 0) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid appointment ID."
                );
                return;
            }

            // CANCEL ONLY THE PATIENT'S OWN PENDING APPOINTMENT
            String sql =
                    "UPDATE appointments " +
                    "SET status = 'CANCELLED' " +
                    "WHERE appointment_id = ? " +
                    "AND patient_id = ? " +
                    "AND status = 'PENDING'";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new Exception("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, appointmentId);
                    ps.setInt(2, patientId);

                    int rows = ps.executeUpdate();

                    if (rows > 0) {

                        response.sendRedirect(
                                request.getContextPath() +
                                "/patient-dashboard?cancel=success"
                        );

                    } else {

                        response.sendRedirect(
                                request.getContextPath() +
                                "/patient-dashboard?cancel=failed"
                        );
                    }
                }
            }

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid appointment ID."
            );

        } catch (Exception e) {

            getServletContext().log(
                    "Appointment cancellation failed.", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Something went wrong while cancelling the appointment."
            );
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.sendError(
                HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "POST method required."
        );
    }
}