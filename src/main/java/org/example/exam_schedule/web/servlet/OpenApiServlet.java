package org.example.exam_schedule.web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Serves the contract with the current deployment's API base path. */
@WebServlet("/api-docs/spec.yaml")
public class OpenApiServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try (InputStream input = getServletContext().getResourceAsStream("/openapi.yaml")) {
            if (input == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            String spec = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            spec = spec.replace("  - url: /api/v1", "  - url: " + request.getContextPath() + "/api/v1");
            response.setContentType("application/yaml");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Cache-Control", "no-cache");
            response.getWriter().write(spec);
        }
    }
}
