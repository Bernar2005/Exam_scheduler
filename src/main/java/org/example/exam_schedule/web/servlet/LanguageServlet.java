package org.example.exam_schedule.web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

@WebServlet("/set-language")
public class LanguageServlet extends BaseServlet {
    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("en", "es");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String lang = request.getParameter("lang");
        String redirect = request.getParameter("redirect");

        if (lang != null && SUPPORTED_LANGUAGES.contains(lang)) {
            request.getSession().setAttribute("lang", lang);
        }

        if (redirect == null || redirect.isBlank() || !redirect.startsWith("/")) {
            redirect = "/dashboard";
        }
        response.sendRedirect(request.getContextPath() + redirect);
    }
}
