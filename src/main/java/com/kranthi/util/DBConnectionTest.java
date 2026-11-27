package com.kranthi.util;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        System.out.println("================================");

        System.out.println("KRANTHI NURSING HOME");

        System.out.println("JDBC CONNECTION TEST");

        System.out.println("================================");

        try (Connection con = DBConnection.getConnection()) {

            if (con != null) {

                System.out.println("Database: Connected");

                System.out.println("Connection Status: SUCCESS");

            } else {

                System.out.println("Database: Not Connected");

                System.out.println("Connection Status: FAILED");
            }

        } catch (SQLException e) {

            System.out.println("Error while closing connection!");

            e.printStackTrace();
        }
    }
}