package event;
import bus.Event;

public record OccupancyReported(int roomNumber, boolean isOccupied) implements Event{
    
}
