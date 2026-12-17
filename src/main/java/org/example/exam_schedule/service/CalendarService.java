package org.example.exam_schedule.service;

import org.example.exam_schedule.model.CalendarDay;
import org.example.exam_schedule.model.StudySession;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CalendarService {

    public List<CalendarDay> buildMonthGrid(YearMonth yearMonth, List<StudySession> monthSessions) {
        Map<LocalDate, List<StudySession>> sessionsByDate = groupByDate(monthSessions);
        List<CalendarDay> days = new ArrayList<>();

        LocalDate firstDay = yearMonth.atDay(1);
        int offset = firstDay.getDayOfWeek().getValue() % DayOfWeek.SUNDAY.getValue();
        LocalDate gridStartDate = firstDay.minusDays(offset);

        for (int i = 0; i < 42; i++) {
            LocalDate currentDate = gridStartDate.plusDays(i);
            boolean inCurrentMonth = currentDate.getMonth().equals(yearMonth.getMonth());
            CalendarDay calendarDay = new CalendarDay(currentDate, inCurrentMonth);
            List<StudySession> daySessions = sessionsByDate.get(currentDate);
            if (daySessions != null) {
                daySessions.forEach(calendarDay::addSession);
            }
            days.add(calendarDay);
        }
        return days;
    }

    private Map<LocalDate, List<StudySession>> groupByDate(List<StudySession> sessions) {
        Map<LocalDate, List<StudySession>> grouped = new HashMap<>();
        for (StudySession session : sessions) {
            grouped.computeIfAbsent(session.getScheduledDate(), key -> new ArrayList<>()).add(session);
        }
        return grouped;
    }
}
