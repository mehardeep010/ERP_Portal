package edu.univ.erp.domain;

import java.sql.Timestamp;

public class User {
    // Constants for Roles and Status
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_INSTRUCTOR = "INSTRUCTOR";
    public static final String ROLE_ADMIN = "ADMIN";
    
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_LOCKED = "LOCKED";
    public static final String STATUS_INACTIVE = "INACTIVE";

    private int userId;
    private String username;
    private String role;
    private String passwordHash;
    private String status;
    private Timestamp lastLogin;
    private int failedAttempts;

    public User() {}

    public User(int userId, String username, String role, String passwordHash, String status, Timestamp lastLogin, int failedAttempts) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.passwordHash = passwordHash;
        this.status = status;
        this.lastLogin = lastLogin;
        this.failedAttempts = failedAttempts;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getLastLogin() { return lastLogin; }
    public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }

    public int getFailedAttempts() { return failedAttempts; }
    public void setFailedAttempts(int failedAttempts) { this.failedAttempts = failedAttempts; }

    @Override
    public String toString() {
        return "User ID: " + userId + "\n" +
               "Username: " + username + "\n" +
               "Role: " + role + "\n" +
               "Password Hash: " + passwordHash + "\n" +
               "Status: " + status + "\n" +
               "Last Login: " + lastLogin + "\n" +
               "Failed Attempts: " + failedAttempts;
    }
}