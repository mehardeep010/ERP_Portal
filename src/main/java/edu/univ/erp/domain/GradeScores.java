package edu.univ.erp.domain;

import java.math.BigDecimal;

public class GradeScores {
    private int gradeId;
    private int enrollmentId;
    private String componentName;
    private BigDecimal score;
    private BigDecimal maxScore;
    private int weightage;

    public GradeScores() {}

    public GradeScores(int gradeId, int enrollmentId, String componentName, BigDecimal score, BigDecimal maxScore, int weightage) {
        this.gradeId = gradeId;
        this.enrollmentId = enrollmentId;
        this.componentName = componentName;
        this.score = score;
        this.maxScore = maxScore;
        this.weightage = weightage;
    }

    // Getters and Setters
    public int getGradeId() { return gradeId; }
    public void setGradeId(int gradeId) { this.gradeId = gradeId; }

    public int getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }

    public BigDecimal getMaxScore() { return maxScore; }
    public void setMaxScore(BigDecimal maxScore) { this.maxScore = maxScore; }

    public int getWeightage() { return weightage; }
    public void setWeightage(int weightage) { this.weightage = weightage; }

    @Override
    public String toString() {
        return "Grade ID: " + gradeId + "\n" +
               "Enrollment ID: " + enrollmentId + "\n" +
               "Component: " + componentName + "\n" +
               "Score: " + score + " / " + maxScore + "\n" +
               "Weightage: " + weightage + "%";
    }
}