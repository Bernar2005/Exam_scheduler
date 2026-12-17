package org.example.exam_schedule.service;

import org.example.exam_schedule.dao.ProgressDao;
import org.example.exam_schedule.dao.SessionDao;
import org.example.exam_schedule.model.DashboardData;
import org.example.exam_schedule.model.StudySession;
import org.example.exam_schedule.model.WeeklyStudyHour;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardService {
    private static final int WEEKLY_TARGET_MINUTES = 600;
    private final SessionDao sessionDao;
    private final ProgressDao progressDao;

    public DashboardService(SessionDao sessionDao, ProgressDao progressDao) {
        this.sessionDao = sessionDao;
        this.progressDao = progressDao;
    }

    public DashboardData loadDashboardData(int userId, Locale locale) {
        DashboardData dashboardData = new DashboardData();

        progressDao.refreshProgressForUser(userId);
        dashboardData.setProgressSummaries(progressDao.findByUserId(userId));
        dashboardData.setUpcomingSessions(sessionDao.findUpcomingByUserId(userId, 6));

        LocalDate today = LocalDate.now();
        LocalDate sevenDaysAgo = today.minusDays(6);
        List<StudySession> weekSessions = sessionDao.findByDateRange(userId, sevenDaysAgo, today);
        dashboardData.setWeeklyStudyHours(toWeeklyStudyHours(weekSessions, sevenDaysAgo, locale));
        dashboardData.setWeakTopics(sessionDao.findWeakTopics(userId, 60, 5));

        int streakDays = calculateStreakDays(sessionDao.findCompletedSessionDatesDesc(userId));
        dashboardData.setStreakDays(streakDays);

        int weeklyMinutes = sessionDao.findCompletedMinutesBetween(userId, sevenDaysAgo, today);
        dashboardData.setWeeklyTargetMinutes(WEEKLY_TARGET_MINUTES);
        dashboardData.setBadges(buildBadges(streakDays, weeklyMinutes));

        return dashboardData;
    }

    private List<WeeklyStudyHour> toWeeklyStudyHours(List<StudySession> sessions, LocalDate startDate, Locale locale) {
        Map<LocalDate, Integer> dayToMinutes = new LinkedHashMap<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = startDate.plusDays(i);
            dayToMinutes.put(day, 0);
        }

        for (StudySession session : sessions) {
            if ("completed".equalsIgnoreCase(session.getStatus())) {
                dayToMinutes.computeIfPresent(session.getScheduledDate(),
                        (day, minutes) -> minutes + session.getDuration());
            }
        }

        List<WeeklyStudyHour> weeklyStudyHours = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entry : dayToMinutes.entrySet()) {
            DayOfWeek dayOfWeek = entry.getKey().getDayOfWeek();
            String label = dayOfWeek.getDisplayName(TextStyle.SHORT, locale);
            weeklyStudyHours.add(new WeeklyStudyHour(label, entry.getValue()));
        }
        return weeklyStudyHours;
    }

    private int calculateStreakDays(List<LocalDate> completedDatesDesc) {
        if (completedDatesDesc.isEmpty()) {
            return 0;
        }
        LocalDate today = LocalDate.now();
        LocalDate latest = completedDatesDesc.getFirst();
        if (latest.isBefore(today.minusDays(1))) {
            return 0;
        }

        int streak = 1;
        LocalDate expectedPrevious = latest.minusDays(1);
        for (int i = 1; i < completedDatesDesc.size(); i++) {
            LocalDate current = completedDatesDesc.get(i);
            if (current.isEqual(expectedPrevious)) {
                streak++;
                expectedPrevious = expectedPrevious.minusDays(1);
            } else if (current.isBefore(expectedPrevious)) {
                break;
            }
        }
        return streak;
    }

    private List<String> buildBadges(int streakDays, int weeklyMinutes) {
        List<String> badges = new ArrayList<>();
        if (streakDays >= 3) {
            badges.add("Consistency Starter");
        }
        if (streakDays >= 7) {
            badges.add("One Week Momentum");
        }
        if (weeklyMinutes >= WEEKLY_TARGET_MINUTES) {
            badges.add("Weekly Goal Crusher");
        }
        if (weeklyMinutes >= WEEKLY_TARGET_MINUTES * 2) {
            badges.add("Deep Focus Champion");
        }
        return badges;
    }
}
