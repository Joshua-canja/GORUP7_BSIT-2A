package model;

/**
 * POJO representing a Room.
 */
public class Room {
    private int roomId;
    private String roomName;

    public Room(int roomId, String roomName) {
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    // Override toString() so it displays nicely in a JComboBox
    @Override
    public String toString() {
        return roomName;
    }
}