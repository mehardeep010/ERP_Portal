package edu.univ.erp.domain;

public class Course {
    private String code;
    private String title;
    private int credits;
    private String department;

    public Course() {}

    public Course(String code, String title, int credits, String department) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.department = department;
    }

    // Getters and Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return "Code: " + code + "\n" +
               "Title: " + title + "\n" +
               "Credits: " + credits + "\n" +
               "Department: " + department;
    }
}