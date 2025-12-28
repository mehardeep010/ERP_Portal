package edu.univ.erp.test;

import edu.univ.erp.util.DBConnection;
import java.sql.Connection;

public class ConnectionTest {
    public static void main(String[] args) {
        System.out.println("--- Testing Database Connection ---");
        
        try (Connection conn = DBConnection.getAuthConnection()) {
            if (conn != null) {
                System.out.println("✅ SUCCESS: Connected to Auth Database!");
                System.out.println("   Driver: " + conn.getMetaData().getDriverName());
                System.out.println("   URL: " + conn.getMetaData().getURL());
            } else {
                System.err.println("❌ ERROR: Connection returned null (check DBConnection.java)");
            }
        } catch (Exception e) {
            System.err.println("❌ ERROR: Could not connect to database.");
            e.printStackTrace();
            System.out.println("\nChecklist:");
            System.out.println("1. Is MySQL running?");
            System.out.println("2. Did you create 'auth_db' and 'erp_db'?");
            System.out.println("3. Are the username/password in DBConnection.java correct?");
        }
    }
}