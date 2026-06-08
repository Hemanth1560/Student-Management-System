package com.edutrack.models;

public class Grade {
    private String id;
    private String studentId;
    private String courseId;
    private String exam;
    private int score;

    public Grade(String id, String studentId, String courseId, String exam, int score) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.exam = exam;
        this.score = score;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getExam() { return exam; }
    public void setExam(String exam) { this.exam = exam; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getLetterGrade() {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }
}
