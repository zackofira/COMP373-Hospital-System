import java.util.EventListener;
import java.util.EventObject;
import picocli.CommandLine;

@CommandLine.Command(
    name = "hospital-event-manager",
    description = "For creating, managing, and viewing hospital capacity.",
    mixinStandardHelpOptions = true
)

public class Main implements Runnable{
    
    @CommandLine.Option(names = "--event", paramLabel = "E",
        defaultValue = "view",
        description = "Event type (default value: ${DEFAULT-VALUE})"
    )
    private String eventType;

    @CommandLine.Option(names = "--room", paramLabel = "R",
        defaultValue = "0",
        description = "Room # or count (default value: ${DEFAULT-VALUE})"
    )
    private int room;

    
    @CommandLine.Option(names = "--info", paramLabel = "I",
            defaultValue = "John Doe",
            description = "Patient name when used with checkin, maintenance type when used with maintenance (default value: ${DEFAULT-VALUE})"
        )
    private String secondaryInfo;

    @CommandLine.Option(names = "--more", paramLabel = "M",
            defaultValue = "Is sick.",
            description = "Extended info for event logging (default value: ${DEFAULT-VALUE})"
        )
    private String tertiaryInfo;

    @Override 
    public void run() {
        //view, setup, clear, checkin, maintenance
        if (this.eventType.equals("view")) {
            //create view event TODO

        } else if (this.eventType.equals("setup") || this.eventType.equals("clear")) {
            //create event TODO

        } else if (this.eventType.equals("checkin") || this.eventType.equals("maintenance")) {
            //create event TODO

        } else {
            throw new IllegalArgumentException("Invalid Input or Event");
        }
        //publish event to bus TODO
    }

    public static void main(String[] args) {
        System.exit( new CommandLine(new Main()).execute(args));
    }
}

