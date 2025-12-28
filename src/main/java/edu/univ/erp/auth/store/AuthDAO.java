package edu.univ.erp.auth.store;

import edu.univ.erp.domain.User;
import edu.univ.erp.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;

public class AuthDAO {

    // 1. Initialize the Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(AuthDAO.class);

    // Authenticate user by username
    public User getUserByUsername(String username) {
        String sql = "SELECT * FROM users_auth WHERE username = ?";

        // Log that we are attempting a fetch
        logger.debug("Attempting to fetch user: {}", username);

        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setRole(rs.getString("role"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    user.setStatus(rs.getString("status"));
                    user.setLastLogin(rs.getTimestamp("last_login"));
                    user.setFailedAttempts(rs.getInt("failed_attempts"));

                    logger.debug("User found: ID {}", user.getUserId());
                    return user;
                }
            }
        } catch (SQLException e) {
            logger.info("Login failed: Username '{}' not found in DB.", username);
        }
        return null; 
    }

    // Insert a new user into users_auth and return the generated user_id
    public int createUser(User user) {
        String sql = "INSERT INTO users_auth (username, role, password_hash, status, failed_attempts) VALUES (?, ?, ?, ?, 0)";
        
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getRole());
            stmt.setString(3, user.getPasswordHash()); // Ensure this is already hashed!
            stmt.setString(4, user.getStatus());
            
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Return the new ID
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to create user '{}'", user.getUsername(), e);
        }
        return -1; // Failed
    }

    public String getPasswordHashByUserId(int userId) {
        String sql = "SELECT password_hash FROM users_auth WHERE user_id = ?";
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) return rs.getString("password_hash");
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean updatePassword(int userId, String newHash) {
        String sql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newHash);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) { 
            e.printStackTrace(); 
            return false;
        }
    }

    public void updateLastLogin(int userId) {
        
        // We reset failed_attempts to 0 on a successful login
        String sql = "UPDATE users_auth SET last_login = NOW(), failed_attempts = 0 WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
            logger.info("User ID {} login timestamp updated.", userId);
            
        } catch (SQLException e) {
            logger.error("Failed to update last login for User ID: {}", userId, e);
        }
    }

    // For lockout
    public void logFailedAttempt(String username) {
        // UPDATE users_auth SET failed_attempts = failed_attempts + 1 ...
        String sql = "UPDATE users_auth SET failed_attempts = failed_attempts + 1 WHERE username = ?";
        
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            int rows = stmt.executeUpdate();
            
            if (rows > 0) {
                logger.warn("Failed login attempt recorded for: {}", username);
            } else {
                logger.warn("Failed login attempt for NON-EXISTENT user: {}", username);
            }
            
        } catch (SQLException e) {
            logger.error("Error logging failed attempt for: {}", username, e);
        }
    }

    public boolean updateUserStatus(String username, String status) {
        String sql = "UPDATE users_auth SET status = ?, failed_attempts = 0 WHERE username = ?";
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setString(2, username);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            logger.error("Failed to update status for {}", username, e);
            return false;
        }
    }

    public boolean deleteUser(String username) {
    
        // deletes the profile from students/instructors tables.
        String sql = "DELETE FROM users_auth WHERE username = ?";
        try (Connection conn = DBConnection.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            logger.error("Failed to delete user {}", username, e);
            return false;
        }
    }
}