package com.kranthi.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.kranthi.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin-dashboard")
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("adminId") == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect("admin-login.html");
            return;
        }

        String username =
                (String) session.getAttribute("adminUsername");

        String csrfToken =
                (String) session.getAttribute("csrfToken");

        if (csrfToken == null || csrfToken.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Security token unavailable. Please log in again."
            );
            return;
        }

        response.setContentType("text/html;charset=UTF-8");

        String contextPath = request.getContextPath();

        String summarySql =
                "SELECT " +
                "(SELECT COUNT(*) FROM patients) AS total_patients, " +
                "(SELECT COUNT(*) FROM appointments) AS total_appointments, " +
                "(SELECT COUNT(*) FROM appointments WHERE status='PENDING') AS pending_appointments, " +
                "(SELECT COUNT(*) FROM appointments WHERE status='APPROVED') AS approved_appointments";

        String patientSql =
                "SELECT patient_id, patient_name, mobile, created_at " +
                "FROM patients ORDER BY created_at DESC";

        String appointmentSql =
                "SELECT a.appointment_id, a.patient_id, " +
                "p.patient_name, p.mobile, " +
                "a.appointment_date, a.appointment_time, " +
                "a.reason, a.status " +
                "FROM appointments a " +
                "INNER JOIN patients p ON a.patient_id = p.patient_id " +
                "ORDER BY a.created_at DESC";

        try (
                Connection con = DBConnection.getConnection();
                PrintWriter out = response.getWriter()
        ) {

            if (con == null) {
                response.sendError(
                        HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Database connection unavailable."
                );
                return;
            }

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'>");

            out.println("<head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Admin Dashboard | Kranthi Nursing Home</title>");

            out.println("<link rel='stylesheet' href='" +
                    contextPath + "/css/styles.css'>");

            out.println("<link rel='preconnect' href='https://fonts.googleapis.com'>");
            out.println("<link rel='preconnect' href='https://fonts.gstatic.com' crossorigin>");

            out.println("<link href='https://fonts.googleapis.com/css2?family=Poppins:wght@400;500;600;700;800&display=swap' rel='stylesheet'>");

            out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");

            out.println("</head>");

            out.println("<body class='admin-dashboard-page'>");

            // HEADER

            out.println("<header class='admin-dashboard-header'>");

            out.println("<div class='admin-header-inner'>");

            out.println("<a href='" + contextPath +
                    "/index.html' class='admin-brand'>");

            out.println("<div class='admin-brand-icon'>");
            out.println("<i class='fas fa-hospital'></i>");
            out.println("</div>");

            out.println("<div>");
            out.println("<h1>Kranthi Nursing Home</h1>");
            out.println("<p>Administration Portal</p>");
            out.println("</div>");

            out.println("</a>");

            out.println("<form action='" + contextPath +
                    "/admin-logout' method='post'>");

            out.println("<input type='hidden' name='csrfToken' value='" +
                    escapeHtml(csrfToken) + "'>");

            out.println("<button type='submit' class='admin-logout-btn'>");
            out.println("<i class='fas fa-sign-out-alt'></i> Logout");
            out.println("</button>");

            out.println("</form>");

            out.println("</div>");
            out.println("</header>");

            // MAIN CONTENT

            out.println("<main class='admin-dashboard-container'>");

            // WELCOME SECTION

            out.println("<section class='admin-welcome'>");

            out.println("<div>");
            out.println("<span class='admin-welcome-label'>ADMINISTRATION</span>");

            out.println("<h2>Welcome, " +
                    escapeHtml(username) + "!</h2>");

            out.println("<p>Manage patients and appointments from your dashboard.</p>");
            out.println("</div>");

            out.println("<div class='admin-welcome-icon'>");
            out.println("<i class='fas fa-user-shield'></i>");
            out.println("</div>");

            out.println("</section>");

            // DASHBOARD SUMMARY

            out.println("<section class='admin-section'>");

            out.println("<div class='admin-section-heading'>");
            out.println("<div>");
            out.println("<span class='admin-section-label'>OVERVIEW</span>");
            out.println("<h2>Dashboard Summary</h2>");
            out.println("</div>");
            out.println("</div>");

            out.println("<div class='admin-summary-grid'>");

            try (
                    PreparedStatement ps = con.prepareStatement(summarySql);
                    ResultSet rs = ps.executeQuery()
            ) {

                if (rs.next()) {

                    int totalPatients = rs.getInt("total_patients");
                    int totalAppointments = rs.getInt("total_appointments");
                    int pendingAppointments = rs.getInt("pending_appointments");
                    int approvedAppointments = rs.getInt("approved_appointments");

                    printSummaryCard(
                            out, "Total Patients",
                            totalPatients, "fa-users", "patients"
                    );

                    printSummaryCard(
                            out, "Total Appointments",
                            totalAppointments, "fa-calendar-check", "appointments"
                    );

                    printSummaryCard(
                            out, "Pending Appointments",
                            pendingAppointments, "fa-clock", "pending"
                    );

                    printSummaryCard(
                            out, "Approved Appointments",
                            approvedAppointments, "fa-circle-check", "approved"
                    );
                }
            }

            out.println("</div>");
            out.println("</section>");

            // REGISTERED PATIENTS

            out.println("<section class='admin-section admin-data-section'>");

            out.println("<div class='admin-section-heading'>");
            out.println("<div>");
            out.println("<span class='admin-section-label'>PATIENT MANAGEMENT</span>");
            out.println("<h2>Registered Patients</h2>");
            out.println("<p>View all patients registered with Kranthi Nursing Home.</p>");
            out.println("</div>");
            out.println("</div>");

            out.println("<div class='admin-table-wrapper'>");
            out.println("<table class='admin-table'>");

            out.println("<thead>");
            out.println("<tr>");
            out.println("<th>Patient ID</th>");
            out.println("<th>Patient Name</th>");
            out.println("<th>Mobile Number</th>");
            out.println("<th>Registration Date</th>");
            out.println("</tr>");
            out.println("</thead>");

            out.println("<tbody>");

            try (
                    PreparedStatement ps = con.prepareStatement(patientSql);
                    ResultSet rs = ps.executeQuery()
            ) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    out.println("<tr>");

                    out.println("<td>#" +
                            rs.getInt("patient_id") + "</td>");

                    out.println("<td class='admin-patient-name'>" +
                            escapeHtml(rs.getString("patient_name")) +
                            "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("mobile")) +
                            "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("created_at")) +
                            "</td>");

                    out.println("</tr>");
                }

                if (!found) {
                    out.println("<tr>");
                    out.println("<td colspan='4' class='admin-empty-state'>");
                    out.println("<i class='fas fa-users'></i>");
                    out.println("<p>No registered patients found.</p>");
                    out.println("</td>");
                    out.println("</tr>");
                }
            }

            out.println("</tbody>");
            out.println("</table>");
            out.println("</div>");

            out.println("</section>");

            // APPOINTMENTS

            out.println("<section class='admin-section admin-data-section'>");

            out.println("<div class='admin-section-heading'>");
            out.println("<div>");
            out.println("<span class='admin-section-label'>APPOINTMENT MANAGEMENT</span>");
            out.println("<h2>Patient Appointments</h2>");
            out.println("<p>Review appointment requests and update their status.</p>");
            out.println("</div>");
            out.println("</div>");

            out.println("<div class='admin-table-wrapper'>");
            out.println("<table class='admin-table admin-appointment-table'>");

            out.println("<thead>");
            out.println("<tr>");
            out.println("<th>Appointment ID</th>");
            out.println("<th>Patient ID</th>");
            out.println("<th>Patient Name</th>");
            out.println("<th>Mobile</th>");
            out.println("<th>Date</th>");
            out.println("<th>Time</th>");
            out.println("<th>Reason</th>");
            out.println("<th>Status</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");
            out.println("</thead>");

            out.println("<tbody>");

            try (
                    PreparedStatement ps = con.prepareStatement(appointmentSql);
                    ResultSet rs = ps.executeQuery()
            ) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    int appointmentId =
                            rs.getInt("appointment_id");

                    String currentStatus =
                            rs.getString("status");

                    out.println("<tr>");

                    out.println("<td>#" + appointmentId + "</td>");

                    out.println("<td>#" +
                            rs.getInt("patient_id") + "</td>");

                    out.println("<td class='admin-patient-name'>" +
                            escapeHtml(rs.getString("patient_name")) +
                            "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("mobile")) +
                            "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("appointment_date")) +
                            "</td>");

                    out.println("<td>" +
                            escapeHtml(rs.getString("appointment_time")) +
                            "</td>");

                    out.println("<td class='admin-reason-cell'>" +
                            escapeHtml(rs.getString("reason")) +
                            "</td>");

                    String statusClass = "status-default";

                    if ("PENDING".equals(currentStatus)) {
                        statusClass = "status-pending";
                    } else if ("APPROVED".equals(currentStatus)) {
                        statusClass = "status-approved";
                    } else if ("REJECTED".equals(currentStatus)) {
                        statusClass = "status-rejected";
                    } else if ("CANCELLED".equals(currentStatus)) {
                        statusClass = "status-cancelled";
                    } else if ("COMPLETED".equals(currentStatus)) {
                        statusClass = "status-completed";
                    }

                    out.println("<td>");
                    out.println("<span class='admin-status " +
                            statusClass + "'>" +
                            escapeHtml(currentStatus) +
                            "</span>");
                    out.println("</td>");

                    // APPROVE / REJECT ACTIONS

                    out.println("<td class='admin-action-cell'>");

                    if ("PENDING".equals(currentStatus)) {

                        out.println("<div class='admin-action-buttons'>");

                        // APPROVE

                        out.println("<form action='" + contextPath +
                                "/admin-update-appointment' method='post'>");

                        out.println("<input type='hidden' name='csrfToken' value='" +
                                escapeHtml(csrfToken) + "'>");

                        out.println("<input type='hidden' name='appointmentId' value='" +
                                appointmentId + "'>");

                        out.println("<button type='submit' name='status' " +
                                "value='APPROVED' class='admin-approve-btn'>");

                        out.println("<i class='fas fa-check'></i> Approve");
                        out.println("</button>");
                        out.println("</form>");

                        // REJECT

                        out.println("<form action='" + contextPath +
                                "/admin-update-appointment' method='post'>");

                        out.println("<input type='hidden' name='csrfToken' value='" +
                                escapeHtml(csrfToken) + "'>");

                        out.println("<input type='hidden' name='appointmentId' value='" +
                                appointmentId + "'>");

                        out.println("<button type='submit' name='status' " +
                                "value='REJECTED' class='admin-reject-btn'>");

                        out.println("<i class='fas fa-times'></i> Reject");
                        out.println("</button>");
                        out.println("</form>");

                        out.println("</div>");

                    } else {

                        out.println("<span class='admin-no-action'>No action available</span>");
                    }

                    out.println("</td>");
                    out.println("</tr>");
                }

                if (!found) {

                    out.println("<tr>");
                    out.println("<td colspan='9' class='admin-empty-state'>");
                    out.println("<i class='fas fa-calendar-xmark'></i>");
                    out.println("<p>No appointments found.</p>");
                    out.println("</td>");
                    out.println("</tr>");
                }
            }

            out.println("</tbody>");
            out.println("</table>");
            out.println("</div>");

            out.println("</section>");

            out.println("</main>");

            // FOOTER

            out.println("<footer class='admin-dashboard-footer'>");
            out.println("<p>&copy; " +
                    java.time.Year.now().getValue() +
                    " Kranthi Nursing Home. All Rights Reserved.</p>");
            out.println("</footer>");

            out.println("</body>");
            out.println("</html>");

        } catch (Exception e) {

            getServletContext().log(
                    "Unable to load admin dashboard.", e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to load admin dashboard."
                );
            }
        }
    }

    // SUMMARY CARD

    private void printSummaryCard(
            PrintWriter out,
            String title,
            int count,
            String icon,
            String type
    ) {

        out.println("<div class='admin-summary-card " +
                "admin-summary-" + type + "'>");

        out.println("<div class='admin-summary-icon'>");
        out.println("<i class='fas " + icon + "'></i>");
        out.println("</div>");

        out.println("<div class='admin-summary-info'>");
        out.println("<p>" + title + "</p>");
        out.println("<h3>" + count + "</h3>");
        out.println("</div>");

        out.println("</div>");
    }

    // HTML OUTPUT PROTECTION

    private String escapeHtml(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}