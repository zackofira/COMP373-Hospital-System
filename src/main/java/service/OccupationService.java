package service;

public class OccupationService implements IOccupationService {

    private bus.EventBus bus;

    public OccupationService(bus.EventBus bus) {
        this.bus = bus;
        bus.subscribe(event.OccupancyReported.class, this::onOccupancyReported);
    }

    @Override
    public void requestPatient(int roomNumber, String name, String description) {
        // Implementation for requesting a patient
        // You can publish an event to the event bus here

        bus.publish(new event.RoomRequested(roomNumber, name, description));
    }

    @Override
    public void clearPatient(int roomNumber) {
        // Implementation for clearing a patient
        // You can publish an event to the event bus here

        bus.publish(new event.RoomClearRequested(roomNumber));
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