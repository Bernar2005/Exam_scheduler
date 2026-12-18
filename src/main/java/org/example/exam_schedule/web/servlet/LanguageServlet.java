package org.example.exam_schedule.web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

@WebServlet("/set-language")
public class LanguageServlet extends BaseServlet {
    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("en", "es");
    private static final Map<String, String> LOCAL_REDIRECTS = Map.of(
            "/dashboard", "/dashboard",
            "/subjects", "/subjects",
            "/topics", "/topics",
            "/sessions", "/sessions",
            "/calendar", "/calendar",
            "/progress", "/progress",
            "/admin/users", "/admin/users");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String lang = request.getParameter("lang");
        if (lang != null && SUPPORTED_LANGUAGES.contains(lang)) {
            request.getSession().setAttribute("lang", lang);
        }

        String redirect = LOCAL_REDIRECTS.getOrDefault(request.getParameter("redirect"), "/dashboard");
        response.sendRedirect(request.getContextPath() + redirect);
    }
}
