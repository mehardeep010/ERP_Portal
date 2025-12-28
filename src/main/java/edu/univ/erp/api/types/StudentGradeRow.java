package edu.univ.erp.api.types;

import java.math.BigDecimal;

public class StudentGradeRow {
    private String courseCode;
    private String courseTitle;
    private String semester;
    private int year;
    private String component; 
    private BigDecimal score;
    private BigDecimal maxScore;
    private String finalGradeLetter; 

    public StudentGradeRow(String courseCode, String courseTitle, String semester, int year, 
                           String component, BigDecimal score, BigDecimal maxScore, String finalGradeLetter) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.semester = semester;
        this.year = year;
        this.component = component;
        this.score = score;
        this.maxScore = maxScore;
        this.finalGradeLetter = finalGradeLetter;
    }

    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public String getSemester() { return semester; }
    public int getYear() { return year; }
    public String getComponent() { return component; }
    public BigDecimal getScore() { return score; }
    public BigDecimal getMaxScore() { return maxScore; }
    public String getFinalGradeLetter() { return finalGradeLetter; }
}