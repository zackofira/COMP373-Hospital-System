package storage;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import model.Room;

/**
 * In-memory data structure for storing and managing hospital rooms by room number.
 */
public class RoomStorage {

    private final NavigableMap<Integer, Room> rooms = new TreeMap<>();

    /**
     * Initializes rooms numbered 1 through {@code count}, preserving any existing rooms.
     */
    public void setupRooms(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("Room count must be positive: " + count);
        }
        for (int i = 1; i <= count; i++) {
            rooms.putIfAbsent(i, new Room(i));
        }
    }

    /**
     * Adds a single room if it does not already exist.
     */
    public Room addRoom(int roomNumber) {
        return rooms.computeIfAbsent(roomNumber, Room::new);
    }

    public Optional<Room> getRoom(int roomNumber) {
        return Optional.ofNullable(rooms.get(roomNumber));
    }

    public NavigableMap<Integer, Room> getAllRooms() {
        return Collections.unmodifiableNavigableMap(rooms);
    }

    public boolean hasRoom(int roomNumber) {
        return rooms.containsKey(roomNumber);
    }

    public boolean isRoomAvailable(int roomNumber) {
        Room room = rooms.get(roomNumber);
        return room != null && room.isAvailable();
    }

    public boolean isRoomOccupied(int roomNumber) {
        Room room = rooms.get(roomNumber);
        return room != null && room.isOccupied();
    }

    public boolean isRoomUnderMaintenance(int roomNumber) {
        Room room = rooms.get(roomNumber);
        return room != null && room.isUnderMaintenance();
    }

    public boolean reserveForPatient(int roomNumber, String patientName, String extendedInfo) {
        Room room = rooms.get(roomNumber);
        if (room == null || !room.isAvailable()) {
            return false;
        }
        room.assignPatient(patientName, extendedInfo);
        return true;
    }

    public boolean reserveForMaintenance(int roomNumber, String type, String description) {
        Room room = rooms.get(roomNumber);
        if (room == null || !room.isAvailable()) {
            return false;
        }
        room.assignMaintenance(type, description);
        return true;
    }

    public boolean clearPatient(int roomNumber) {
        Room room = rooms.get(roomNumber);
        if (room == null || !room.isOccupied()) {
            return false;
        }
        room.clear();
        return true;
    }

    public boolean clearMaintenance(int roomNumber) {
        Room room = rooms.get(roomNumber);
        if (room == null || !room.isUnderMaintenance()) {
            return false;
        }
        room.clear();
        return true;
    }

    public boolean clearRoom(int roomNumber) {
        Room room = rooms.get(roomNumber);
        if (room == null) {
            return false;
        }
        room.clear();
        return true;
    }

    public int getRoomCount() {
        return rooms.size();
    }

    public void clearAll() {
        rooms.clear();
    }
}
