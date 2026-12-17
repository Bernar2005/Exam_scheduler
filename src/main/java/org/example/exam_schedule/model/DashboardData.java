package org.example.exam_schedule.model;

import java.util.ArrayList;
import java.util.List;

public class DashboardData {
    private List<StudySession> upcomingSessions = new ArrayList<>();
    private List<ProgressSummary> progressSummaries = new ArrayList<>();
    private List<WeeklyStudyHour> weeklyStudyHours = new ArrayList<>();
    private List<WeakTopic> weakTopics = new ArrayList<>();
    private int streakDays;
    private List<String> badges = new ArrayList<>();
    private int weeklyTargetMinutes;

    public List<StudySession> getUpcomingSessions() {
        return upcomingSessions;
    }

    public void setUpcomingSessions(List<StudySession> upcomingSessions) {
        this.upcomingSessions = upcomingSessions;
    }

    public List<ProgressSummary> getProgressSummaries() {
        return progressSummaries;
    }

    public void setProgressSummaries(List<ProgressSummary> progressSummaries) {
        this.progressSummaries = progressSummaries;
    }

    public List<WeeklyStudyHour> getWeeklyStudyHours() {
        return weeklyStudyHours;
    }

    public void setWeeklyStudyHours(List<WeeklyStudyHour> weeklyStudyHours) {
        this.weeklyStudyHours = weeklyStudyHours;
    }

    public List<WeakTopic> getWeakTopics() {
        return weakTopics;
    }

    public void setWeakTopics(List<WeakTopic> weakTopics) {
        this.weakTopics = weakTopics;
    }

    public int getStreakDays() {
        return streakDays;
    }

    public void setStreakDays(int streakDays) {
        this.streakDays = streakDays;
    }

    public List<String> getBadges() {
        return badges;
    }

    public void setBadges(List<String> badges) {
        this.badges = badges;
    }

    public int getWeeklyTargetMinutes() {
        return weeklyTargetMinutes;
    }

    public void setWeeklyTargetMinutes(int weeklyTargetMinutes) {
        this.weeklyTargetMinutes = weeklyTargetMinutes;
    }
}
