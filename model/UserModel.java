package model;

/**
 * Plain Old Java Object (POJO) representing a User.
 * This class holds the data for a user.
 */
public class UserModel {
    private int userId;
    private String fullName;
    private String username;
    private String password; // Should be used for setting, not storing long-term
    private Role role;

    // Full constructor
    public UserModel(int userId, String fullName, String username, Role role) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.role = role;
    }

    // Constructor for registration (password is set separately)
    public UserModel(String fullName, String username, Role role) {
        this.fullName = fullName;
        this.username = username;
        this.role = role;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    // Setter for password (used during registration/login)
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getPassword() {
        return password;
    }
}