package dao;

import db.DatabaseManager;
import model.Role;
import model.UserModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;

/**
 * Handles all database operations related to the 'users' table.
 */
public class UserDAO {

    private Connection conn;

    public UserDAO() {
        this.conn = DatabaseManager.getConnection();
    }

    /**
     * Authenticates a user.
     *
     * @param username The user's username.
     * @param password The user's password.
     * @return UserModel object if login is successful, null otherwise.
     */
    public UserModel loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password); // In a real app, hash the password

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // User found, create and return UserModel
                    return new UserModel(
                            rs.getInt("user_id"),
                            rs.getString("full_name"),
                            rs.getString("username"),
                            Role.fromString(rs.getString("role"))
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // User not found or password incorrect
    }

    /**
     * Registers a new user.
     *
     * @param user The UserModel object containing new user data.
     * @return true if registration is successful, false otherwise.
     */
    public boolean registerUser(UserModel user) {
        String sql = "INSERT INTO users (full_name, username, password, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getUsername());
            pstmt.setString(3, user.getPassword()); // Assumes password is set in the model
            pstmt.setString(4, user.getRole().name());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            // Check for unique constraint violation (username already exists)
            if (e.getErrorCode() == 1062) { // 1062 is MySQL code for duplicate entry
                return false;
            }
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Gets a list of all users who are not Admins.
     * @return A list of UserModel objects.
     */
    public List<UserModel> getNonAdminUsers() {
        List<UserModel> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role != 'Admin'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                UserModel user = new UserModel(
                        rs.getInt("user_id"),
                        rs.getString("full_name"),
                        rs.getString("username"),
                        Role.fromString(rs.getString("role"))
                );
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    
    /**
     * NEW METHOD
     * Gets a DefaultTableModel of all users who are not Admins.
     * @return A DefaultTableModel for the Admin's TeamList.
     */
    public DefaultTableModel getUsersTableModel() {
        String sql = "SELECT user_id, full_name, username, role FROM users WHERE role != 'Admin'";
        
        Vector<String> columnNames = new Vector<>();
        columnNames.add("User ID"); // Will be hidden
        columnNames.add("Full Name");
        columnNames.add("Username");
        columnNames.add("Role");

        Vector<Vector<Object>> data = new Vector<>();

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rs.getInt("user_id"));
                row.add(rs.getString("full_name"));
                row.add(rs.getString("username"));
                row.add(rs.getString("role"));
                data.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    
    /**
     * NEW METHOD
     * Deletes a user from the database.
     * @param userId The ID of the user to delete.
     * @return true if successful, false otherwise.
     */
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            // Handle foreign key constraint violation if any (e.g., user has bookings)
            e.printStackTrace();
            return false;
        }
    }
}