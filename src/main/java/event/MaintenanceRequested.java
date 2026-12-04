package event;
import bus.Event;

public record MaintenanceRequested(int roomNumber, String type, String description) implements Event {
    
}
