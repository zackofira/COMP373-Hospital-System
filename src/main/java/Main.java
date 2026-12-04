import bus.EventBus;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import picocli.CommandLine;
import service.MaintenanceService;
import service.OccupationService;
import service.RoomService;
import storage.RoomFile;
import storage.RoomStorage;

@CommandLine.Command(
    name = "hospital-event-manager",
    description = "For creating, managing, and viewing hospital capacity.",
    mixinStandardHelpOptions = true
)

public class Main implements Runnable{

    private final RoomFile roomFile = new RoomFile(Path.of("rooms.properties"));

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
        try {
            if (eventType.equals("view")) {
                new RoomService(new EventBus(), roomFile.load()).view();
            } else {
                roomFile.update(this::execute);
            }
        } catch (IOException error) {
            throw new UncheckedIOException("Could not access room data: " + error.getMessage(), error);
        }
    }

    private void execute(RoomStorage storage) {
        EventBus bus = new EventBus();
        MaintenanceService maintenanceService = new MaintenanceService(bus);
        OccupationService occupationService = new OccupationService(bus);
        RoomService roomService = new RoomService(bus, storage);

        switch (this.eventType) {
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

