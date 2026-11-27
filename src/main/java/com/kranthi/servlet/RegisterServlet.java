
package com.kranthi.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import com.kranthi.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final int ITERATIONS = 310000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String patientName = request.getParameter("patientName");
        String mobile = request.getParameter("mobile");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (patientName == null || mobile == null ||
                password == null || confirmPassword == null) {

            showMessage(response, "Invalid registration details.");
            return;
        }

        patientName = patientName.trim();
        mobile = mobile.trim();

        if (patientName.isEmpty() || patientName.length() > 100) {
            showMessage(response, "Please enter a valid patient name.");
            return;
        }

        if (!mobile.matches("[0-9]{10,15}")) {
            showMessage(response, "Please enter a valid mobile number.");
            return;
        }

        if (password.length() < 8 || password.length() > 128) {
            showMessage(response, "Password must contain 8 to 128 characters.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showMessage(response, "Passwords do not match.");
            return;
        }

        String passwordHash;

        try {
            passwordHash = hashPassword(password.toCharArray());
        } catch (Exception e) {
            getServletContext().log("Password hashing failed.", e);
            showMessage(response, "Registration failed. Please try again.");
            return;
        }

        String sql = "INSERT INTO patients " +
                "(patient_name, mobile, password_hash) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                showMessage(response,
                        "Unable to connect to the database. Please try again later.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, patientName);
                ps.setString(2, mobile);
                ps.setString(3, passwordHash);

                ps.executeUpdate();

                showMessage(response,
                        "Registration successful! You can now log in.");

            }

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                showMessage(response,
                        "This mobile number is already registered.");
            } else {
                getServletContext().log("Patient registration failed.", e);
                showMessage(response,
                        "Registration failed. Please try again later.");
            }
        }
    }

    private String hashPassword(char[] password) throws Exception {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
                password,
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        ((PBEKeySpec) spec).clearPassword();

        return ITERATIONS + ":" +
                Base64.getEncoder().encodeToString(salt) + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    private void showMessage(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_OK);

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Patient Registration</title>");
        out.println("</head>");
        out.println("<body style='font-family:Arial;text-align:center;padding:50px;'>");
        out.println("<h2>" + escapeHtml(message) + "</h2>");
        out.println("<p><a href='index.html'>Return to Home</a></p>");
        out.println("</body>");
        out.println("</html>");
    }

    private String escapeHtml(String value) {

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
