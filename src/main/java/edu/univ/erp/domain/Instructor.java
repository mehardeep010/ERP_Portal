package edu.univ.erp.domain;

public class Instructor {
    private int userId;
    private String name;
    private String department;
    
    // --- Transient Fields (Fetched via JOIN for UI Display) ---
    private String status;   // From users_auth.status
    private String username; // From users_auth.username

    public Instructor() {}

    public Instructor(int userId, String name, String department) {
        this.userId = userId;
        this.name = name;
        this.department = department;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    // UI Field Getters/Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String toString() {
        return "User ID: " + userId + "\n" +
               "Name: " + name + "\n" +
               "Department: " + department;
    }
}