package edu.univ.erp.api.student;

import java.util.List;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.StudentService;

public class RegistrationAPI {
    private StudentService studentService = new StudentService();

    public ServiceResult<String> register(User studentUser, String rollNo, int sectionId) {
        String result = studentService.registerForSection(studentUser, rollNo, sectionId);
        
        if ("Success".equals(result)) {
            return ServiceResult.success("Registered Successfully!", result);
        } else {
            return ServiceResult.error(result); // Returns "Maintenance Mode", "Full", etc.
        }
    }

    public ServiceResult<String> drop(User studentUser, String rollNo, int sectionId) {
        String result = studentService.dropSection(studentUser, rollNo, sectionId);
        if ("Success".equals(result)) {
            return ServiceResult.success("Dropped Successfully", result);
        }
        return ServiceResult.error(result);
    }

    // my registrations panel
    public ServiceResult<List<SectionRow>> getRegistrations(User studentUser) {
        try {
            List<SectionRow> sections = studentService.getStudentEnrollments(studentUser.getUserId());
            return ServiceResult.success("Registrations Loaded", sections);
        } catch (Exception e) {
            return ServiceResult.error("Failed to load registrations: " + e.getMessage());
        }
    }
}