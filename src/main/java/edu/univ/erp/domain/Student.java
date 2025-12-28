package edu.univ.erp.domain;

public class Student {
    public static final String PROGRAM_BTECH = "B.Tech";
    public static final String PROGRAM_MTECH = "M.Tech";
    public static final String PROGRAM_PHD = "PHD";

    private String rollNo;
    private int userId;
    private String name;
    private String program;
    private String branch;
    private int year;
    
    // --- Transient Fields
    private String status;   // From users_auth.status
    private String username; // From users_auth.username

    public Student() {}

    public Student(String rollNo, int userId, String name, String program, String branch, int year) {
        this.rollNo = rollNo;
        this.userId = userId;
        this.name = name;
        this.program = program;
        this.branch = branch;
        this.year = year;
    }

    // Getters and Setters
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    
    // UI Field Getters/Setters
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    @Override
    public String toString() {
        return "Roll No: " + rollNo + "\n" +
               "Use ID: " + userId +
               "\nName: " + name + "\n" +
               "Program: " + program + "\n" +
               "Branch: " + branch + "\n" +
               "Year: " + year;
    }
}