package edu.univ.erp.domain;

import java.sql.Timestamp;

public class Notification {
    private int notificationId;
    private boolean allStudents;
    private boolean allInstructors;
    private boolean allAdmins;
    private Integer userId;
    private String message;
    private Timestamp time;

    public Notification() {}

    public Notification(int notificationId, boolean allStudents, boolean allInstructors, boolean allAdmins, Integer userId, String message, Timestamp time) {
        this.notificationId = notificationId;
        this.allStudents = allStudents;
        this.allInstructors = allInstructors;
        this.allAdmins = allAdmins;
        this.userId = userId;
        this.message = message;
        this.time = time;
    }

    // Getters and Setters
    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public boolean isAllStudents() { return allStudents; }
    public void setAllStudents(boolean allStudents) { this.allStudents = allStudents; }

    public boolean isAllInstructors() { return allInstructors; }
    public void setAllInstructors(boolean allInstructors) { this.allInstructors = allInstructors; }

    public boolean isAllAdmins() { return allAdmins; }
    public void setAllAdmins(boolean allAdmins) { this.allAdmins = allAdmins; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Timestamp getTime() { return time; }
    public void setTime(Timestamp time) { this.time = time; }

    @Override
    public String toString() {
        return "Notification ID: " + notificationId + "\n" +
               "All Students: " + allStudents + "\n" +
               "All Instructors: " + allInstructors + "\n" +
               "All Admins: " + allAdmins + "\n" +
               "User ID: " + userId + "\n" +
               "Message: " + message + "\n" +
               "Time: " + time;
    }
}