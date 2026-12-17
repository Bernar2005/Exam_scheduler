package org.example.exam_schedule.model;

public class Topic {
    private int topicId;
    private int subjectId;
    private String topicName;
    private int estimatedTime;
    private String subjectName;

    public Topic() {
    }

    public Topic(int topicId, int subjectId, String topicName, int estimatedTime) {
        this.topicId = topicId;
        this.subjectId = subjectId;
        this.topicName = topicName;
        this.estimatedTime = estimatedTime;
    }

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public void setEstimatedTime(int estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
