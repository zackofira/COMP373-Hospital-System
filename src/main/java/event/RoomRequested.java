package event;
import bus.Event;

public record RoomRequested(int roomNumber, String patientName, String extendedInfo) implements Event {
    
}
