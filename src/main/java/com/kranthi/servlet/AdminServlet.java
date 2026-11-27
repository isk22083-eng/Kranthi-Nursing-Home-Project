package com.kranthi.servlet;

import java.io.IOException;
import java.security.MessageDigest;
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

@WebServlet("/admin-login")
public class AdminServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || password == null ||
                username.trim().isEmpty() ||
                username.length() > 50 ||
                password.isEmpty() || password.length() > 128) {

            response.sendRedirect("admin-login.html?error=invalid");
            return;
        }

        String sql = "SELECT admin_id, username, password_hash " +
                     "FROM admins WHERE username = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Database connection unavailable."
                );
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, username.trim());

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        int adminId = rs.getInt("admin_id");

                        String adminUsername =
                                rs.getString("username");

                        String storedHash =
                                rs.getString("password_hash");

                        if (verifyPassword(password, storedHash)) {

                            HttpSession session =
                                    request.getSession(true);

                            request.changeSessionId();

                            session.setAttribute("adminId", adminId);
                            session.setAttribute(
                                    "adminUsername", adminUsername);
                            session.setAttribute("role", "ADMIN");

                            // Generate CSRF security token
                            byte[] tokenBytes = new byte[32];

                            new SecureRandom().nextBytes(tokenBytes);

                            String csrfToken = Base64.getUrlEncoder()
                                    .withoutPadding()
                                    .encodeToString(tokenBytes);

                            session.setAttribute(
                                    "csrfToken", csrfToken);

                            session.setMaxInactiveInterval(30 * 60);

                            response.sendRedirect("admin-dashboard");
                            return;
                        }
                    }
                }
            }

            response.sendRedirect("admin-login.html?error=invalid");

        } catch (Exception e) {

            getServletContext().log("Admin login failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to process admin login."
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

        byte[] expectedHash =
                Base64.getDecoder().decode(parts[2]);

        if (salt.length != 16 || expectedHash.length != 32) {
            return false;
        }

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                expectedHash.length * 8
        );

        byte[] actualHash;

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            actualHash =
                    factory.generateSecret(spec).getEncoded();

        } finally {

            ((PBEKeySpec) spec).clearPassword();
        }

        return MessageDigest.isEqual(
                expectedHash,
                actualHash
        );
    }
}