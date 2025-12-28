package edu.univ.erp.test;

import edu.univ.erp.domain.User;
import edu.univ.erp.service.AuthService;

public class AuthTest {
    public static void main(String[] args) {
        AuthService authService = new AuthService();

        System.out.println("--- 1. Seeding Admin User ---");
        // Create an Admin so we can log in
        // Note: Password "admin123" will be hashed by registerUser
        boolean created = authService.registerUser("admin", "admin123", User.ROLE_ADMIN);
        System.out.println("User Created (or already exists): " + created);

        System.out.println("\n--- 2. Testing Login (Success Case) ---");
        try {
            User u = authService.login("admin", "admin123");
            System.out.println("Login Successful! Welcome " + u.getRole() + " " + u.getUsername());
        } catch (Exception e) {
            System.err.println("Login Failed: " + e.getMessage());
        }

        System.out.println("\n--- 3. Testing Login (Fail Case) ---");
        try {
            authService.login("admin", "wrongpass");
        } catch (Exception e) {
            System.out.println("Expected Failure: " + e.getMessage());
        }
    }
}
