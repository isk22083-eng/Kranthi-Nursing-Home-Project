
package com.kranthi.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

import com.kranthi.dao.AppointmentDAO;
import com.kranthi.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/book-appointment")
public class PatientAppointmentServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);

        // CHECK PATIENT LOGIN
        if (session == null ||
                session.getAttribute("patientId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.html"
            );
            return;
        }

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

        int patientId =
                (Integer) session.getAttribute("patientId");

        // GET FORM DATA
        String appointmentDate =
                request.getParameter("appointmentDate");

        String hourValue =
                request.getParameter("appointmentHour");

        String minuteValue =
                request.getParameter("appointmentMinute");

        String period =
                request.getParameter("appointmentPeriod");

        String reason =
                request.getParameter("reason");

        // VALIDATE EMPTY FIELDS
        if (appointmentDate == null || appointmentDate.isBlank()
                || hourValue == null || hourValue.isBlank()
                || minuteValue == null || minuteValue.isBlank()
                || period == null || period.isBlank()
                || reason == null || reason.isBlank()) {

            sendError(response, "Please fill in all appointment fields.");
            return;
        }

        if (reason.trim().length() > 255) {
            sendError(response, "Reason must not exceed 255 characters.");
            return;
        }

        try {

            // VALIDATE DATE
            LocalDate date = LocalDate.parse(appointmentDate);

            if (date.isBefore(LocalDate.now())) {
                sendError(response, "Please select today or a future date.");
                return;
            }

            // VALIDATE TIME
            int hour = Integer.parseInt(hourValue);
            int minute = Integer.parseInt(minuteValue);

            if (hour < 1 || hour > 12) {
                sendError(response, "Invalid hour selected.");
                return;
            }

            if (minute < 0 || minute > 59) {
                sendError(response, "Invalid minute selected.");
                return;
            }

            if (!period.equals("AM") && !period.equals("PM")) {
                sendError(response, "Invalid AM/PM selection.");
                return;
            }

            // CONVERT 12-HOUR FORMAT TO 24-HOUR FORMAT
            int hour24 = hour;

            if (period.equals("AM")) {

                if (hour == 12) {
                    hour24 = 0;
                }

            } else {

                if (hour != 12) {
                    hour24 = hour + 12;
                }
            }

            String timeValue = String.format(
                    "%02d:%02d:00",
                    hour24,
                    minute
            );

            Time appointmentTime = Time.valueOf(timeValue);

            // PREVENT BOOKING PAST TIMES TODAY
            if (date.equals(LocalDate.now()) &&
                    !appointmentTime.toLocalTime().isAfter(LocalTime.now())) {

                sendError(response,
                        "Please select a future time for today's appointment.");
                return;
            }

            // CONVERT DATE FOR DATABASE
            java.sql.Date sqlDate = java.sql.Date.valueOf(date);

            // CHECK FOR DUPLICATE APPOINTMENT
            AppointmentDAO appointmentDAO = new AppointmentDAO();

            boolean alreadyExists = appointmentDAO.appointmentExists(
                    patientId,
                    sqlDate,
                    appointmentTime
            );

            if (alreadyExists) {

                sendError(response,
                        "You already have an appointment booked for this date and time. Please choose another time.");
                return;
            }

            // INSERT APPOINTMENT
            String sql =
                    "INSERT INTO appointments " +
                    "(patient_id, appointment_date, appointment_time, reason) " +
                    "VALUES (?, ?, ?, ?)";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    throw new Exception("Database connection failed.");
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, patientId);
                    ps.setDate(2, sqlDate);
                    ps.setTime(3, appointmentTime);
                    ps.setString(4, reason.trim());

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        sendSuccess(response);
                    } else {
                        sendError(response, "Appointment booking failed.");
                    }
                }
            }

        } catch (NumberFormatException e) {

            sendError(response, "Invalid time values.");

        } catch (Exception e) {

            getServletContext().log("Appointment booking failed.", e);

            sendError(response,
                    "Something went wrong while booking your appointment.");
        }
    }

    private void sendSuccess(HttpServletResponse response)
            throws IOException {

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Appointment Successful</title>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='booking-success'>");
        out.println("<h2>Appointment Booked Successfully!</h2>");
        out.println("<p>Your appointment request has been saved.</p>");
        out.println("<a href='" +
                response.encodeURL("patient-dashboard") +
                "'>Return to Dashboard</a>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    private void sendError(
            HttpServletResponse response,
            String message
    ) throws IOException {

        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Appointment Error</title>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h2>Appointment Booking Failed</h2>");
        out.println("<p>" + escapeHtml(message) + "</p>");
        out.println("<a href='" +
                response.encodeURL("patient-dashboard") +
                "'>Return to Dashboard</a>");
        out.println("</body>");
        out.println("</html>");
    }

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
