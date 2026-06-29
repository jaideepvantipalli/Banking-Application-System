package bank.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import bank.constants.AppConstants;

/**
 * Singleton class to manage the lifecycle of the Oracle Database connection.
 * Demonstrates: Encapsulation, Singleton Pattern, Exception Handling, File Handling.
 */
public class DBConnection {
    private static Connection connection = null;

    // Private constructor prevents instantiation from outside
    private DBConnection() {}

    /**
     * Retrieves the single active database connection (Singleton).
     * Automatically registers the JDBC driver and disables Auto-Commit for safe transactions.
     *
     * @return Connection active JDBC connection
     * @throws SQLException if database access or configuration loading fails
     */
    public static Connection getConnection() throws SQLException {
        // Double-Checked Locking implementation for thread safety
        if (connection == null || connection.isClosed()) {
            synchronized (DBConnection.class) {
                if (connection == null || connection.isClosed()) {
                    Properties props = new Properties();
                    
                    // Load database credentials from the external properties file
                    try (FileInputStream fis = new FileInputStream(AppConstants.DB_PROPERTIES_FILE)) {
                        props.load(fis);
                    } catch (IOException e) {
                        throw new SQLException("Failed to load database properties from " 
                                + AppConstants.DB_PROPERTIES_FILE + ". Check if the file exists.", e);
                    }

                    String url = props.getProperty("db.url");
                    String username = props.getProperty("db.username");
                    String password = props.getProperty("db.password");

                    try {
                        // Explicitly register Oracle JDBC Driver
                        Class.forName("oracle.jdbc.OracleDriver");
                        
                        // Establish Connection
                        connection = DriverManager.getConnection(url, username, password);
                        
                        // CRITICAL: Disable Auto-Commit for transaction control (ACID compliance)
                        // If auto-commit is true, every individual SQL statement commits automatically.
                        // For money transfers, we MUST group multiple updates into one single transaction.
                        connection.setAutoCommit(false);
                        
                    } catch (ClassNotFoundException e) {
                        throw new SQLException("Oracle JDBC Driver not found in classpath. Ensure ojdbc11.jar is configured.", e);
                    }
                }
            }
        }
        return connection;
    }

    /**
     * Closes the active database connection if open.
     */
    public static void closeConnection() {
        synchronized (DBConnection.class) {
            if (connection != null) {
                try {
                    if (!connection.isClosed()) {
                        connection.close();
                        System.out.println("[Database] Connection closed successfully.");
                    }
                } catch (SQLException e) {
                    System.err.println("[Database Error] Failed to close connection: " + e.getMessage());
                } finally {
                    connection = null;
                }
            }
        }
    }

    /**
     * Simple testing routine to verify the database connection works.
     */
    public static void main(String[] args) {
        System.out.println("Testing Oracle Database connection...");
        try (Connection conn = DBConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("SUCCESS: Connected to Oracle Database successfully!");
                System.out.println("Auto-Commit Status: " + conn.getAutoCommit());
                System.out.println("Database Product Name: " + conn.getMetaData().getDatabaseProductName());
                System.out.println("Database Product Version: " + conn.getMetaData().getDatabaseProductVersion());
            }
        } catch (SQLException e) {
            System.err.println("CONNECTION FAILED!");
            System.err.println("Error Message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
