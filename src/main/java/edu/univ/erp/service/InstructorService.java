package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.data.*;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.GradeScores;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.User;
import java.util.List;

public class InstructorService {
    private InstructorDAO instructorDAO = new InstructorDAO();
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private CourseDAO courseDAO = new CourseDAO();
    private SystemDAO systemDAO = new SystemDAO();

    public edu.univ.erp.domain.Instructor getProfile(int userId) {
        return instructorDAO.getInstructorByUserId(userId);
    }

    public List<Section> getMySections(User instructor) {
        if (!AccessControl.isInstructor(instructor)) {
            // Throwing an exception here prevents unauthorized access at the root
            throw new SecurityException("Access Denied: User is not an Instructor.");
        }
        return courseDAO.getSectionsByInstructor(instructor.getUserId());
    }

    public List<Enrollment> getStudentsForSection(User instructor, int sectionId) {
        // 1. Security: Ensure user is an instructor
        if (!AccessControl.isInstructor(instructor)) {
            throw new SecurityException("Access Denied: Only instructors can view class lists.");
        }

        // 2. Security: Ensure instructor teaches this section
        Section section = courseDAO.getSectionDetails(sectionId);
        if (section == null) {
            throw new IllegalArgumentException("Section not found.");
        }
        
        if (!AccessControl.canEditSection(instructor, section)) {
            throw new SecurityException("Access Denied: You do not teach this section.");
        }

        // 3. Fetch Data
        return enrollmentDAO.getEnrolledStudents(sectionId);
    }

    public String saveGrade(User instructor, int sectionId, int enrollmentId, String component, double score, double maxScore, int weightage) {    // 1. Maintenance Check
        if (systemDAO.isMaintenanceMode()) {
            return "Maintenance Mode is ON. Grading is disabled.";
        }

        // 2. Validation: Logical inputs
        if (score < 0 || score > maxScore) {
            return "Error: Score cannot be negative or greater than Max Score.";
        }
        if (weightage < 0 || weightage > 100) {
            return "Error: Weightage must be between 0 and 100.";
        }

        // 3. Security: Is this instructor teaching this section?
        Section section = courseDAO.getSectionDetails(sectionId);
        if (section == null) {
            return "Error: Section not found.";
        }
        
        // Uses the AccessControl helper we planned
        if (!AccessControl.canEditSection(instructor, section)) {
            return "Access Denied: You are not the instructor for this section.";
        }

        // 4. Save to DB
        try {
            enrollmentDAO.saveScore(enrollmentId, component, score, maxScore, weightage);
            return "Success";
        } catch (Exception e) {
            return "Error saving grade: " + e.getMessage();
        }
    }

    public java.util.Map<String, Double> getGradingConfig(int sectionId) {
        // Validation could be added
        return enrollmentDAO.getGradingConfig(sectionId);
    }

    public void computeFinalGrades(User instructor, int sectionId) {
        // 1. Fetch all students and scores
        // 2. Iterate and apply formula
        // 3. enrollmentDAO.updateFinalGrade(...)
        // 1. Security & Maintenance Check
        if (systemDAO.isMaintenanceMode()) throw new IllegalStateException("Maintenance Mode is ON.");
        
        Section section = courseDAO.getSectionDetails(sectionId);
        if (!AccessControl.canEditSection(instructor, section)) {
            throw new SecurityException("Access Denied: You do not teach this section.");
        }

        // 2. Get all students in the section
        List<Enrollment> students = enrollmentDAO.getEnrolledStudents(sectionId);

        // 3. Loop through each student and calculate
        for (Enrollment student : students) {
            List<GradeScores> grades = enrollmentDAO.getGradesForEnrollment(student.getEnrollmentId());
            
            if (grades.isEmpty()) continue; // Skip if no grades yet

            double totalWeightedScore = 0.0;
            int totalWeightage = 0;

            for (GradeScores g : grades) {
                double s = g.getScore().doubleValue();
                double max = g.getMaxScore().doubleValue();
                int w = g.getWeightage();

                if (max > 0) {
                    // Formula: (Score / Max) * Weightage
                    // Example: (25 / 30) * 30 = 25
                    double componentScore = (s / max) * w;
                    totalWeightedScore += componentScore;
                    totalWeightage += w;
                }
            }
            
            // 4. Determine Letter Grade
            String letterGrade = determineGrade(totalWeightedScore);

            // 5. Save Final Result
            enrollmentDAO.updateFinalGrade(student.getEnrollmentId(), totalWeightedScore, letterGrade);
        }
    }

    private String determineGrade(double marks) {
        if (marks >= 90) return "A";
        if (marks >= 80) return "B";
        if (marks >= 70) return "C";
        if (marks >= 60) return "D";
        return "F";
    }
}