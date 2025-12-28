package edu.univ.erp.domain;

import java.sql.Time;

public class SectionSchedule {
    public static final String DAY_MON = "MON";
    public static final String DAY_TUE = "TUE";
    public static final String DAY_WED = "WED";
    public static final String DAY_THU = "THU";
    public static final String DAY_FRI = "FRI";
    public static final String DAY_SAT = "SAT";
    public static final String DAY_SUN = "SUN";

    private int sectionId;
    private String day;
    private Time startTime;
    private Time endTime;

    private String courseCode;

    public SectionSchedule() {}

    public SectionSchedule(int sectionId, String day, Time startTime, Time endTime) {
        this.sectionId = sectionId;
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public Time getStartTime() { return startTime; }
    public void setStartTime(Time startTime) { this.startTime = startTime; }

    public Time getEndTime() { return endTime; }
    public void setEndTime(Time endTime) { this.endTime = endTime; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    @Override
    public String toString() {
        return "Section ID: " + sectionId + 
               "\nDay: " + day + "\n" +
               "Time: " + startTime + " - " + endTime+
               "\nCourse code :" + courseCode;
    }
}