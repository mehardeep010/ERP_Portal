package edu.univ.erp.api.maintenance;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.data.SystemDAO;
import java.time.LocalDate;

public class MaintenanceAPI {
    private AdminService adminService = new AdminService();
    private SystemDAO systemDAO = new SystemDAO();

    public boolean isMaintenanceMode() {
        return systemDAO.isMaintenanceMode();
    }
    
    public LocalDate getAddDropStartDate() {
        return systemDAO.getAddStartDate();
    }

    public LocalDate getAddDropDeadline() {
        return systemDAO.getDropDeadline();
    }

    public ServiceResult<String> setAddDropDates(LocalDate start, LocalDate end) {
        try {
            systemDAO.setAddDropDates(start, end);
            return ServiceResult.success("Dates updated successfully", "OK");
        } catch (Exception e) {
            return ServiceResult.error("Failed to update dates");
        }
    }

    public ServiceResult<String> toggleMaintenance(boolean enable) {
        adminService.toggleMaintenance(enable);
        String status = enable ? "ON" : "OFF";
        return ServiceResult.success("Maintenance is now " + status, status);
    }
    
    // Helper status string for UI
    public String getAddDropStatus() {
        LocalDate now = LocalDate.now();
        LocalDate start = getAddDropStartDate();
        LocalDate end = getAddDropDeadline();
        
        if (now.isBefore(start)) return "Not Started Yet";
        if (now.isAfter(end)) return "Closed (Deadline Passed)";
        return "Active (Open)";
    }
}