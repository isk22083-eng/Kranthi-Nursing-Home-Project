package com.kranthi.util;

import java.io.Console;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AdminSetup {

    private static final int ITERATIONS = 310000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public static void main(String[] args) {

        Console console = System.console();

        if (console == null) {
            System.out.println(
                "ERROR: Run this program directly from a terminal."
            );
            return;
        }

        String username = "admin";

        char[] password = console.readPassword(
                "Enter password for admin: "
        );

        if (password == null || password.length < 8 ||
                password.length > 128) {

            System.out.println(
                "Password must contain 8 to 128 characters."
            );
            return;
        }

        char[] confirmPassword = console.readPassword(
                "Confirm admin password: "
        );

        if (!java.util.Arrays.equals(password, confirmPassword)) {

            System.out.println("Passwords do not match.");

            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirmPassword, '\0');

            return;
        }

        try {

            String passwordHash = hashPassword(password);

            String checkSql =
                    "SELECT admin_id FROM admins WHERE username = ?";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    System.out.println("Database connection failed.");
                    return;
                }

                try (PreparedStatement check =
                        con.prepareStatement(checkSql)) {

                    check.setString(1, username);

                    try (ResultSet rs = check.executeQuery()) {

                        if (rs.next()) {
                            System.out.println(
                                "Admin account already exists."
                            );
                            return;
                        }
                    }
                }

                String insertSql =
                        "INSERT INTO admins (username, password_hash) " +
                        "VALUES (?, ?)";

                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {

                    ps.setString(1, username);
                    ps.setString(2, passwordHash);

                    ps.executeUpdate();

                    System.out.println(
                        "Admin account created successfully!"
                    );
                }
            }

        } catch (Exception e) {

            System.out.println("Admin account creation failed.");
            e.printStackTrace();

        } finally {

            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirmPassword, '\0');
        }
    }

    private static String hashPassword(char[] password)
            throws Exception {

        byte[] salt = new byte[SALT_LENGTH];

        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return ITERATIONS + ":" +
                    Base64.getEncoder().encodeToString(salt) + ":" +
                    Base64.getEncoder().encodeToString(hash);

        } finally {

            spec.clearPassword();
        }
    }
}