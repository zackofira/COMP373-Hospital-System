# COMP373-Hospital-System
Project 2 for COMP 373 with Dr. Laufer.

Event-driven CLI for managing hospital room occupancy and maintenance. Room state is saved to `rooms.properties` in the working directory.

## Build & Run

Package the executable JAR with Maven (Java 25):

```powershell
.\mvnw.cmd package
```

Run the CLI:

```powershell
java -jar target/hospital-event-manager-0.1.0.jar [OPTIONS]
```

## Command Line Options

| Option | Default | Description |
| --- | --- | --- |
| `--event=E` | `view` | Action to perform (see events below). |
| `--room=R` | `0` | Room count (for `setup`) or target room number. |
| `--info=I` | `John Doe` | Patient name (`checkin`) or maintenance type (`beginmaintenance`). |
| `--more=M` | `Is sick.` | Extended info/description (`checkin` or `beginmaintenance`). |
| `-h`, `--help` | — | Show help message and exit. |
| `-V`, `--version` | — | Print version information and exit. |

## Events (`--event`)

| Event | What it does |
| --- | --- |
| `setup` | Initializes rooms `1` through `--room`. |
| `view` | Prints all rooms and their current status. |
| `checkin` | Marks `--room` as occupied by patient `--info` with notes `--more`. |
| `checkout` | Clears patient occupancy from `--room`. |
| `beginmaintenance` | Marks `--room` as under maintenance (`--info` type, `--more` description). |
| `endmaintenance` | Clears maintenance status from `--room`. |
| `clear` | Unconditionally resets `--room` to available. |

## Examples

```powershell
# Initialize 5 rooms
java -jar target/hospital-event-manager-0.1.0.jar --event setup --room 5

# Check in a patient to room 1
java -jar target/hospital-event-manager-0.1.0.jar --event checkin --room 1 --info "Jane Doe" --more "Fever"

# Put room 2 into maintenance
java -jar target/hospital-event-manager-0.1.0.jar --event beginmaintenance --room 2 --info "HVAC" --more "Filter replacement"

# View all room statuses
java -jar target/hospital-event-manager-0.1.0.jar --event view

# Discharge patient from room 1 and finish maintenance on room 2
java -jar target/hospital-event-manager-0.1.0.jar --event checkout --room 1
java -jar target/hospital-event-manager-0.1.0.jar --event endmaintenance --room 2
```
