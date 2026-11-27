
package com.kranthi.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin-logout")
public class AdminLogoutServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify admin session
        if (session == null ||
                !"ADMIN".equals(session.getAttribute("role")) ||
                session.getAttribute("adminId") == null) {

            response.sendRedirect("admin-login.html");
            return;
        }

        // =====================================
        // CSRF TOKEN VALIDATION
        // =====================================

        String sessionToken =
                (String) session.getAttribute("csrfToken");

        String requestToken =
                request.getParameter("csrfToken");

        if (sessionToken == null ||
                requestToken == null ||
                !MessageDigest.isEqual(
                        sessionToken.getBytes(StandardCharsets.UTF_8),
                        requestToken.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Invalid security token. Please refresh the dashboard."
            );
            return;
        }

        // Invalidate admin session
        session.invalidate();

        response.sendRedirect("admin-login.html?logout=success");
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.sendError(
                HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Please use the Logout button."
        );
    }
}