package dao;

import db.DatabaseManager;
import model.Booking;
import model.BookingStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Date;
import java.util.Vector;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat; // Import this

/**
 * Handles all database operations for the 'bookings' table.
 * **MODIFIED: Added getBookingById and updateBooking.**
 */
public class BookingDAO {

    private Connection conn;

    public BookingDAO() {
        this.conn = DatabaseManager.getConnection();
    }

    /**
     * Checks for scheduling conflicts.
     *
     * @param roomId The ID of the room.
     * @param date The date of the booking.
     * @param startTime The start time.
     * @param endTime The end time.
     * @param excludeBookingId The ID of a booking to exclude from the check (used for updates).
     * @return true if there is a conflict, false otherwise.
     */
    public boolean hasConflict(int roomId, Date date, Time startTime, Time endTime, int excludeBookingId) {
        String sql = "SELECT COUNT(*) FROM bookings "
                + "WHERE room_id = ? AND booking_date = ? "
                + "AND status = 'Approved' " // Only check against approved bookings
                + "AND booking_id != ? " // Exclude the booking we are updating
                + "AND ((? < end_time AND ? > start_time) OR " // Check for overlap
                + "(? = start_time) OR " // Check for exact start time match
                + "(? < end_time AND ? > start_time))";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            pstmt.setDate(2, date);
            pstmt.setInt(3, excludeBookingId);
            pstmt.setTime(4, startTime);
            pstmt.setTime(5, startTime);
            pstmt.setTime(6, startTime);
            pstmt.setTime(7, endTime);
            pstmt.setTime(8, endTime);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // If count > 0, there is a conflict
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return true; // Fail safe
    }

    /**
     * Creates a new booking.
     *
     * @param booking The Booking object to create.
     * @return true if successful, false if conflict or error.
     */
    public boolean createBooking(Booking booking) {
        // Check for conflicts before inserting
        if (hasConflict(booking.getRoomId(), booking.getBookingDate(), booking.getStartTime(), booking.getEndTime(), 0)) {
            System.err.println("Conflict detected. Booking rejected.");
            return false;
        }

        String sql = "INSERT INTO bookings (user_id, room_id, host_name, event_name, booking_date, start_time, end_time, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, booking.getUserId());
            pstmt.setInt(2, booking.getRoomId());
            pstmt.setString(3, booking.getHostName());
            pstmt.setString(4, booking.getEventName());
            pstmt.setDate(5, booking.getBookingDate());
            pstmt.setTime(6, booking.getStartTime());
            pstmt.setTime(7, booking.getEndTime());
            pstmt.setString(8, BookingStatus.Pending.name());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * --- NEW METHOD ---
     * Updates an existing booking (Admin Edit).
     *
     * @param booking The Booking object with updated data.
     * @return true if successful, false if conflict or error.
     */
    public boolean updateBooking(Booking booking) {
        // Check for conflicts, excluding the booking we are trying to update
        if (hasConflict(booking.getRoomId(), booking.getBookingDate(), booking.getStartTime(), booking.getEndTime(), booking.getBookingId())) {
            System.err.println("Conflict detected. Update rejected.");
            return false;
        }

        String sql = "UPDATE bookings SET "
                + "room_id = ?, "
                + "host_name = ?, "
                + "event_name = ?, "
                + "booking_date = ?, "
                + "start_time = ?, "
                + "end_time = ? "
                + "WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, booking.getRoomId());
            pstmt.setString(2, booking.getHostName());
            pstmt.setString(3, booking.getEventName());
            pstmt.setDate(4, booking.getBookingDate());
            pstmt.setTime(5, booking.getStartTime());
            pstmt.setTime(6, booking.getEndTime());
            pstmt.setInt(7, booking.getBookingId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * Updates the status (and optionally comment) of a booking.
     *
     * @param bookingId The ID of the booking to update.
     * @param newStatus The new status (Approved or Rejected).
     * @param adminComment The admin's comment (can be null).
     * @return true if successful, false otherwise.
     */
    public boolean updateBookingStatus(int bookingId, BookingStatus newStatus, String adminComment) {
        // If approving, we MUST check for conflicts first.
        if (newStatus == BookingStatus.Approved) {
            Booking booking = getBookingById(bookingId); // <-- USES NEW METHOD
            if (booking == null) return false; // Booking not found
            
            // Check for conflicts, excluding this booking (in case it was edited)
            if (hasConflict(booking.getRoomId(), booking.getBookingDate(), booking.getStartTime(), booking.getEndTime(), bookingId)) {
                System.err.println("Conflict detected on Approval. Rejecting.");
                // Automatically reject if conflict exists
                updateBookingStatus(bookingId, BookingStatus.Rejected, "Auto-rejected due to scheduling conflict with an existing booking.");
                return false;
            }
        }
        
        String sql = "UPDATE bookings SET status = ?, admin_comment = ? WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newStatus.name());
            pstmt.setString(2, adminComment);
            pstmt.setInt(3, bookingId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Gets a DefaultTableModel for bookings based on status.
     * ... (This method is unchanged) ...
     */
    public DefaultTableModel getBookingsTableModel(BookingStatus status) {
        // SQL query joins with users and rooms to get names
        String sql = "SELECT b.booking_id, b.host_name, b.event_name, r.room_name, b.booking_date, b.start_time, b.end_time, u.full_name "
                + "FROM bookings b "
                + "JOIN users u ON b.user_id = u.user_id "
                + "JOIN rooms r ON b.room_id = r.room_id "
                + "WHERE b.status = ? "
                + "ORDER BY b.booking_date, b.start_time";

        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID"); // Hidden
        columnNames.add("Host");
        columnNames.add("Event");
        columnNames.add("Venue");
        columnNames.add("Date");
        columnNames.add("From");
        columnNames.add("To");
        if (status == BookingStatus.Pending) {
             columnNames.add("Booked By"); // Show who booked it in Pending
        }

        Vector<Vector<Object>> data = new Vector<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("booking_id")); // ID
                    row.add(rs.getString("host_name"));
                    row.add(rs.getString("event_name"));
                    row.add(rs.getString("room_name"));
                    row.add(dateFormat.format(rs.getDate("booking_date")));
                    row.add(timeFormat.format(rs.getTime("start_time")));
                    row.add(timeFormat.format(rs.getTime("end_time")));
                    if (status == BookingStatus.Pending) {
                        row.add(rs.getString("u.full_name"));
                    }
                    data.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells not editable
            }
        };
    }

    /**
     * Gets a DefaultTableModel for all bookings by a specific user.
     * ... (This method is unchanged) ...
     */
    public DefaultTableModel getBookingsByUser(int userId) {
        String sql = "SELECT b.host_name, b.event_name, r.room_name, b.booking_date, b.start_time, b.end_time, b.status, b.admin_comment "
                + "FROM bookings b "
                + "JOIN rooms r ON b.room_id = r.room_id "
                + "WHERE b.user_id = ? "
                + "ORDER BY b.requested_at DESC";

        Vector<String> columnNames = new Vector<>();
        columnNames.add("Host");
        columnNames.add("Event");
        columnNames.add("Venue");
        columnNames.add("Date");
        columnNames.add("From");
        columnNames.add("To");
        columnNames.add("Status");
        columnNames.add("Admin Comment");

        Vector<Vector<Object>> data = new Vector<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getString("host_name"));
                    row.add(rs.getString("event_name"));
                    row.add(rs.getString("room_name"));
                    row.add(dateFormat.format(rs.getDate("booking_date")));
                    row.add(timeFormat.format(rs.getTime("start_time")));
                    row.add(timeFormat.format(rs.getTime("end_time")));
                    row.add(rs.getString("status"));
                    
                    String comment = rs.getString("admin_comment");
                    row.add(comment == null ? "" : comment); // Add comment, or empty string if null
                    
                    data.add(row);
                }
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
     * Gets a DefaultTableModel for PENDING bookings by a specific user.
     * ... (This method is unchanged) ...
     */
    public DefaultTableModel getBookingsByUserAndStatus(int userId, BookingStatus status) {
        String sql = "SELECT b.booking_id, b.host_name, b.event_name, r.room_name, b.booking_date, b.start_time, b.end_time "
                + "FROM bookings b "
                + "JOIN rooms r ON b.room_id = r.room_id "
                + "WHERE b.user_id = ? AND b.status = ? "
                + "ORDER BY b.booking_date, b.start_time";

        Vector<String> columnNames = new Vector<>();
        columnNames.add("ID"); // Hidden
        columnNames.add("Host");
        columnNames.add("Event");
        columnNames.add("Venue");
        columnNames.add("Date");
        columnNames.add("From");
        columnNames.add("To");

        Vector<Vector<Object>> data = new Vector<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy");
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

                while (rs.next()) {
                    Vector<Object> row = new Vector<>();
                    row.add(rs.getInt("booking_id")); // ID
                    row.add(rs.getString("host_name"));
                    row.add(rs.getString("event_name"));
                    row.add(rs.getString("room_name"));
                    row.add(dateFormat.format(rs.getDate("booking_date")));
                    row.add(timeFormat.format(rs.getTime("start_time")));
                    row.add(timeFormat.format(rs.getTime("end_time")));
                    data.add(row);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table cells not editable
            }
        };
    }
    
    /**
     * --- NEW METHOD ---
     * Gets a single booking by its ID.
     *
     * @param bookingId The ID of the booking.
     * @return A Booking object, or null if not found.
     */
    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Booking(
                            rs.getInt("booking_id"),
                            rs.getInt("user_id"),
                            rs.getInt("room_id"),
                            rs.getString("host_name"),
                            rs.getString("event_name"),
                            rs.getDate("booking_date"),
                            rs.getTime("start_time"),
                            rs.getTime("end_time"),
                            BookingStatus.fromString(rs.getString("status")),
                            rs.getString("admin_comment")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}