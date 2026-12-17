package org.example.exam_schedule.web.servlet;

import org.example.exam_schedule.dao.SessionDao;
import org.example.exam_schedule.model.CalendarDay;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.model.StudySession;
import org.example.exam_schedule.service.CalendarService;
import org.example.exam_schedule.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/calendar")
public class CalendarServlet extends BaseServlet {
    private static final Logger LOGGER = Logger.getLogger(CalendarServlet.class.getName());
    private final SessionDao sessionDao = new SessionDao();
    private final CalendarService calendarService = new CalendarService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SessionUser currentUser = getSessionUser(request);
        if (currentUser == null) {
            redirect(request, response, "/login");
            return;
        }

        moveFlashToRequest(request);
        request.setAttribute("currentPath", "/calendar");

        Integer year = ValidationUtil.parsePositiveInteger(request.getParameter("year"));
        Integer month = ValidationUtil.parsePositiveInteger(request.getParameter("month"));
        YearMonth currentYearMonth;
        if (year != null && month != null && month >= 1 && month <= 12) {
            currentYearMonth = YearMonth.of(year, month);
        } else {
            currentYearMonth = YearMonth.now();
        }

        try {
            LocalDate startDate = currentYearMonth.atDay(1);
            LocalDate endDate = currentYearMonth.atEndOfMonth();
            List<StudySession> monthSessions =
                    sessionDao.findByDateRange(currentUser.getUserId(), startDate, endDate);
            List<CalendarDay> calendarDays = calendarService.buildMonthGrid(currentYearMonth, monthSessions);

            Object languageAttribute = request.getAttribute("activeLanguage");
            String language = languageAttribute instanceof String ? (String) languageAttribute : "en";
            Locale locale = Locale.forLanguageTag(language);
            String monthLabel = currentYearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale));

            YearMonth previousMonth = currentYearMonth.minusMonths(1);
            YearMonth nextMonth = currentYearMonth.plusMonths(1);

            request.setAttribute("calendarDays", calendarDays);
            request.setAttribute("currentMonthLabel", monthLabel);
            request.setAttribute("currentYear", currentYearMonth.getYear());
            request.setAttribute("currentMonth", currentYearMonth.getMonthValue());
            request.setAttribute("prevYear", previousMonth.getYear());
            request.setAttribute("prevMonth", previousMonth.getMonthValue());
            request.setAttribute("nextYear", nextMonth.getYear());
            request.setAttribute("nextMonth", nextMonth.getMonthValue());

            forward(request, response, "calendar.jsp");
        } catch (RuntimeException ex) {
            LOGGER.log(Level.SEVERE, "Unable to load calendar.", ex);
            request.setAttribute("errorMessage", "Could not load the calendar view.");
            forward(request, response, "error.jsp");
        }
    }
}
