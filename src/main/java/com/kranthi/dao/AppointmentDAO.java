package com.kranthi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.kranthi.util.DBConnection;

public class AppointmentDAO {

    public static class Appointment {

        private int appointmentId;
        private String appointmentDate;
        private String appointmentTime;
        private String reason;
        private String status;

        public Appointment(int appointmentId, String appointmentDate,
                           String appointmentTime, String reason,
                           String status) {

            this.appointmentId = appointmentId;
            this.appointmentDate = appointmentDate;
            this.appointmentTime = appointmentTime;
            this.reason = reason;
            this.status = status;
        }

        public int getAppointmentId() {
            return appointmentId;
        }

        public String getAppointmentDate() {
            return appointmentDate;
        }

        public String getAppointmentTime() {
            return appointmentTime;
        }

        public String getReason() {
            return reason;
        }

        public String getStatus() {
            return status;
        }
    }

    // CHECK WHETHER PATIENT ALREADY HAS AN ACTIVE APPOINTMENT
    public boolean appointmentExists(
            int patientId,
            java.sql.Date appointmentDate,
            java.sql.Time appointmentTime) {

        String sql =
                "SELECT COUNT(*) FROM appointments " +
                "WHERE patient_id = ? " +
                "AND appointment_date = ? " +
                "AND appointment_time = ? " +
                "AND status IN ('PENDING', 'APPROVED')";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                throw new SQLException("Database connection unavailable.");
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);
                ps.setDate(2, appointmentDate);
                ps.setTime(3, appointmentTime);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Error checking duplicate appointment.");
            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to check existing appointments.", e);
        }

        return false;
    }

    // RETRIEVE PATIENT APPOINTMENT HISTORY
    public List<Appointment> getAppointmentsByPatientId(int patientId) {

        List<Appointment> appointments = new ArrayList<>();

        String sql = "SELECT appointment_id, appointment_date, " +
                     "appointment_time, reason, status " +
                     "FROM appointments " +
                     "WHERE patient_id = ? " +
                     "ORDER BY appointment_date DESC, appointment_time DESC";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection is unavailable.");
                return appointments;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, patientId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Appointment appointment = new Appointment(
                                rs.getInt("appointment_id"),
                                rs.getDate("appointment_date").toString(),
                                rs.getTime("appointment_time").toString(),
                                rs.getString("reason"),
                                rs.getString("status")
                        );

                        appointments.add(appointment);
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving appointment history.");
            e.printStackTrace();
        }

        return appointments;
    }
}