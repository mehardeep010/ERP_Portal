package edu.univ.erp.service;

import edu.univ.erp.auth.hash.BCryptHasher;
import edu.univ.erp.auth.hash.PasswordHasher;
import edu.univ.erp.auth.session.Session;
import edu.univ.erp.auth.store.AuthDAO;
import edu.univ.erp.domain.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    
    // We need these helpers
    private final AuthDAO authDAO = new AuthDAO();
    private final PasswordHasher hasher = new BCryptHasher();

    public User login(String username, String rawPassword) throws Exception {
    User user = authDAO.getUserByUsername(username);

    if (user == null) {
        throw new Exception("Incorrect username or password.");
    }

    if (User.STATUS_LOCKED.equals(user.getStatus())) {
        throw new Exception("Account LOCKED. Contact Admin.");
    }

    if (hasher.checkPassword(rawPassword, user.getPasswordHash())) {
        // Success Logic...
        authDAO.updateLastLogin(user.getUserId());
        Session.getInstance().login(user);
        return user;
    } else {
        // Failure Logic
        authDAO.logFailedAttempt(username);
        User updatedUser = authDAO.getUserByUsername(username); 
        int attempts = updatedUser.getFailedAttempts();
        int max = 5; 
        int remaining = max - attempts;
        
        if (remaining <= 0) {
             throw new Exception("Account LOCKED. Contact Admin.");
        }
        throw new Exception("Incorrect credentials. Attempts remaining: " + remaining);
    }
}
   
     //Admin/Setup use only
     
    public boolean registerUser(String username, String rawPassword, String role) {
        try {
            // 1. Hash the password
            String hash = hasher.hashPassword(rawPassword);
            
            // 2. Create User Object
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPasswordHash(hash);
            newUser.setRole(role);
            newUser.setStatus(User.STATUS_ACTIVE);
            
            // 3. Save to DB
            int id = authDAO.createUser(newUser);
            return id > 0;
            
        } catch (Exception e) {
            logger.error("Error registering user {}", username, e);
            return false;
        }
    }

    public boolean changePassword(int userId, String oldPass, String newPass) {
        try {            
            String currentHash = authDAO.getPasswordHashByUserId(userId); 
            
            if (currentHash != null && hasher.checkPassword(oldPass, currentHash)) {
                String newHash = hasher.hashPassword(newPass);
                return authDAO.updatePassword(userId, newHash);
            }
            return false;
        } catch (Exception e) {
            logger.error("Password change failed", e);
            return false;
        }
    }
}