package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Manages the connection to the MySQL database.
 * This is a singleton class to ensure only one connection is established.
 */
public class DatabaseManager {

    // --- !!! IMPORTANT !!! ---
    // --- UPDATE THESE VALUES ---
    private static final String DB_URL = "jdbc:mysql://localhost:3306/school_booking_system";
    private static final String DB_USER = "root"; // Your MySQL username
    private static final String DB_PASSWORD = ""; // Your MySQL password
    // -------------------------

    private static Connection connection;

    /**
     * Private constructor to prevent instantiation.
     */
    private DatabaseManager() {
    }

    /**
     * Gets the single instance of the database connection.
     *
     * @return The database connection.
     */
    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Register the MySQL driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                // Establish the connection
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            } catch (ClassNotFoundException e) {
                System.err.println("MySQL JDBC Driver not found!");
                e.printStackTrace();
                showErrorDialog("Database driver not found. Please add the MySQL Connector/J library.");
            } catch (SQLException e) {
                System.err.println("Failed to connect to the database!");
                e.printStackTrace();
                showErrorDialog("Failed to connect to database. Check connection settings and ensure MySQL is running.");
            }
        }
        return connection;
    }

    /**
     * Closes the database connection.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null; // Reset the connection
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    
    private static void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(null, message, "Database Connection Error", JOptionPane.ERROR_MESSAGE);
    }
}