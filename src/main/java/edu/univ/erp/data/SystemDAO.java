package edu.univ.erp.data;

import edu.univ.erp.domain.Notification;
import edu.univ.erp.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class SystemDAO {

    // --- Maintenance Mode ---
    public boolean isMaintenanceMode() {
        return getSettingBoolean("maintenance_mode");
    }

    public void setMaintenanceMode(boolean enabled) {
        updateSetting("maintenance_mode", enabled ? "true" : "false");
    }

    // --- Date Management ---
    public LocalDate getDropDeadline() {
        return getSettingDate("drop_deadline");
    }

    public LocalDate getAddStartDate() {
        return getSettingDate("add_start_date");
    }

    public void setAddDropDates(LocalDate start, LocalDate end) {
        updateSetting("add_start_date", start.toString());
        updateSetting("drop_deadline", end.toString());
    }

    // --- Helper Methods ---
    private String getSetting(String key) {
        String sql = "SELECT setting_value FROM settings WHERE setting_key = ?";
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, key);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("setting_value");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    private boolean getSettingBoolean(String key) {
        String val = getSetting(key);
        return "true".equalsIgnoreCase(val);
    }

    private LocalDate getSettingDate(String key) {
        String val = getSetting(key);
        if (val == null) return LocalDate.now().plusMonths(1); // Default safety
        try {
            return LocalDate.parse(val);
        } catch (Exception e) {
            return LocalDate.now().plusMonths(1);
        }
    }

    private void updateSetting(String key, String value) {
        // (Insert or Update) logic. Simple UPDATE.
        String sql = "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) " +
                     "ON DUPLICATE KEY UPDATE setting_value = ?";
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, key);
            stmt.setString(2, value);
            stmt.setString(3, value);
            stmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- Notifications ---
    public void createNotification(Notification notif) {
        // Implementation for notifications if needed later
    }
}