package com.kranthi.servlet;

import java.io.IOException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.kranthi.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final SecureRandom SECURE_RANDOM =
            new SecureRandom();

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String mobile = request.getParameter("mobile");
        String password = request.getParameter("password");

        if (mobile == null || password == null ||
                !mobile.trim().matches("[0-9]{10,15}") ||
                password.isEmpty() || password.length() > 128) {

            response.sendRedirect("login.html?error=invalid");
            return;
        }

        String sql = "SELECT patient_id, patient_name, password_hash " +
                     "FROM patients WHERE mobile = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Database connection unavailable."
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, mobile.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int patientId = rs.getInt("patient_id");
                        String patientName = rs.getString("patient_name");
                        String storedHash = rs.getString("password_hash");

                        if (verifyPassword(password, storedHash)) {

                            HttpSession session =
                                    request.getSession(true);

                            // PREVENT SESSION FIXATION
                            request.changeSessionId();

                            session.setAttribute(
                                    "patientId", patientId
                            );

                            session.setAttribute(
                                    "patientName", patientName
                            );

                            // GENERATE CSRF TOKEN
                            byte[] tokenBytes = new byte[32];

                            SECURE_RANDOM.nextBytes(tokenBytes);

                            String csrfToken =
                                    Base64.getUrlEncoder()
                                            .withoutPadding()
                                            .encodeToString(tokenBytes);

                            session.setAttribute(
                                    "csrfToken", csrfToken
                            );

                            session.setMaxInactiveInterval(30 * 60);

                            response.sendRedirect("patient-dashboard");
                            return;
                        }
                    }
                }
            }

            response.sendRedirect("login.html?error=invalid");

        } catch (Exception e) {

            getServletContext().log("Patient login failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to process login."
            );
        }
    }

    private boolean verifyPassword(
            String password,
            String storedHash
    ) throws Exception {

        if (storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split(":");

        if (parts.length != 3) {
            return false;
        }

        int iterations = Integer.parseInt(parts[0]);

        if (iterations < 100000 || iterations > 1000000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[1]);
        byte[] expectedHash = Base64.getDecoder().decode(parts[2]);

        if (salt.length != 16 || expectedHash.length != 32) {
            return false;
        }

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] actualHash = factory.generateSecret(spec).getEncoded();

        ((PBEKeySpec) spec).clearPassword();

        return java.security.MessageDigest.isEqual(
                expectedHash,
                actualHash
        );
    }
}