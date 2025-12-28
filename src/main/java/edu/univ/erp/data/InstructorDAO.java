package edu.univ.erp.data;

import edu.univ.erp.domain.Instructor;
import edu.univ.erp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstructorDAO {

    public void createInstructorProfile(Instructor instructor) {
        String sql = "INSERT INTO instructors (user_id, name, department) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructor.getUserId());
            stmt.setString(2, instructor.getName());
            stmt.setString(3, instructor.getDepartment());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Instructor> getAllInstructors() {
        List<Instructor> list = new ArrayList<>();
        String sql = "SELECT i.*, u.status, u.username " +
                     "FROM instructors i " +
                     "JOIN auth_db.users_auth u ON i.user_id = u.user_id " +
                     "ORDER BY i.name";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Instructor i = new Instructor();
                i.setUserId(rs.getInt("user_id"));
                i.setName(rs.getString("name"));
                i.setDepartment(rs.getString("department"));
                
                // Add these transient fields to Instructor.java if missing
                i.setStatus(rs.getString("status"));
                i.setUsername(rs.getString("username"));
                
                list.add(i);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public Instructor getInstructorByUserId(int userId) {
        String sql = "SELECT * FROM instructors WHERE user_id = ?";
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Instructor i = new Instructor();
                    i.setUserId(userId);
                    i.setName(rs.getString("name"));
                    i.setDepartment(rs.getString("department"));
                    return i;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}