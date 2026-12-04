package model;

import java.util.Objects;

/**
 * Represents a hospital room and its current patient or maintenance assignment.
 */
public class Room {

    private final int roomNumber;
    private RoomStatus status;
    private String patientName;
    private String extendedInfo;
    private String maintenanceType;
    private String maintenanceDescription;

    /**
     * Creates a new available room with the given room number.
     */
    public Room(int roomNumber) {
        if (roomNumber <= 0) {
            throw new IllegalArgumentException("Room number must be positive: " + roomNumber);
        }
        this.roomNumber = roomNumber;
        this.status = RoomStatus.AVAILABLE;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getExtendedInfo() {
        return extendedInfo;
    }

    public String getMaintenanceType() {
        return maintenanceType;
    }

    public String getMaintenanceDescription() {
        return maintenanceDescription;
    }

    public boolean isAvailable() {
        return status == RoomStatus.AVAILABLE;
    }

    public boolean isOccupied() {
        return status == RoomStatus.OCCUPIED;
    }

    public boolean isUnderMaintenance() {
        return status == RoomStatus.MAINTENANCE;
    }

    /**
     * Assigns a patient to this room if it is currently available.
     */
    public void assignPatient(String patientName, String extendedInfo) {
        if (!isAvailable()) {
            throw new IllegalStateException("Room " + roomNumber + " is not available (status: " + status + ")");
        }
        this.status = RoomStatus.OCCUPIED;
        this.patientName = Objects.requireNonNullElse(patientName, "");
        this.extendedInfo = Objects.requireNonNullElse(extendedInfo, "");
        this.maintenanceType = null;
        this.maintenanceDescription = null;
    }

    /**
     * Places this room under maintenance if it is currently available.
     */
    public void assignMaintenance(String type, String description) {
        if (!isAvailable()) {
            throw new IllegalStateException("Room " + roomNumber + " is not available (status: " + status + ")");
        }
        this.status = RoomStatus.MAINTENANCE;
        this.maintenanceType = Objects.requireNonNullElse(type, "");
        this.maintenanceDescription = Objects.requireNonNullElse(description, "");
        this.patientName = null;
        this.extendedInfo = null;
    }

    /**
     * Clears any patient or maintenance assignment and marks the room available.
     */
    public void clear() {
        this.status = RoomStatus.AVAILABLE;
        this.patientName = null;
        this.extendedInfo = null;
        this.maintenanceType = null;
        this.maintenanceDescription = null;
    }

    @Override
    public String toString() {
        return switch (status) {
            case AVAILABLE -> "Room " + roomNumber + ": AVAILABLE";
            case OCCUPIED -> "Room " + roomNumber + ": OCCUPIED (Patient: " + patientName + ", Info: " + extendedInfo + ")";
            case MAINTENANCE -> "Room " + roomNumber + ": MAINTENANCE (Type: " + maintenanceType + ", Description: " + maintenanceDescription + ")";
        };
    }
}
