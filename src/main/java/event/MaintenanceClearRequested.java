package event;
import bus.Event;

public record MaintenanceClearRequested(int roomNumber) implements Event {
    
}
