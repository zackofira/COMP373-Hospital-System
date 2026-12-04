package service;

public class MaintenanceService implements IMaintenanceService {
    
    private bus.EventBus bus;

    public MaintenanceService(bus.EventBus bus) {
        this.bus = bus;
        bus.subscribe(event.OccupancyReported.class, this::onOccupancyReported);
    }

    @Override
    public void requestMaintenance(int roomNumber, String type, String description) {
        // Implementation for requesting maintenance
        // You can publish an event to the event bus here

        bus.publish(new event.MaintenanceRequested(roomNumber, type, description));
    }

    @Override
    public void clearMaintenance(int roomNumber) {
        // Implementation for clearing maintenance
        // You can publish an event to the event bus here

        bus.publish(new event.MaintenanceClearRequested(roomNumber));
    }

    private void onOccupancyReported(event.OccupancyReported event) {
        // Handle the OccupancyReported event
        if (event.isOccupied()) {
            System.out.println("Success!");
        } else {
            System.out.println("Failure!");
        }
    }
}