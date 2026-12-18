package org.example.exam_schedule.web.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class LocaleFilter implements Filter {
    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("en", "es");
    private static final String DEFAULT_LANGUAGE = "en";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());
        if (!BrowserRoutes.isPage(path)) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = httpRequest.getSession();

        String requestedLanguage = httpRequest.getParameter("lang");
        if (requestedLanguage != null && SUPPORTED_LANGUAGES.contains(requestedLanguage)) {
            session.setAttribute("lang", requestedLanguage);
        }

        String activeLanguage = (String) session.getAttribute("lang");
        if (activeLanguage == null || !SUPPORTED_LANGUAGES.contains(activeLanguage)) {
            activeLanguage = DEFAULT_LANGUAGE;
            session.setAttribute("lang", activeLanguage);
        }
        request.setAttribute("activeLanguage", activeLanguage);
        request.setAttribute("supportedLanguages", SUPPORTED_LANGUAGES);

        chain.doFilter(request, response);
    }
}
