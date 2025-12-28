package edu.univ.erp.data;

import edu.univ.erp.api.types.SectionRow;
import edu.univ.erp.api.types.StudentGradeRow;
import edu.univ.erp.api.types.TranscriptRow;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.GradeScores;
import edu.univ.erp.domain.SectionSchedule;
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
 * THE BRIDGE: Handles Students <-> Sections relationships.
 * Includes Registration, Dropping, and Grading.
 */
public class EnrollmentDAO {
    private static final Logger logger = LoggerFactory.getLogger(EnrollmentDAO.class);

    // --- Student Actions ---
    public boolean checkAlreadyEnrolled(String rollNo, int sectionId) {
        String sql = "SELECT 1 FROM enrollments WHERE student_roll = ? AND section_id = ? AND status = 'ENROLLED'";
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rollNo);
            stmt.setInt(2, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next(); // Returns true if a row is found
            }
        } catch (SQLException e) {
            logger.error("Error checking duplicate enrollment", e);
            return false;
        }
    }

    public void registerStudent(String rollNo, int sectionId) throws SQLException {
        // INSERT INTO enrollments ...
        // UPDATE sections SET enroll_count = enroll_count + 1
        Connection conn = null;
        try {
            conn = DBConnection.getERPConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Insert Enrollment
            String insertSql = "INSERT INTO enrollments (student_roll, section_id, status) VALUES (?, ?, 'ENROLLED')";
            try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setString(1, rollNo);
                stmt.setInt(2, sectionId);
                stmt.executeUpdate();
            }

            // 2. Update Section Count (+1)
            String updateSql = "UPDATE sections SET enroll_count = enroll_count + 1 WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            conn.commit(); // Commit Transaction
        } catch (SQLException e) {
            // Safe Rollback
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Rollback failed", ex);
                }
            }
            logger.error("Registration failed", e);
            throw e; // Re-throw original error so Service knows it failed
        } finally {
            // Safe Close
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset defaults
                    conn.close();             // Return to pool
                } catch (SQLException ex) {
                    logger.error("Error closing connection", ex);
                }
            }
        }
    }

    public void dropStudent(String rollNo, int sectionId) throws SQLException {
        // DELETE FROM enrollments ...
        // UPDATE sections SET enroll_count = enroll_count - 1
        Connection conn = null;
        try {
            conn = DBConnection.getERPConnection();
            conn.setAutoCommit(false); // Start Transaction

            // 1. Mark as Dropped (Soft Delete) or Delete (Hard Delete)
            // Using Soft Delete as per your DDL ENUM('DROPPED')
            String deleteSql = "UPDATE enrollments SET status = 'DROPPED' WHERE student_roll = ? AND section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteSql)) {
                stmt.setString(1, rollNo);
                stmt.setInt(2, sectionId);
                int rows = stmt.executeUpdate();
                if (rows == 0) throw new SQLException("Student was not enrolled.");
            }

            // 2. Update Section Count (-1)
            String updateSql = "UPDATE sections SET enroll_count = enroll_count - 1 WHERE section_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateSql)) {
                stmt.setInt(1, sectionId);
                stmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            // Safe Rollback
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Rollback failed", ex);
                }
            }
            logger.error("Drop failed", e);
            throw e;
        } finally {
            // Safe Close
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    logger.error("Error closing connection", ex);
                }
            }
        }
    }
    
    public List<SectionSchedule> getStudentSchedule(String rollNo) {
        List<SectionSchedule> scheduleList = new ArrayList<>();
        
        // Join: Enrollments -> Sections -> Schedule
        // We only want 'ENROLLED' sections
        String sql = "SELECT sch.section_id, sch.day, sch.start_time, sch.end_time, c.code " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN schedule sch ON s.section_id = sch.section_id " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "WHERE e.student_roll = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY sch.day, sch.start_time";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, rollNo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                   
                    SectionSchedule item = new SectionSchedule();
                    item.setSectionId(rs.getInt("section_id"));
                    item.setDay(rs.getString("day"));
                    item.setStartTime(rs.getTime("start_time"));
                    item.setEndTime(rs.getTime("end_time"));
                    
                    item.setCourseCode(rs.getString("code")); 
                    
                    scheduleList.add(item);
                }
            }
        } catch (SQLException e) {
            logger.error("Error loading schedule for {}", rollNo, e);
        }
        return scheduleList;
    }

    public List<StudentGradeRow> getStudentGradeDetails(String rollNo) {
        List<StudentGradeRow> rows = new ArrayList<>();
        
        // QUERY: Joins grades -> enrollments -> sections -> courses
        String sql = "SELECT c.code, c.title, s.semester, s.year, " +
                     "g.component_name, g.score, g.max_score, e.grade " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "WHERE e.student_roll = ? " +
                     "ORDER BY s.year DESC, s.semester ASC, c.code ASC";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, rollNo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StudentGradeRow(
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getString("component_name"),
                        rs.getBigDecimal("score"),
                        rs.getBigDecimal("max_score"),
                        rs.getString("grade") // The final letter grade for the course
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching detailed grades for {}", rollNo, e);
        }
        return rows;
    }

    // --- Instructor Actions (Grading) ---
    public List<Enrollment> getEnrolledStudents(int sectionId) {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT e.enrollment_id, e.student_roll, e.section_id, e.status, " +
                     "e.final_marks, e.grade, s.name as student_name " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_roll = s.roll_no " +
                     "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY s.roll_no";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Enrollment en = new Enrollment();
                    en.setEnrollmentId(rs.getInt("enrollment_id"));
                    en.setStudentRoll(rs.getString("student_roll"));
                    en.setSectionId(rs.getInt("section_id"));
                    en.setStatus(rs.getString("status"));
                    en.setFinalMarks(rs.getBigDecimal("final_marks"));
                    en.setGrade(rs.getString("grade"));
                    
                    // Populate the extra display field
                    en.setStudentName(rs.getString("student_name"));
                    
                    enrollments.add(en);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching students for section {}", sectionId, e);
        }
        return enrollments;
    }

    public void saveScore(int enrollmentId, String component, double score, double maxScore, int weightage) {
        // INSERT INTO grades ...
        String checkSql = "SELECT grade_id FROM grades WHERE enrollment_id = ? AND component_name = ?";
        String insertSql = "INSERT INTO grades (enrollment_id, component_name, score, max_score, weightage) VALUES (?, ?, ?, ?, ?)";
        String updateSql = "UPDATE grades SET score = ?, max_score = ?, weightage = ? WHERE grade_id = ?";

        try (Connection conn = DBConnection.getERPConnection()) {
            int existingGradeId = -1;

            // Step 1: Check if this grade already exists
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, enrollmentId);
                checkStmt.setString(2, component);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        existingGradeId = rs.getInt("grade_id");
                    }
                }
            }

            // Step 2: Insert or Update
            if (existingGradeId == -1) {
                // INSERT
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, enrollmentId);
                    insertStmt.setString(2, component);
                    insertStmt.setDouble(3, score);
                    insertStmt.setDouble(4, maxScore);
                    insertStmt.setInt(5, weightage);
                    insertStmt.executeUpdate();
                }
            } else {
                // UPDATE
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setDouble(1, score);
                    updateStmt.setDouble(2, maxScore);
                    updateStmt.setInt(3, weightage);
                    updateStmt.setInt(4, existingGradeId);
                    updateStmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            logger.error("Error saving score for enrollment {}", enrollmentId, e);
            throw new RuntimeException("Database error while saving grade.", e);
        }
    }

    public List<SectionRow> getEnrolledSectionsForStudent(String rollNo) {
        List<SectionRow> list = new ArrayList<>();
        
        // We only want ACTIVE enrollments
        String sql = "SELECT s.section_id, c.code, c.title, c.credits, i.name as instructor_name " +
                    "FROM enrollments e " +
                    "JOIN sections s ON e.section_id = s.section_id " +
                    "JOIN courses c ON s.course_code = c.code " +
                    "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                    "WHERE e.student_roll = ? AND e.status = 'ENROLLED'";

        try (Connection conn = DBConnection.getERPConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, rollNo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    SectionRow row = new SectionRow();
                    row.sectionId = rs.getInt("section_id");
                    row.courseCode = rs.getString("code");
                    row.courseTitle = rs.getString("title");
                    row.credits = rs.getInt("credits");
                    row.instructorName = rs.getString("instructor_name");
                    // We don't need capacity/room 
                    list.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public java.util.Map<String, Double> getGradingConfig(int sectionId) {
        java.util.Map<String, Double> config = new java.util.HashMap<>();
        // Query distinct components and their weights for this section
        String sql = "SELECT DISTINCT g.component_name, g.weightage " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.enrollment_id " +
                     "WHERE e.section_id = ?";
                     
        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    config.put(rs.getString("component_name"), (double) rs.getInt("weightage"));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching grading config for section {}", sectionId, e);
        }
        return config;
    }

    public List<GradeScores> getGradesForEnrollment(int enrollmentId) {
        List<GradeScores> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE enrollment_id = ?";

        try (Connection conn = DBConnection.getERPConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    GradeScores g = new GradeScores();
                    g.setGradeId(rs.getInt("grade_id"));
                    g.setEnrollmentId(rs.getInt("enrollment_id"));
                    g.setComponentName(rs.getString("component_name"));
                    g.setScore(rs.getBigDecimal("score"));
                    g.setMaxScore(rs.getBigDecimal("max_score"));
                    g.setWeightage(rs.getInt("weightage"));
                    grades.add(g);
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching grades for enrollment {}", enrollmentId, e);
        }
        return grades;
    }

    public void updateFinalGrade(int enrollmentId, double finalMarks, String grade) {
        // UPDATE enrollments SET grade = ? ...
        String sql = "UPDATE enrollments SET final_marks = ?, grade = ?, status = 'COMPLETED' WHERE enrollment_id = ?";
        
        try (Connection conn = DBConnection.getERPConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, finalMarks);
            stmt.setString(2, grade);
            stmt.setInt(3, enrollmentId);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Error updating final grade for enrollment {}", enrollmentId, e);
            throw new RuntimeException("Database error updating final grade.");
        }
    }
    
    // --- Transcript ---
    public List<TranscriptRow> getTranscript(String rollNo) {
        // JOIN enrollments -> courses -> grades
        List<TranscriptRow> transcript = new ArrayList<>();
        
        // We only want completed courses
        String sql = "SELECT c.code, c.title, c.credits, s.semester, s.year, e.grade, e.final_marks " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.section_id " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "WHERE e.student_roll = ? AND e.status = 'COMPLETED' " + // Only COMPLETED
                     "ORDER BY s.year ASC, s.semester DESC";

        try (Connection conn = DBConnection.getERPConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, rollNo);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transcript.add(new TranscriptRow(
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        rs.getString("semester"),
                        rs.getInt("year"),
                        rs.getString("grade"),
                        rs.getBigDecimal("final_marks")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Error fetching transcript for {}", rollNo, e);
        }
        return transcript;
    }
}