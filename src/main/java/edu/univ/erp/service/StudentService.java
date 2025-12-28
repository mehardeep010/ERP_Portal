package edu.univ.erp.service;

import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.api.types.TranscriptRow;
import edu.univ.erp.data.*;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private CourseDAO courseDAO = new CourseDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private SystemDAO systemDAO = new SystemDAO();
    private StudentDAO studentDAO = new StudentDAO();

    public List<Section> getAvailableSections(String semester, int year) {
        try {
            return courseDAO.getSectionsByTerm(semester, year);
        } catch (Exception e) {
            logger.error("Error fetching catalog", e);
            return Collections.emptyList();
        }
    }

    public String registerForSection(User studentUser, String rollNo, int sectionId) {
        // 1. Check Maintenance Mode
        if (systemDAO.isMaintenanceMode()) return "Maintenance Mode is ON. Registration disabled.";

        // 2. Check if already enrolled
        Student student = studentDAO.getStudentByUserId(studentUser.getUserId());
        if (student == null) return "Error: Student profile not found.";
    
        // 3. Check Duplicate
        if (enrollmentDAO.checkAlreadyEnrolled(student.getRollNo(), sectionId)) {
            logger.info("Student {} tried to duplicate register for section {}", student.getRollNo(), sectionId);
            return "You are already enrolled in this section.";
        }

        /// 4. Check Capacity
        Section section = courseDAO.getSectionDetails(sectionId);
        if (section == null) return "Error: Section not found.";
        
        if (section.getEnrollCount() >= section.getCapacity()) {
            logger.warn("Registration failed: Section {} is full", sectionId);
            return "Registration Failed: Section is Full (" + section.getEnrollCount() + "/" + section.getCapacity() + ")";
        }

        LocalDate startDate = systemDAO.getAddStartDate();
        if (LocalDate.now().isBefore(startDate)) {
            return "Registration has not started yet. Starts on: " + startDate;
        }

        // 5. Register
        try {
            enrollmentDAO.registerStudent(student.getRollNo(), sectionId);
            logger.info("Student {} successfully registered for section {}", student.getRollNo(), sectionId);
            return "Success";
        } catch (SQLException e) {
            return "Database Error: " + e.getMessage();
        }
    }

    public String dropSection(User studentUser, String rollNo, int sectionId) {
        // 1. Check Maintenance Mode
        if (systemDAO.isMaintenanceMode()) return "Maintenance Mode is ON.";

        // 2. Check Deadline
        java.time.LocalDate deadline = systemDAO.getDropDeadline();
        if (java.time.LocalDate.now().isAfter(deadline)) {
            return "Drop Failed: The deadline (" + deadline + ") has passed.";
        }

        // Get User
        Student student = studentDAO.getStudentByUserId(studentUser.getUserId());
        if (student == null) return "Error: Student profile not found.";
        
        // 3. Drop
        try {
            enrollmentDAO.dropStudent(student.getRollNo(), sectionId);
            logger.info("Student {} dropped section {}", student.getRollNo(), sectionId);
            return "Success";
        } catch (SQLException e) {
            return "Drop Failed: " + e.getMessage();
        }
    }

    public List<SectionRow> getStudentEnrollments(int userId) {
    
        Student student = studentDAO.getStudentByUserId(userId);
        if (student == null) return Collections.emptyList();

        return enrollmentDAO.getEnrolledSectionsForStudent(student.getRollNo());
    }
    public List<TranscriptRow> getTranscript(String rollNo) {
        return enrollmentDAO.getTranscript(rollNo);
    }
}