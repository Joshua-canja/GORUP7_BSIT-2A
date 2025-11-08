package model;

/**
 * Represents the booking statuses in the system.
 */
public enum BookingStatus {
    Pending,
    Approved,
    Rejected;
    
    /**
     * Parses a string to a BookingStatus enum.
     * @param statusString The string to parse.
     * @return The corresponding BookingStatus, or null if not found.
     */
    public static BookingStatus fromString(String statusString) {
        for (BookingStatus status : BookingStatus.values()) {
            if (status.name().equalsIgnoreCase(statusString)) {
                return status;
            }
        }
        return null;
    }
}