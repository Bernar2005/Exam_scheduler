package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.ProgressDao;
import org.example.exam_schedule.dao.SessionDao;
import org.example.exam_schedule.dao.SubjectDao;
import org.example.exam_schedule.dao.TopicDao;
import org.example.exam_schedule.model.DashboardData;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.WeeklyStudyHour;
import org.example.exam_schedule.service.DashboardService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(DashboardServlet.class.getName());
    private final SubjectDao subjectDao = new SubjectDao();
    private final TopicDao topicDao = new TopicDao();
    private final SessionDao sessionDao = new SessionDao();
    private final DashboardService dashboardService = new DashboardService(sessionDao, new ProgressDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/dashboard");

        try {
            Object languageAttribute = request.getAttribute("activeLanguage");
            String language = languageAttribute instanceof String ? (String) languageAttribute : "en";
            Locale locale = Locale.forLanguageTag(language);

            DashboardData dashboardData = dashboardService.loadDashboardData(currentUser.getUserId(), locale);
            request.setAttribute("dashboardData", dashboardData);
            request.setAttribute("maxWeeklyMinutes", findMaxWeeklyMinutes(dashboardData.getWeeklyStudyHours()));
            request.setAttribute("subjectCount", subjectDao.countByUserId(currentUser.getUserId()));
            request.setAttribute("topicCount", topicDao.countByUserId(currentUser.getUserId()));
            request.setAttribute("sessionCount", sessionDao.countByUserId(currentUser.getUserId()));

            forward(request, response, "dashboard.jsp");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Dashboard loading failed.", ex);
            request.setAttribute("errorMessage", "Could not load dashboard metrics. Please try again.");
            forward(request, response, "error.jsp");
        }
    }

    private int findMaxWeeklyMinutes(List<WeeklyStudyHour> weeklyStudyHours) {
        return weeklyStudyHours.stream()
                .mapToInt(WeeklyStudyHour::getMinutesStudied)
                .max()
                .orElse(1);
    }
}
