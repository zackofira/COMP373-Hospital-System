import java.util.EventListener;
import java.util.EventObject;
import picocli.CommandLine;

@CommandLine.Command(
    name = "hospital-event-manager",
    description = "For creating, managing, and viewing hospital capacity.",
    mixinStandardHelpOptions = true
)

public class Main implements Runnable{

    private bus.EventBus bus = new bus.EventBus();
    private service.MaintenanceService maintenanceService = new service.MaintenanceService(bus);
    private service.OccupationService occupationService = new service.OccupationService(bus);
    private service.RoomService roomService = new service.RoomService(bus);
    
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
    /*public void run() {
        //view, setup, clear, checkin, maintenance
        if (this.eventType.equals("view")) {
            //create view event TODO
            roomService.view();
        } else if (this.eventType.equals("setup") || this.eventType.equals("clear")) {
            //create event TODO

        } else if (this.eventType.equals("checkin") || this.eventType.equals("maintenance")) {
            //create event TODO

        } else {
            throw new IllegalArgumentException("Invalid Input or Event");
        }
        //publish event to bus TODO
    }*/
    public void run() {
        switch (this.eventType) {
            case "view":
                roomService.view();
                break;
            case "setup":
                roomService.setup(room);
                break;
            case "clear":
                roomService.clearRoom(room);
                break;
            case "checkin":
                occupationService.requestPatient(room, secondaryInfo, tertiaryInfo);
                break;
            case "beginmaintenance":
                maintenanceService.requestMaintenance(room, secondaryInfo, tertiaryInfo);
                break;
            case "checkout":
                occupationService.clearPatient(room);
                break;
            case "endmaintenance":
                maintenanceService.clearMaintenance(room);
                break;
            default:
                throw new IllegalArgumentException("Invalid Input or Event");
        }
    }

    public static void main(String[] args) {
        System.exit( new CommandLine(new Main()).execute(args));
    }
}

