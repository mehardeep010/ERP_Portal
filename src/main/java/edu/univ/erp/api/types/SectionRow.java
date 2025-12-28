package edu.univ.erp.api.types;

import java.sql.Time;

/**
 * A lightweight object optimized for the "Course Catalog" UI table.
 */
public class SectionRow {
    public int sectionId;
    public String courseCode;
    public String courseTitle;
    public String instructorName;
    public int credits;
    public String scheduleDay; // "MON"
    public Time startTime;
    public Time endTime;
    public String room;
    public int capacity;
    public int enrolled;

    public SectionRow() {}

    // only struct for now
}