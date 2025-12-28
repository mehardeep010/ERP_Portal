package edu.univ.erp.domain;

import java.math.BigDecimal;

public class Enrollment {
    public static final String STATUS_ENROLLED = "ENROLLED";
    public static final String STATUS_DROPPED = "DROPPED";
    public static final String STATUS_COMPLETED = "COMPLETED";

    private int enrollmentId;
    private String studentRoll;
    private int sectionId;
    private String status;
    private BigDecimal finalMarks;
    private String grade;

    // Added for UI Display (Fetched via JOIN)
    private String studentName;

    public Enrollment() {}

    public Enrollment(int enrollmentId, String studentRoll, int sectionId, String status, BigDecimal finalMarks, String grade) {
        this.enrollmentId = enrollmentId;
        this.studentRoll = studentRoll;
        this.sectionId = sectionId;
        this.status = status;
        this.finalMarks = finalMarks;
        this.grade = grade;
    }

    // Getters and Setters
    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getStudentRoll() { return studentRoll; }
    public void setStudentRoll(String studentRoll) { this.studentRoll = studentRoll; }

    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getFinalMarks() { return finalMarks; }
    public void setFinalMarks(BigDecimal finalMarks) { this.finalMarks = finalMarks; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    @Override
    public String toString() {
        return "Enrollment ID: " + enrollmentId + "\n" +
               "Student: " + studentRoll + "\n" +
               "Section ID: " + sectionId + "\n" +
               "Status: " + status + "\n" +
               "Final Marks: " + finalMarks+ 
               "\nFinal Grade: " + grade+
               "\nName: " + studentName;
    }
}
