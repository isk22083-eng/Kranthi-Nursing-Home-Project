package com.kranthi.servlet;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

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

        // INVALIDATE PATIENT SESSION
        session.invalidate();

        response.sendRedirect(
                request.getContextPath() + "/login.html?logout=success"
        );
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