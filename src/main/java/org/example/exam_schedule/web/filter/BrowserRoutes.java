package org.example.exam_schedule.web.filter;

import java.util.Set;

/** Browser pages that need a session. Unknown GETs must not issue cookies. */
public final class BrowserRoutes {
    private static final Set<String> PAGES=Set.of("/", "/index.jsp", "/login", "/register",
            "/logout", "/dashboard", "/subjects", "/topics", "/sessions", "/calendar",
            "/progress", "/admin/users", "/set-language");
    private BrowserRoutes() {}
    public static boolean isPage(String path) { return PAGES.contains(path); }
}
