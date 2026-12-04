package service;

import model.Room;
import storage.RoomStorage;

public class RoomService implements IRoomService {

    private final bus.EventBus bus;
    private final RoomStorage storage;

    public RoomService(bus.EventBus bus) {
        this(bus, new RoomStorage());
    }

    public RoomService(bus.EventBus bus, RoomStorage storage) {
        this.bus = bus;
        this.storage = storage;
        bus.subscribe(event.MaintenanceClearRequested.class, this::onMaintenanceClearRequested);
        bus.subscribe(event.RoomClearRequested.class, this::onRoomClearRequested);
        bus.subscribe(event.RoomRequested.class, this::onRoomRequested);
        bus.subscribe(event.MaintenanceRequested.class, this::onMaintenanceRequested);
    }

    public RoomStorage getStorage() {
        return storage;
    }

    @Override
    public void clearRoom(int roomNumber) {
        storage.clearRoom(roomNumber);
    }

    @Override
    public void view() {
        if (storage.getRoomCount() == 0) {
            System.out.println("No rooms have been set up.");
            return;
        }
        for (Room room : storage.getAllRooms().values()) {
            System.out.println(room);
        }
    }

    @Override
    public void setup(int roomNumber) {
        storage.setupRooms(roomNumber);
    }

    private boolean reserveRoom(int roomNumber, String patientName, String extendedInfo) {
        return storage.reserveForPatient(roomNumber, patientName, extendedInfo);
    }

    private boolean reserveRoomMaintenance(int roomNumber, String type, String description) {
        return storage.reserveForMaintenance(roomNumber, type, description);
    }

    private void onRoomRequested(event.RoomRequested event) {
        boolean reserved = reserveRoom(event.roomNumber(), event.patientName(), event.extendedInfo());
        bus.publish(new event.OccupancyReported(event.roomNumber(), reserved));
    }

    private void onMaintenanceRequested(event.MaintenanceRequested event) {
        boolean reserved = reserveRoomMaintenance(event.roomNumber(), event.type(), event.description());
        bus.publish(new event.OccupancyReported(event.roomNumber(), reserved));
    }

    private void onRoomClearRequested(event.RoomClearRequested event) {
        boolean cleared = storage.clearPatient(event.roomNumber());
        bus.publish(new event.OccupancyReported(event.roomNumber(), cleared));
    }

    private void onMaintenanceClearRequested(event.MaintenanceClearRequested event) {
        boolean cleared = storage.clearMaintenance(event.roomNumber());
        bus.publish(new event.OccupancyReported(event.roomNumber(), cleared));
    }
}