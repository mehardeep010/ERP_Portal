package edu.univ.erp.api.reports;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.TranscriptRow;
import edu.univ.erp.api.types.StudentGradeRow; // New DTO
import edu.univ.erp.data.EnrollmentDAO;
import edu.univ.erp.data.StudentDAO;
import edu.univ.erp.domain.User;
import edu.univ.erp.domain.Student;
import java.util.List;

public class TranscriptAPI {
    private EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private StudentDAO studentDAO = new StudentDAO();

    // Existing method for simple transcript (keep as is)
    public ServiceResult<List<TranscriptRow>> viewTranscript(User studentUser) {
        try {
            Student profile = studentDAO.getStudentByUserId(studentUser.getUserId());
            if (profile == null) return ServiceResult.error("Student profile not found");

            List<TranscriptRow> rows = enrollmentDAO.getTranscript(profile.getRollNo());
            return ServiceResult.success("Transcript Loaded", rows);
        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }

    // For the Detailed Grades Panel
    public ServiceResult<List<StudentGradeRow>> viewDetailedGrades(User studentUser) {
        try {
            Student profile = studentDAO.getStudentByUserId(studentUser.getUserId());
            if (profile == null) return ServiceResult.error("Student profile not found");

            List<StudentGradeRow> rows = enrollmentDAO.getStudentGradeDetails(profile.getRollNo());
            return ServiceResult.success("Grades Loaded", rows);
        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }
}