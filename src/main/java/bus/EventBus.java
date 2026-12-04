package bus;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class EventBus {

    // event type -> handlers registered for that type
    private final Map<Class<? extends Event>, List<Consumer<? extends Event>>> handlers = new HashMap<>();

    public <T extends Event> void subscribe(Class<T> eventType, Consumer<T> handler) {
        handlers.computeIfAbsent(eventType, k -> new ArrayList<>()).add(handler);
    }

    @SuppressWarnings("unchecked")
    public <T extends Event> void publish(T event) {
        List<Consumer<? extends Event>> list = handlers.get(event.getClass());
        if (list == null) return; // nobody is listening, which is fine

        // copy so a handler can subscribe or publish without breaking the loop
        for (Consumer<? extends Event> handler : new ArrayList<>(list)) {
            ((Consumer<T>) handler).accept(event);
        }
    }
}

//event bus code provided entirely by claude