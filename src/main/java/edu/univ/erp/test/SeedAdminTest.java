package edu.univ.erp.test;

import edu.univ.erp.domain.User;
import edu.univ.erp.service.AuthService;

public class SeedAdminTest {
    public static void main(String[] args) {
        System.out.println("--- Seeding Admin User ---");
        
        AuthService authService = new AuthService();
        String username = "admin";
        String password = "admin123";

        // 1. Try to register the user
        // This handles hashing and insertion into 'users_auth'
        boolean success = authService.registerUser(username, password, User.ROLE_ADMIN);

        if (success) {
            System.out.println("✅ SUCCESS: Admin user created.");
            System.out.println("   Username: " + username);
            System.out.println("   Password: " + password);
            System.out.println("   Status:   ACTIVE");
            System.out.println("You can now launch LoginFrame.java and log in.");
        } else {
            System.err.println("⚠️ WARNING: Could not create user.");
            System.err.println("   This usually means the user '" + username + "' ALREADY EXISTS.");
            System.err.println("   Try running AuthTest.java to attempt a login.");
        }
    }
}