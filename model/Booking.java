package model;

import java.sql.Time;
import java.sql.Date;

/**
 * POJO representing a Booking.
 * **MODIFIED: Added setBookingId.**
 */
public class Booking {
    private int bookingId;
    private int userId;
    private int roomId;
    private String hostName;
    private String eventName;
    private Date bookingDate;
    private Time startTime;
    private Time endTime;
    private BookingStatus status;
    private String adminComment;

    // For creating a new booking
    public Booking(int userId, int roomId, String hostName, String eventName, Date bookingDate, Time startTime, Time endTime) {
        this.userId = userId;
        this.roomId = roomId;
        this.hostName = hostName;
        this.eventName = eventName;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = BookingStatus.Pending; // Default status
    }

    // For retrieving a booking from the database
    public Booking(int bookingId, int userId, int roomId, String hostName, String eventName, Date bookingDate, Time startTime, Time endTime, BookingStatus status, String adminComment) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.roomId = roomId;
        this.hostName = hostName;
        this.eventName = eventName;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.adminComment = adminComment;
    }

    // Getters
    public int getBookingId() { return bookingId; }
    public int getUserId() { return userId; }
    public int getRoomId() { return roomId; }
    public String getHostName() { return hostName; }
    public String getEventName() { return eventName; }
    public Date getBookingDate() { return bookingDate; }
    public Time getStartTime() { return startTime; }
    public Time getEndTime() { return endTime; }
    public BookingStatus getStatus() { return status; }
    public String getAdminComment() { return adminComment; }
    
    // Setters
    
    /**
     * --- NEW METHOD ---
     * Sets the booking ID. This is used when updating a booking.
     * @param bookingId The ID of the booking.
     */
    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }
    
    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }
}