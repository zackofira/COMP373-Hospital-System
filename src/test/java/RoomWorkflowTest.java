import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class RoomWorkflowTest {
    @TempDir
    Path workingDirectory;

    @Test
    void checkInAndCheckOutPersistAcrossRuns() throws Exception {
        assertTrue(runSuccessfully().contains("No rooms have been set up."));
        runSuccessfully("--event", "setup", "--room", "5");
        runSuccessfully("--event", "checkin", "--room", "3", "--info", "Alex",
                "--more", "Observation");
        assertTrue(runSuccessfully().contains("Room 3: OCCUPIED (Patient: Alex, Info: Observation)"));

        runSuccessfully("--event", "setup", "--room", "6");
        String expanded = runSuccessfully();
        assertTrue(expanded.contains("Room 3: OCCUPIED (Patient: Alex, Info: Observation)"));
        assertTrue(expanded.contains("Room 6: AVAILABLE"));

        runSuccessfully("--event", "checkout", "--room", "3");
        assertTrue(runSuccessfully().contains("Room 3: AVAILABLE"));
    }

    @Test
    void maintenancePersistsAndBlocksCheckInUntilItEnds() throws Exception {
        runSuccessfully("--event", "setup", "--room", "1");
        runSuccessfully("--event", "beginmaintenance", "--room", "1", "--info", "Electrical",
                "--more", "Replace switch");

        String rejected = runSuccessfully("--event", "checkin", "--room", "1", "--info", "Alex");
        assertTrue(rejected.contains("Failure!"), rejected);
        assertTrue(runSuccessfully().contains(
                "Room 1: MAINTENANCE (Type: Electrical, Description: Replace switch)"));

        runSuccessfully("--event", "endmaintenance", "--room", "1");
        assertTrue(runSuccessfully().contains("Room 1: AVAILABLE"));
        runSuccessfully("--event", "checkin", "--room", "1", "--info", "Alex");
        assertTrue(runSuccessfully().contains("Room 1: OCCUPIED (Patient: Alex,"));
    }

    @Test
    void occupiedRoomRejectsAnotherPatientAndMaintenance() throws Exception {
        runSuccessfully("--event", "setup", "--room", "1");
        runSuccessfully("--event", "checkin", "--room", "1", "--info", "Alex",
                "--more", "Observation");

        String secondCheckIn = runSuccessfully("--event", "checkin", "--room", "1", "--info", "Sam");
        assertTrue(secondCheckIn.contains("Failure!"), secondCheckIn);
        String maintenance = runSuccessfully("--event", "beginmaintenance", "--room", "1");
        assertTrue(maintenance.contains("Failure!"), maintenance);
        assertTrue(runSuccessfully().contains("Room 1: OCCUPIED (Patient: Alex, Info: Observation)"));
    }

    @Test
    void invalidSavedStateIsPreservedWhenACommandFails() throws Exception {
        Path dataFile = workingDirectory.resolve("rooms.properties");
        String invalidData = "rooms=1\n1.status=OCCUPIED\n";
        Files.writeString(dataFile, invalidData);

        CliResult result = run("--event", "setup", "--room", "2");

        assertNotEquals(0, result.exitCode(), result.output());
        assertTrue(result.output().contains("Invalid room data"), result.output());
        assertEquals(invalidData, Files.readString(dataFile));
    }

    private String runSuccessfully(String... args) throws Exception {
        CliResult result = run(args);
        assertEquals(0, result.exitCode(), result.output());
        return result.output();
    }

    private CliResult run(String... args) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = String.join(File.pathSeparator, classLocation(Main.class),
                classLocation(CommandLine.class));
        List<String> command = new ArrayList<>(List.of(java, "-cp", classpath, Main.class.getName()));
        command.addAll(List.of(args));

        Path outputFile = workingDirectory.resolve("cli-output.log");
        Process process = new ProcessBuilder(command)
                .directory(workingDirectory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(outputFile.toFile())
                .start();
        try {
            assertTrue(process.waitFor(10, TimeUnit.SECONDS), "CLI command timed out: " + command);
            return new CliResult(process.exitValue(), Files.readString(outputFile));
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    private static String classLocation(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    private record CliResult(int exitCode, String output) {}
}
