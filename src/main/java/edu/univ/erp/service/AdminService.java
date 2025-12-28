package edu.univ.erp.service;

import edu.univ.erp.data.*;
import edu.univ.erp.domain.*;
import edu.univ.erp.auth.hash.BCryptHasher;
import edu.univ.erp.auth.store.AuthDAO;
import java.util.List;

public class AdminService {
    private AuthDAO authDAO = new AuthDAO();
    private StudentDAO studentDAO = new StudentDAO();
    private InstructorDAO instructorDAO = new InstructorDAO();
    private SystemDAO systemDAO = new SystemDAO();
    private CourseDAO courseDAO = new CourseDAO();

    private BCryptHasher hasher = new BCryptHasher();

    public int createUser(String username, String password, String role) {
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setRole(role); // <--- FIXED HERE
        newUser.setPasswordHash(hasher.hashPassword(password)); 
        newUser.setStatus("ACTIVE");

        int userId = authDAO.createUser(newUser);
        return userId;
    }

    
    public boolean createStudentUser(String username, String password, Student profile) {
    
        int userId = createUser(username, password, User.ROLE_STUDENT);
        
        if (userId != -1) {
            profile.setUserId(userId);
            studentDAO.createStudentProfile(profile);
            return true;
        }
        return false;
    }

    
    public boolean createInstructorUser(String username, String password, Instructor profile) {
        
        int userId = createUser(username, password, User.ROLE_INSTRUCTOR);

        if (userId != -1) {
            profile.setUserId(userId);
            instructorDAO.createInstructorProfile(profile);
            return true;
        }
        return false;
    }

    public boolean createAdminUser(String username, String password) {
        // Pass ROLE_ADMIN
        int userId = createUser(username, password, User.ROLE_ADMIN);
        return userId != -1;
    }

    public boolean unlockUserAccount(String username) {
        // Reset to ACTIVE
        return authDAO.updateUserStatus(username, User.STATUS_ACTIVE);
    }

    public boolean deleteUserAccount(String username) {
        return authDAO.deleteUser(username);
    }
    
    public List<Student> getAllStudents() {
        return studentDAO.getAllStudents();
    }

    public List<Instructor> getAllInstructors() {
        return instructorDAO.getAllInstructors();
    }
    
    public List<Course> getAllCourses() {
        return courseDAO.getAllCourses();
    }

    public void toggleMaintenance(boolean enable) {
        systemDAO.setMaintenanceMode(enable);
    }
    

    public void addCourse(Course course) {
        if (course.getCredits() < 1) throw new IllegalArgumentException("Credits must be positive");
        courseDAO.addCourse(course);
    }

    public void addSection(Section section, String day, String start, String end) {
        if (section.getCapacity() <= 0) throw new IllegalArgumentException("Capacity must be positive");
        // Convert Strings to SQL Time
        java.sql.Time sTime = java.sql.Time.valueOf(start);
        java.sql.Time eTime = java.sql.Time.valueOf(end);
        
        courseDAO.addSection(section, day, sTime, eTime);
    }

    public void assignInstructorToSection(int sectionId, int instructorId) {
        courseDAO.assignInstructor(sectionId, instructorId);
    }

    public List<Section> getSectionsForAdmin(String semester, int year) {
        return courseDAO.getSectionsByTerm(semester, year);
    }
}