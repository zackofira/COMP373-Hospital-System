package event;
import bus.Event;

public record RoomClearRequested(int roomNumber) implements Event{
    
}
