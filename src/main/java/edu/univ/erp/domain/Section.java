package edu.univ.erp.domain;

public class Section {
    public static final String SEMESTER_MONSOON = "MONSOON";
    public static final String SEMESTER_WINTER = "WINTER";
    public static final String SEMESTER_SUMMER = "SUMMER";

    private int sectionId;
    private String courseCode;
    private String sectionTitleExt;
    private int instructorId;
    private String room;
    private int capacity;
    private int enrollCount;
    private String semester;
    private int year;
    private int credits;
    
    // UI Helpers
    private String instructorName;
    private String courseTitle;

    public Section() {}

    public Section(int sectionId, String courseCode, String sectionTitleExt, int instructorId, String room, int capacity, int enrollCount, String semester, int year) {
        this.sectionId = sectionId;
        this.courseCode = courseCode;
        this.sectionTitleExt = sectionTitleExt;
        this.instructorId = instructorId;
        this.room = room;
        this.capacity = capacity;
        this.enrollCount = enrollCount;
        this.semester = semester;
        this.year = year;
    }

    // Getters and Setters
    public int getSectionId() { return sectionId; }
    public void setSectionId(int sectionId) { this.sectionId = sectionId; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getSectionTitleExt() { return sectionTitleExt; }
    public void setSectionTitleExt(String sectionTitleExt) { this.sectionTitleExt = sectionTitleExt; }

    public int getInstructorId() { return instructorId; }
    public void setInstructorId(int instructorId) { this.instructorId = instructorId; }

    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getEnrollCount() { return enrollCount; }
    public void setEnrollCount(int enrollCount) { this.enrollCount = enrollCount; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getInstructorName() { return instructorName; }
    public void setInstructorName(String instructorName) { this.instructorName = instructorName; }

    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }

    // Getter/Setter for credits
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    @Override
    public String toString() {
        return "Section ID: " + sectionId + "\n" +
               "Course: " + courseCode + 
               "\nSection Title Extension: " + sectionTitleExt + "\n" +
               "Instructor ID: " + instructorId + "\n" +
               "Term: " + semester + " " + year + "\n" +
               "Room: " + room + "\n" +
               "Capacity: " + enrollCount + "/" + capacity;
    }
}