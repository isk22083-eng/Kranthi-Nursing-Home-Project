package com.kranthi.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.kranthi.dao.AppointmentDAO;
import com.kranthi.dao.AppointmentDAO.Appointment;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/patient-dashboard")
public class PatientDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                session.getAttribute("patientId") == null) {

            response.sendRedirect("login.html");
            return;
        }

        int patientId =
                (Integer) session.getAttribute("patientId");

        String patientName =
                (String) session.getAttribute("patientName");

        String csrfToken =
                (String) session.getAttribute("csrfToken");

        if (csrfToken == null || csrfToken.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Security token unavailable. Please log in again."
            );
            return;
        }

        String contextPath = request.getContextPath();

        AppointmentDAO appointmentDAO = new AppointmentDAO();

        List<Appointment> appointments =
                appointmentDAO.getAppointmentsByPatientId(patientId);

        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();

        int totalAppointments = appointments.size();
        int pendingAppointments = 0;
        int approvedAppointments = 0;
        int completedAppointments = 0;

        for (Appointment appointment : appointments) {

            String status = appointment.getStatus();

            if ("PENDING".equalsIgnoreCase(status)) {
                pendingAppointments++;
            } else if ("APPROVED".equalsIgnoreCase(status)) {
                approvedAppointments++;
            } else if ("COMPLETED".equalsIgnoreCase(status)) {
                completedAppointments++;
            }
        }

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");

        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Patient Dashboard | Kranthi Nursing Home</title>");

        out.println("<link rel='preconnect' href='https://fonts.googleapis.com'>");
        out.println("<link rel='preconnect' href='https://fonts.gstatic.com' crossorigin>");
        out.println("<link href='https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;500;600;700&display=swap' rel='stylesheet'>");

        out.println("<link rel='stylesheet' href='" +
                contextPath + "/css/styles.css'>");

        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'>");

        out.println("</head>");

        out.println("<body class='patient-dashboard-page'>");

        // HEADER
        out.println("<header class='patient-dashboard-header'>");

        out.println("<div class='dashboard-header-inner'>");

        out.println("<div class='dashboard-brand'>");
        out.println("<div class='dashboard-brand-icon'>");
        out.println("<i class='fas fa-hospital'></i>");
        out.println("</div>");

        out.println("<div>");
        out.println("<h1>Kranthi Nursing Home</h1>");
        out.println("<p>Patient Portal</p>");
        out.println("</div>");

        out.println("</div>");

        out.println("<span class='dashboard-secure-label'>");
        out.println("<i class='fas fa-shield-alt'></i> Secure Dashboard");
        out.println("</span>");

        out.println("</div>");
        out.println("</header>");

        // MAIN CONTENT
        out.println("<main class='patient-dashboard-container'>");

        // WELCOME SECTION
        out.println("<section class='dashboard-welcome'>");

        out.println("<div>");
        out.println("<span class='dashboard-welcome-label'>PATIENT PORTAL</span>");

        out.println("<h2>Welcome, " +
                escapeHtml(patientName) + "!</h2>");

        out.println("<p>Manage your appointments and view your healthcare activity.</p>");
        out.println("</div>");

        out.println("<div class='dashboard-welcome-icon'>");
        out.println("<i class='fas fa-user-doctor'></i>");
        out.println("</div>");

        out.println("</section>");

        // PATIENT INFORMATION
        out.println("<section class='dashboard-patient-card'>");

        out.println("<div class='dashboard-section-title'>");
        out.println("<div class='dashboard-title-icon'>");
        out.println("<i class='fas fa-user'></i>");
        out.println("</div>");

        out.println("<div>");
        out.println("<h3>Patient Information</h3>");
        out.println("<p>Your registered account details</p>");
        out.println("</div>");

        out.println("</div>");

        out.println("<div class='dashboard-patient-info'>");

        out.println("<div>");
        out.println("<span>Patient ID</span>");
        out.println("<strong>" + patientId + "</strong>");
        out.println("</div>");

        out.println("<div>");
        out.println("<span>Patient Name</span>");
        out.println("<strong>" + escapeHtml(patientName) + "</strong>");
        out.println("</div>");

        out.println("</div>");

        out.println("</section>");

        // APPOINTMENT SUMMARY
        out.println("<section class='dashboard-stats'>");

        out.println("<div class='dashboard-stat-card'>");
        out.println("<div class='dashboard-stat-icon total-icon'>");
        out.println("<i class='fas fa-calendar-check'></i>");
        out.println("</div>");
        out.println("<div>");
        out.println("<span>Total Appointments</span>");
        out.println("<strong>" + totalAppointments + "</strong>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='dashboard-stat-card'>");
        out.println("<div class='dashboard-stat-icon pending-icon'>");
        out.println("<i class='fas fa-clock'></i>");
        out.println("</div>");
        out.println("<div>");
        out.println("<span>Pending</span>");
        out.println("<strong>" + pendingAppointments + "</strong>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='dashboard-stat-card'>");
        out.println("<div class='dashboard-stat-icon approved-icon'>");
        out.println("<i class='fas fa-check-circle'></i>");
        out.println("</div>");
        out.println("<div>");
        out.println("<span>Approved</span>");
        out.println("<strong>" + approvedAppointments + "</strong>");
        out.println("</div>");
        out.println("</div>");

        out.println("<div class='dashboard-stat-card'>");
        out.println("<div class='dashboard-stat-icon completed-icon'>");
        out.println("<i class='fas fa-clipboard-check'></i>");
        out.println("</div>");
        out.println("<div>");
        out.println("<span>Completed</span>");
        out.println("<strong>" + completedAppointments + "</strong>");
        out.println("</div>");
        out.println("</div>");

        out.println("</section>");

        // APPOINTMENT BOOKING
        out.println("<section class='dashboard-content-card' id='book-appointment'>");

        out.println("<div class='dashboard-section-title'>");

        out.println("<div class='dashboard-title-icon'>");
        out.println("<i class='fas fa-calendar-plus'></i>");
        out.println("</div>");

        out.println("<div>");
        out.println("<h3>Book an Appointment</h3>");
        out.println("<p>Fill in the details to request a hospital appointment.</p>");
        out.println("</div>");

        out.println("</div>");

        out.println("<form action='" + contextPath +
                "/book-appointment' method='post' class='appointment-form'>");

        out.println("<input type='hidden' name='csrfToken' value='" +
                escapeHtml(csrfToken) + "'>");

        out.println("<div class='dashboard-form-grid'>");

        // DATE
        out.println("<div class='form-group'>");
        out.println("<label for='appointmentDate'>Appointment Date</label>");
        out.println("<input type='date' id='appointmentDate' name='appointmentDate' required>");
        out.println("</div>");

        // TIME
        out.println("<div class='form-group'>");
        out.println("<label>Appointment Time</label>");

        out.println("<div class='time-fields'>");

        out.println("<select name='appointmentHour' required>");
        out.println("<option value=''>Hour</option>");

        for (int hour = 1; hour <= 12; hour++) {
            out.println("<option value='" + hour + "'>" +
                    String.format("%02d", hour) + "</option>");
        }

        out.println("</select>");

        out.println("<select name='appointmentMinute' required>");
        out.println("<option value=''>Minute</option>");

        for (int minute = 0; minute < 60; minute += 5) {
            out.println("<option value='" + minute + "'>" +
                    String.format("%02d", minute) + "</option>");
        }

        out.println("</select>");

        out.println("<select name='appointmentPeriod' required>");
        out.println("<option value=''>AM / PM</option>");
        out.println("<option value='AM'>AM</option>");
        out.println("<option value='PM'>PM</option>");
        out.println("</select>");

        out.println("</div>");
        out.println("</div>");

        // REASON
        out.println("<div class='form-group dashboard-reason-group'>");
        out.println("<label for='reason'>Reason for Appointment</label>");
        out.println("<textarea id='reason' name='reason' maxlength='255' placeholder='Briefly describe the reason for your visit...' required></textarea>");
        out.println("</div>");

        out.println("</div>");

        out.println("<button type='submit' class='patient-btn dashboard-book-btn'>");
        out.println("<i class='fas fa-calendar-check'></i> Book Appointment");
        out.println("</button>");

        out.println("</form>");

        out.println("</section>");

        // APPOINTMENT HISTORY
        out.println("<section class='dashboard-content-card appointment-history' id='appointment-history'>");

        out.println("<div class='dashboard-section-title'>");

        out.println("<div class='dashboard-title-icon'>");
        out.println("<i class='fas fa-history'></i>");
        out.println("</div>");

        out.println("<div>");
        out.println("<h3>My Appointment History</h3>");
        out.println("<p>View and manage your appointment requests.</p>");
        out.println("</div>");

        out.println("</div>");

        if (appointments.isEmpty()) {

            out.println("<div class='dashboard-empty-state'>");
            out.println("<div><i class='fas fa-calendar-xmark'></i></div>");
            out.println("<h4>No Appointments Yet</h4>");
            out.println("<p>You haven't booked any appointments. Book your first appointment to get started.</p>");
            out.println("<a href='#book-appointment' class='patient-btn'>");
            out.println("Book an Appointment");
            out.println("</a>");
            out.println("</div>");

        } else {

            out.println("<div class='appointment-table-container'>");

            out.println("<table class='dashboard-appointment-table'>");

            out.println("<thead>");
            out.println("<tr>");
            out.println("<th>Appointment ID</th>");
            out.println("<th>Date</th>");
            out.println("<th>Time</th>");
            out.println("<th>Reason</th>");
            out.println("<th>Status</th>");
            out.println("<th>Action</th>");
            out.println("</tr>");
            out.println("</thead>");

            out.println("<tbody>");

            for (Appointment appointment : appointments) {

                String status = appointment.getStatus();

                out.println("<tr>");

                out.println("<td data-label='Appointment ID'>");
                out.println("#" + appointment.getAppointmentId());
                out.println("</td>");

                out.println("<td data-label='Date'>");
                out.println(escapeHtml(appointment.getAppointmentDate()));
                out.println("</td>");

                out.println("<td data-label='Time'>");
                out.println(escapeHtml(appointment.getAppointmentTime()));
                out.println("</td>");

                out.println("<td data-label='Reason'>");
                out.println(escapeHtml(appointment.getReason()));
                out.println("</td>");

                out.println("<td data-label='Status'>");
                out.println("<span class='appointment-status " +
                        getStatusClass(status) + "'>");
                out.println(escapeHtml(status));
                out.println("</span>");
                out.println("</td>");

                out.println("<td data-label='Action'>");

                if ("PENDING".equalsIgnoreCase(status)) {

                    out.println("<form action='" + contextPath +
                            "/cancel-appointment' method='post' class='dashboard-cancel-form'>");

                    out.println("<input type='hidden' name='csrfToken' value='" +
                            escapeHtml(csrfToken) + "'>");

                    out.println("<input type='hidden' name='appointmentId' value='" +
                            appointment.getAppointmentId() + "'>");

                    out.println("<button type='submit' class='dashboard-cancel-btn'>");
                    out.println("<i class='fas fa-times'></i> Cancel");
                    out.println("</button>");

                    out.println("</form>");

                } else {

                    out.println("<span class='dashboard-no-action'>—</span>");

                }

                out.println("</td>");

                out.println("</tr>");
            }

            out.println("</tbody>");
            out.println("</table>");

            out.println("</div>");
        }

        out.println("</section>");

        // LOGOUT
        out.println("<div class='dashboard-logout-area'>");

        out.println("<form action='" + contextPath +
                "/logout' method='post'>");

        out.println("<input type='hidden' name='csrfToken' value='" +
                escapeHtml(csrfToken) + "'>");

        out.println("<button type='submit' class='patient-btn patient-logout-btn'>");
        out.println("<i class='fas fa-right-from-bracket'></i> Logout");
        out.println("</button>");

        out.println("</form>");
        out.println("</div>");

        out.println("</main>");

        // FOOTER
        out.println("<footer class='dashboard-footer'>");
        out.println("<p>&copy; " + java.time.Year.now().getValue() +
                " Kranthi Nursing Home. All rights reserved.</p>");
        out.println("</footer>");

        out.println("<script src='" + contextPath +
                "/js/script.js' defer></script>");

        out.println("</body>");
        out.println("</html>");
    }

    private String getStatusClass(String status) {

        if (status == null) {
            return "status-default";
        }

        switch (status.toUpperCase()) {
            case "PENDING":
                return "status-pending";

            case "APPROVED":
                return "status-approved";

            case "REJECTED":
                return "status-rejected";

            case "CANCELLED":
                return "status-cancelled";

            case "COMPLETED":
                return "status-completed";

            default:
                return "status-default";
        }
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