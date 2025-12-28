package edu.univ.erp.api.types;

import java.math.BigDecimal;

public class TranscriptRow {
    private String courseCode;
    private String courseTitle;
    private int credits;
    private String semester;
    private int year;
    private BigDecimal finalMarks;
    private String grade;     // "A", "B", etc.
    
    public TranscriptRow(String courseCode, String courseTitle, int credits, String semester, int year, String grade, BigDecimal finalMarks) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.credits = credits;
        this.semester = semester;
        this.year = year;
        this.finalMarks = finalMarks;
        this.grade = grade;
    }

    // Getters
    public String getCourseCode() { return courseCode; }
    public String getCourseTitle() { return courseTitle; }
    public int getCredits() { return credits; }
    public String getSemester() { return semester; }
    public int getYear() { return year; }
    public String getGrade() { return grade; }
    public BigDecimal getFinalMarks() { return finalMarks; }
    
    @Override
    public String toString() {
        return "Course Code: " + courseCode + "\n" +
               "Course Title: " + courseTitle + "\n" +
               "Credits: " + credits + "\n" +
               "Semester: " + semester + "\n" +
               "Year: " + year + "\n" +
               "Final Marks: " + finalMarks + "\n" +
               "Grade: " + grade;
    }
}