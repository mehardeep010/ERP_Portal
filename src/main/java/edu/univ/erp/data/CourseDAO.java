package edu.univ.erp.data;

import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;
import edu.univ.erp.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles the "Product Catalog": Courses, Sections, and Schedules.
 * Used by Admin to create, and by everyone to view.
 */
public class CourseDAO {
    private static final Logger logger = LoggerFactory.getLogger(CourseDAO.class);

    // --- Course Management (Admin) ---
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY code";
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
             
             while(rs.next()) {
                 Course c = new Course();
                 c.setCode(rs.getString("code"));
                 c.setTitle(rs.getString("title"));
                 c.setCredits(rs.getInt("credits"));
                 c.setDepartment(rs.getString("department"));
                 list.add(c);
             }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void addCourse(Course course) {
        // INSERT INTO courses ...
        String sql = "INSERT INTO courses (code, title, credits, department) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, course.getCode());
            stmt.setString(2, course.getTitle());
            stmt.setInt(3, course.getCredits());
            stmt.setString(4, course.getDepartment());
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Failed to add course {}", course.getCode(), e);
            throw new RuntimeException("Database Error: Could not create course.");
        }
    }

    // --- Section Management (Admin) ---
    public void addSection(Section section, String day, java.sql.Time startTime, java.sql.Time endTime) {
        Connection conn = null;
        String sectionSql = "INSERT INTO sections (course_code, section_title_ext, instructor_id, room, capacity, enroll_count, semester, year) VALUES (?, ?, ?, ?, ?, 0, ?, ?)";
        String scheduleSql = "INSERT INTO schedule (section_id, day, start_time, end_time) VALUES (?, ?, ?, ?)";
                     
        try {
            conn = DBConnection.getERPConnection();
            conn.setAutoCommit(false); // Start Transaction

            int newSectionId = -1;

            // 1. Insert Section
            try (PreparedStatement stmt = conn.prepareStatement(sectionSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, section.getCourseCode());
                stmt.setString(2, section.getSectionTitleExt());
                if(section.getInstructorId() == 0) stmt.setNull(3, java.sql.Types.INTEGER);
                else stmt.setInt(3, section.getInstructorId());
                stmt.setString(4, section.getRoom());
                stmt.setInt(5, section.getCapacity());
                stmt.setString(6, section.getSemester());
                stmt.setInt(7, section.getYear());
                stmt.executeUpdate();
                
                // Get Generated ID
                try(ResultSet rs = stmt.getGeneratedKeys()) {
                    if(rs.next()) newSectionId = rs.getInt(1);
                }
            }

            if(newSectionId == -1) throw new SQLException("Failed to retrieve new Section ID.");

            // 2. Insert Schedule
            try (PreparedStatement stmt = conn.prepareStatement(scheduleSql)) {
                stmt.setInt(1, newSectionId);
                stmt.setString(2, day);
                stmt.setTime(3, startTime);
                stmt.setTime(4, endTime);
                stmt.executeUpdate();
            }

            conn.commit(); // Commit
            
        } catch (SQLException e) {
            if(conn != null) try { conn.rollback(); } catch(SQLException ex) {}
            logger.error("Failed to add section", e);
            throw new RuntimeException("Database Error: " + e.getMessage());
        } finally {
            if(conn != null) try { conn.setAutoCommit(true); conn.close(); } catch(SQLException e) {}
        }
    }

    public void assignInstructor(int sectionId, int instructorId) {
        // UPDATE sections SET instructor_id = ? ...
        String sql = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            stmt.setInt(2, sectionId);
            
            int rows = stmt.executeUpdate();
            if (rows == 0) throw new RuntimeException("Section ID not found.");
            
        } catch (SQLException e) {
            logger.error("Failed to assign instructor {} to section {}", instructorId, sectionId, e);
            throw new RuntimeException("Database Error.");
        }
    }

    // --- Used by everyone ---
    public List<Section> getSectionsByTerm(String semester, int year) {
        // 3 tables: sections -> courses (for Title) -> instructors (for Name)
        String sql = "SELECT s.*, c.title, c.credits, i.name as instructor_name " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                     "WHERE s.semester = ? AND s.year = ? " +
                     "ORDER BY s.course_code";

        List<Section> sections = new ArrayList<>();

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, semester);
            stmt.setInt(2, year);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Section sec = new Section();
                    sec.setSectionId(rs.getInt("section_id"));
                    sec.setCourseCode(rs.getString("course_code"));
                    sec.setSectionTitleExt(rs.getString("section_title_ext"));
                    sec.setRoom(rs.getString("room"));
                    sec.setCapacity(rs.getInt("capacity"));
                    sec.setEnrollCount(rs.getInt("enroll_count"));
                    sec.setSemester(rs.getString("semester"));
                    sec.setYear(rs.getInt("year"));
                    
                    // Extra fields for UI
                    sec.setCourseTitle(rs.getString("title"));
                    sec.setCredits(rs.getInt("credits"));
                    sec.setInstructorName(rs.getString("instructor_name"));
                    
                    sections.add(sec);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching catalog for {} {}", semester, year, e);
        }
        return sections;
    }
    
    public List<Section> getSectionsByInstructor(int instructorId) {
        // SELECT * FROM sections WHERE instructor_id = ?
        // We JOIN with 'courses' to get the human-readable title for the UI banner
        String sql = "SELECT s.*, c.title AS course_title " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "WHERE s.instructor_id = ?";
        
        List<Section> sections = new ArrayList<>();
        
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, instructorId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Section sec = new Section();
                    sec.setSectionId(rs.getInt("section_id"));
                    sec.setCourseCode(rs.getString("course_code"));
                    sec.setSectionTitleExt(rs.getString("section_title_ext"));
                    sec.setRoom(rs.getString("room"));
                    sec.setCapacity(rs.getInt("capacity"));
                    sec.setEnrollCount(rs.getInt("enroll_count"));
                    sec.setSemester(rs.getString("semester"));
                    sec.setYear(rs.getInt("year"));
                    
                    // The JOINed column
                    sec.setCourseTitle(rs.getString("course_title"));
                    
                    sections.add(sec);
                }
            }
        } catch (SQLException e) {
            // logger is assumed to be defined in CourseDAO
            logger.error("Failed to fetch sections for instructor ID: {}", instructorId, e);
        }
        return sections;
    }
    
    public Section getSectionDetails(int sectionId) {
         // Full JOIN of Section + Course + Schedule + Instructor Name
         String sql = "SELECT s.*, c.title, i.name as instructor_name " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                     "WHERE s.section_id = ?";
                     
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Section sec = new Section();
                    sec.setSectionId(rs.getInt("section_id"));
                    sec.setCourseCode(rs.getString("course_code"));
                    sec.setCapacity(rs.getInt("capacity"));
                    sec.setEnrollCount(rs.getInt("enroll_count"));
                    // ... set other fields if needed for other features
                    return sec;
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching section details {}", sectionId, e);
        }
        return null;
    }
    
}