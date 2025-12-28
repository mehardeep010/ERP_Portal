package edu.univ.erp.api.instructor;

import java.util.List;
import java.util.Map;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.InstructorService;

public class GradingAPI {
    private InstructorService instructorService = new InstructorService();

    public Map<String, Double> getGradingConfig(int sectionId) {
        return instructorService.getGradingConfig(sectionId);
    }

    public ServiceResult<List<Enrollment>> getStudentsInSection(User instructor, int sectionId) {
        try {
            // We pass 'instructor' so the Service can check if they are allowed to view this section
            List<Enrollment> students = instructorService.getStudentsForSection(instructor, sectionId);
            return ServiceResult.success("Loaded", students);
        } catch (Exception e) {
            return ServiceResult.error(e.getMessage());
        }
    }

    public ServiceResult<String> updateScore(User instructor, int sectionId, int enrollmentId, String component, double score, double maxScore, int weightage) {
        // Added maxScore and weightage
        
        String result = instructorService.saveGrade(instructor, sectionId, enrollmentId, component, score, maxScore, weightage);
        
        if ("Success".equals(result)) {
            return ServiceResult.success("Grade Saved", result);
        }
        return ServiceResult.error(result);
    }

    public ServiceResult<String> computeFinals(User instructor, int sectionId) {
        instructorService.computeFinalGrades(instructor, sectionId);
        return ServiceResult.success("Final grades computed.", null);
    }
}