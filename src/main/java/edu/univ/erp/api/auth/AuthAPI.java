package edu.univ.erp.api.auth;

import edu.univ.erp.api.common.ServiceResult;
import edu.univ.erp.auth.session.Session;
import edu.univ.erp.domain.User;
import edu.univ.erp.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
public class AuthAPI {
    private static final Logger logger = LoggerFactory.getLogger(AuthAPI.class);
    private final AuthService authService = new AuthService();

    public ServiceResult<User> login(String username, String password) {
        try {
            // Service throws Exception if fail
            User user = authService.login(username, password);
            return ServiceResult.success("Login Successful", user);
            
        } catch (Exception e) {
            logger.warn("API Login failed: {}", e.getMessage());
            // Return clean error for UI
            return ServiceResult.error(e.getMessage());
        }
    }

    public ServiceResult<Boolean> changePassword(int userId, String oldPass, String newPass) {
        boolean changed = authService.changePassword(userId, oldPass, newPass);
        if (changed) return ServiceResult.success("Password changed successfully", true);
        return ServiceResult.error("Failed to change password. Check old password.");
    }

    public void logout() {
        Session.getInstance().logout();
        logger.info("User logged out");
    }
}