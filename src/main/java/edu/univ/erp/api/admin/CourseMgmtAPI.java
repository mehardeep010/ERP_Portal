package edu.univ.erp.api.admin;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import edu.univ.erp.service.AdminService;
import java.util.List;

public class CourseMgmtAPI {
    private AdminService adminService = new AdminService();

    public ServiceResult<String> createCourse(String code, String title, int credits, String department) {
        try {
            Course c = new Course(code, title, credits, department);
            adminService.addCourse(c);
            return ServiceResult.success("Course Created", code);
        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }

    // Updated Method Signature
    public ServiceResult<String> createSection(String courseCode, String ext, int instructorId, String room, int capacity, String semester, int year, String day, String startTime, String endTime) {
        try {
            Section s = new Section();
            s.setCourseCode(courseCode);
            s.setSectionTitleExt(ext); // Set the extension
            s.setInstructorId(instructorId);
            s.setRoom(room);
            s.setCapacity(capacity);
            s.setSemester(semester);
            s.setYear(year);
            s.setEnrollCount(0);
            
            // Pass schedule params to Service -> DAO
            adminService.addSection(s, day, startTime, endTime);
            return ServiceResult.success("Section Created", null);
        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }
    
    public ServiceResult<List<Section>> getAllSections() {
        try {
            // Defaults to current semester for this implementation
            return ServiceResult.success("Loaded", adminService.getSectionsForAdmin("MONSOON", 2025));
        } catch (Exception e) {
            return ServiceResult.error("Error: " + e.getMessage());
        }
    }

    public ServiceResult<List<Course>> getAllCourses() {
        return ServiceResult.success("Loaded", adminService.getAllCourses());
    }
}