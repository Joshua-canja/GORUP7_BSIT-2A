package model;

/**
 * Represents the user roles in the system.
 */
public enum Role {
    Student,
    Faculty,
    Admin;

    /**
     * Parses a string to a Role enum.
     * @param roleString The string to parse.
     * @return The corresponding Role, or null if not found.
     */
    public static Role fromString(String roleString) {
        for (Role role : Role.values()) {
            if (role.name().equalsIgnoreCase(roleString)) {
                return role;
            }
        }
        return null; // Or throw an exception
    }
}