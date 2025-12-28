package edu.univ.erp.api.admin;

import java.util.List;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.service.AdminService;

public class UserMgmtAPI {
    private AdminService adminService = new AdminService();

    public ServiceResult<Boolean> createStudent(String username, String password, Student profile) {
        boolean success = adminService.createStudentUser(username, password, profile);
        if (success) return ServiceResult.success("Student Created", true);
        return ServiceResult.error("Failed. Username may exist.");
    }

    public ServiceResult<Boolean> createInstructor(String username, String password, Instructor profile) {
        boolean success = adminService.createInstructorUser(username, password, profile);
        if (success) return ServiceResult.success("Instructor Created", true);
        return ServiceResult.error("Failed. Username may exist.");
    }
    
    public ServiceResult<Boolean> createAdmin(String username, String password) {
        boolean success = adminService.createAdminUser(username, password);
        if (success) return ServiceResult.success("Admin Created", true);
        return ServiceResult.error("Failed. Username may exist.");
    }

    public ServiceResult<List<Student>> getAllStudents() {
        return ServiceResult.success("Loaded", adminService.getAllStudents());
    }

    public ServiceResult<List<Instructor>> getAllInstructors() {
        return ServiceResult.success("Loaded", adminService.getAllInstructors());
    }

    public ServiceResult<String> unlockUser(String username) {
        boolean success = adminService.unlockUserAccount(username);
        if (success) return ServiceResult.success("Account Unlocked", null);
        return ServiceResult.error("Failed to unlock. User may not exist.");
    }

    public ServiceResult<String> deleteUser(String username) {
        boolean success = adminService.deleteUserAccount(username);
        if (success) return ServiceResult.success("User Deleted", null);
        return ServiceResult.error("Failed to delete user.");
    }
}   