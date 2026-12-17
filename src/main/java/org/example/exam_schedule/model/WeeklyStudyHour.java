package org.example.exam_schedule.model;

public class WeeklyStudyHour {
    private String dayLabel;
    private int minutesStudied;

    public WeeklyStudyHour(String dayLabel, int minutesStudied) {
        this.dayLabel = dayLabel;
        this.minutesStudied = minutesStudied;
    }

    public String getDayLabel() {
        return dayLabel;
    }

    public void setDayLabel(String dayLabel) {
        this.dayLabel = dayLabel;
    }

    public int getMinutesStudied() {
        return minutesStudied;
    }

    public void setMinutesStudied(int minutesStudied) {
        this.minutesStudied = minutesStudied;
    }
}
