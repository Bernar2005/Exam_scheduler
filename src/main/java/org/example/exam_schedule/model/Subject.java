package org.example.exam_schedule.model;

public class Subject {
    private int subjectId;
    private int userId;
    private String subjectName;

    public Subject() {
    }

    public Subject(int subjectId, int userId, String subjectName) {
        this.subjectId = subjectId;
        this.userId = userId;
        this.subjectName = subjectName;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
