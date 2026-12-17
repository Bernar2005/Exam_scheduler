package org.example.exam_schedule.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CalendarDay {
    private final LocalDate date;
    private final boolean inCurrentMonth;
    private final List<StudySession> sessions = new ArrayList<>();

    public CalendarDay(LocalDate date, boolean inCurrentMonth) {
        this.date = date;
        this.inCurrentMonth = inCurrentMonth;
    }

    public LocalDate getDate() {
        return date;
    }

    public boolean isInCurrentMonth() {
        return inCurrentMonth;
    }

    public List<StudySession> getSessions() {
        return sessions;
    }

    public void addSession(StudySession session) {
        sessions.add(session);
    }
}
