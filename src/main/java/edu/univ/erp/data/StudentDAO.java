package edu.univ.erp.data;

import edu.univ.erp.domain.Student;
import edu.univ.erp.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles strictly Student Profile data (students table).
 * For enrollments and grades, see EnrollmentDAO.
 */
public class StudentDAO {

    public void createStudentProfile(Student student) {
        String sql = "INSERT INTO students (user_id, roll_no, name, program, branch, year) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, student.getUserId());
            stmt.setString(2, student.getRollNo());
            stmt.setString(3, student.getName());
            stmt.setString(4, student.getProgram());
            stmt.setString(5, student.getBranch());
            stmt.setInt(6, student.getYear());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        
        String sql = "SELECT s.*, u.status, u.username " +
                     "FROM students s " +
                     "JOIN auth_db.users_auth u ON s.user_id = u.user_id " +
                     "ORDER BY s.roll_no";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Student s = new Student();
                s.setUserId(rs.getInt("user_id"));
                s.setRollNo(rs.getString("roll_no"));
                s.setName(rs.getString("name"));
                s.setProgram(rs.getString("program"));
                s.setBranch(rs.getString("branch"));
                s.setYear(rs.getInt("year"));
                
                // Extra fields for UI 
                s.setStatus(rs.getString("status")); 
                s.setUsername(rs.getString("username"));
                
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Student getStudentByUserId(int userId) {
        // SELECT * FROM students WHERE user_id = ?
        String sql = "SELECT * FROM students WHERE user_id = ?";
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Student s = new Student();
                    s.setRollNo(rs.getString("roll_no"));
                    s.setUserId(rs.getInt("user_id"));
                    s.setName(rs.getString("name"));
                    s.setProgram(rs.getString("program"));
                    s.setBranch(rs.getString("branch"));
                    s.setYear(rs.getInt("year"));
                    return s;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace(); // Use logger in real code
        }
        return null;
    }
}