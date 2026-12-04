package storage;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;
import java.util.StringJoiner;
import java.util.function.Consumer;
import model.Room;
import model.RoomStatus;

/** Saves a snapshot of the rooms between CLI invocations. */
public class RoomFile {
    private final Path path;

    public RoomFile(Path path) {
        this.path = path.toAbsolutePath();
    }

    public RoomStorage load() throws IOException {
        Properties data = new Properties();
        try (var input = Files.newInputStream(path)) {
            data.load(input);
        } catch (NoSuchFileException missing) {
            return new RoomStorage();
        } catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid room data in " + path, invalid);
        }

        RoomStorage storage = new RoomStorage();
        try {
            String rooms = required(data, "rooms");
            if (!rooms.isEmpty()) {
                for (String number : rooms.split(",", -1)) {
                    int roomNumber = Integer.parseInt(number);
                    if (storage.hasRoom(roomNumber)) {
                        throw new IllegalArgumentException("Duplicate room " + number);
                    }
                    Room room = storage.addRoom(roomNumber);
                    switch (RoomStatus.valueOf(required(data, number + ".status"))) {
                        case AVAILABLE -> { }
                        case OCCUPIED -> room.assignPatient(
                                required(data, number + ".patient"), required(data, number + ".info"));
                        case MAINTENANCE -> room.assignMaintenance(
                                required(data, number + ".type"), required(data, number + ".description"));
                    }
                }
            }
        } catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid room data in " + path + ": " + invalid.getMessage(), invalid);
        }
        return storage;
    }

    public void update(Consumer<RoomStorage> command) throws IOException {
        // Lock a separate file because saving replaces the snapshot itself.
        Path lockPath = path.resolveSibling(path.getFileName() + ".lock");
        try (FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock lock = channel.lock()) {
            RoomStorage storage = load();
            Properties before = snapshot(storage);
            command.accept(storage);
            Properties after = snapshot(storage);
            if (!before.equals(after)) {
                save(after);
            }
        }
    }

    private void save(Properties data) throws IOException {
        Path temporary = Files.createTempFile(path.getParent(), ".rooms-", ".tmp");
        try {
            try (var output = Files.newOutputStream(temporary)) {
                data.store(output, "Hospital room state");
            }
            Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static Properties snapshot(RoomStorage storage) {
        Properties data = new Properties();
        StringJoiner rooms = new StringJoiner(",");
        for (Room room : storage.getAllRooms().values()) {
            String number = Integer.toString(room.getRoomNumber());
            rooms.add(number);
            data.setProperty(number + ".status", room.getStatus().name());
            switch (room.getStatus()) {
                case AVAILABLE -> { }
                case OCCUPIED -> {
                    data.setProperty(number + ".patient", room.getPatientName());
                    data.setProperty(number + ".info", room.getExtendedInfo());
                }
                case MAINTENANCE -> {
                    data.setProperty(number + ".type", room.getMaintenanceType());
                    data.setProperty(number + ".description", room.getMaintenanceDescription());
                }
            }
        }
        data.setProperty("rooms", rooms.toString());
        return data;
    }

    private static String required(Properties data, String key) {
        String value = data.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing property " + key);
        }
        return value;
    }
}
