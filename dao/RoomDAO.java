package dao;

import db.DatabaseManager;
import model.Room;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all database operations for the 'rooms' table.
 * **MODIFIED: Added getRoomById.**
 */
public class RoomDAO {

    private Connection conn;

    public RoomDAO() {
        this.conn = DatabaseManager.getConnection();
    }

    /**
     * Fetches all rooms from the database.
     *
     * @return A list of Room objects.
     */
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms ORDER BY room_name ASC";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_name")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }
    
    /**
     * Finds a room by its name.
     * @param roomName The name of the room.
     * @return A Room object, or null if not found.
     */
    public Room getRoomByName(String roomName) {
        String sql = "SELECT * FROM rooms WHERE room_name = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomName);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_name")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * --- NEW METHOD ---
     * Finds a room by its ID.
     * @param roomId The ID of the room.
     * @return A Room object, or null if not found.
     */
    public Room getRoomById(int roomId) {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_name")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // Should not happen if data is consistent
    }
}