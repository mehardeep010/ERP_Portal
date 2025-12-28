package edu.univ.erp.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;    
import org.slf4j.LoggerFactory;
import java.sql.Connection;
import java.sql.SQLException;

public class DBConnection {

    // 1. Create the Logger (Standard boilerplate line)
    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);

    // These hold the "Pools" of connections
    private static HikariDataSource erpDataSource;
    private static HikariDataSource authDataSource;

    static {
        try {
            logger.info("Initializing Database Connection Pools...");

            // SIMPLIFICATION: We reuse the same logic for both databases
            erpDataSource = createPool("jdbc:mysql://localhost:3306/erp_db", 10);
            authDataSource = createPool("jdbc:mysql://localhost:3306/auth_db", 5);

            logger.info("All Database Connection Pools started successfully!");

        } catch (Exception e) {
            // This will print the error in RED in your console (thanks to logback.xml)
            logger.error("CRITICAL: Failed to initialize database pools", e);
        }
    }

    // Helper method to create a pool.
    private static HikariDataSource createPool(String url, int poolSize) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername("root");
        config.setPassword("cse@IIITD1"); // Keep your password here
        config.setMaximumPoolSize(poolSize);
        
        // Speed Optimizations
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "256");
        
        return new HikariDataSource(config);
    }
    
    // This is what your DAOs will call
    public static Connection getERPConnection() throws SQLException {
        return erpDataSource.getConnection();
    }

    public static Connection getAuthConnection() throws SQLException {
        return authDataSource.getConnection();
    }

    // Good practice: Close pools when the app shuts down
    public static void shutdown() {
        if (erpDataSource != null) erpDataSource.close();
        if (authDataSource != null) authDataSource.close();
        logger.info("Database pools closed.");
    }

    // --- Testing Method ---
    // public static void main(String[] args) {
    //     logger.info("--- Testing HikariCP Connection ---");
        
    //     try (Connection erpConn = getERPConnection();
    //          Connection authConn = getAuthConnection()) {

    //         // Replaced System.out.println with logger.info
    //         // {} is a placeholder that gets replaced by the variable (faster than using +)
    //         logger.info("Success! Connected to ERP DB: {}", erpConn.getCatalog());
    //         logger.info("Success! Connected to Auth DB: {}", authConn.getCatalog());

    //     } catch (SQLException e) {
    //         // Replaced System.err.println with logger.error
    //         logger.error("Test Connection Failed", e);
    //     }
    // }
}