package org.example.exam_schedule.web.filter;

import org.example.exam_schedule.util.ApiSession;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;
import java.util.logging.Logger;

@WebFilter("/*")
public class CsrfFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(CsrfFilter.class.getName());
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final String CSRF_SESSION_ATTRIBUTE = "csrfToken";
    private static final String CSRF_REQUEST_ATTRIBUTE = "csrfToken";
    private static final String CSRF_PARAMETER = "_csrf";
    private static final Set<String> PROTECTED_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String path = getContextRelativePath(httpRequest);

        // API sessions are signed so they survive container restarts and scaling.
        if (path.startsWith("/api/v1/")) {
            httpResponse.setHeader("Cache-Control", "no-store");
            if (PROTECTED_METHODS.contains(httpRequest.getMethod()) && !ApiSession.validCsrf(httpRequest)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json");
                httpResponse.setCharacterEncoding("UTF-8");
                httpResponse.getWriter().write("{\"error\":{\"code\":\"csrf_invalid\",\"message\":\"Fetch /api/v1/auth/csrf and send its token in X-CSRF-Token.\"}}");
                return;
            }
            chain.doFilter(request, response);
            return;
        }
        if (isStaticAsset(path) || (("GET".equals(httpRequest.getMethod()) || "HEAD".equals(httpRequest.getMethod())) && !BrowserRoutes.isPage(path))) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession();

        String sessionToken = ensureToken(session);
        request.setAttribute(CSRF_REQUEST_ATTRIBUTE, sessionToken);

        String method = httpRequest.getMethod();
        if (PROTECTED_METHODS.contains(method) && !isRequestTokenValid(httpRequest, sessionToken)) {
            LOGGER.warning(() -> "Blocked request due to invalid CSRF token: " + method + " " + httpRequest.getRequestURI());
            if (path.startsWith("/api/")) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json");
                httpResponse.setCharacterEncoding("UTF-8");
                httpResponse.getWriter().write("{\"error\":{\"code\":\"csrf_invalid\",\"message\":\"Fetch /api/v1/auth/csrf and send its token in X-CSRF-Token.\"}}");
                return;
            }
            // Never process or replay credentials when the form has expired.
            // Redirect to a fresh GET so refreshing cannot resubmit the POST.
            if (method.equals("POST") && (path.equals("/login") || path.equals("/register"))) {
                httpResponse.setHeader("Cache-Control", "no-store");
                httpResponse.setStatus(HttpServletResponse.SC_SEE_OTHER);
                httpResponse.setHeader("Location", httpRequest.getContextPath() + path + "?expired=1");
                return;
            }
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid security token. Refresh the page and try again.");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isStaticAsset(String path) {
        return path.startsWith("/assets/");
    }

    private String getContextRelativePath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (uri.startsWith(contextPath)) {
            return uri.substring(contextPath.length());
        }
        return uri;
    }

    private String ensureToken(HttpSession session) {
        Object existing = session.getAttribute(CSRF_SESSION_ATTRIBUTE);
        if (existing instanceof String existingToken && !existingToken.isBlank()) {
            return existingToken;
        }
        String generated = generateToken();
        session.setAttribute(CSRF_SESSION_ATTRIBUTE, generated);
        return generated;
    }

    private boolean isRequestTokenValid(HttpServletRequest request, String sessionToken) {
        String requestToken = request.getParameter(CSRF_PARAMETER);
        if (requestToken == null || requestToken.isBlank()) {
            requestToken = request.getHeader("X-CSRF-Token");
        }
        if (requestToken == null || requestToken.isBlank()) {
            String authorization = request.getHeader("Authorization");
            if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
                requestToken = authorization.substring(7).trim();
            }
        }
        return sessionToken.equals(requestToken);
    }

    private String generateToken() {
        byte[] tokenBytes = new byte[32];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }
}
