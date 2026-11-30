package gr.aueb.elevatorbuddies.elevatorcontrol;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator.ElevatorState;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;


public class ElevatorController {

    private final Elevator elevator;
    private final StopManager stopManager;
    private final ElevatorSimulator simulator;
    private final int minFloor;
    private final int maxFloor;
    private final ObjectMapper objectMapper;
    private HttpServer server;
    

    public ElevatorController(Elevator elevator, StopManager stopManager, int minFloor, int maxFloor, ElevatorSimulator simulator) {
        if (elevator == null) {
            throw new IllegalArgumentException("elevator is missing");
        }
        if (stopManager == null) {
            throw new IllegalArgumentException("stopManager is missing");
        }
        if (minFloor >= maxFloor) {
            throw new IllegalArgumentException("Invalid floor limits");
        }

        this.elevator = elevator;
        this.stopManager = stopManager;
        this.simulator = simulator;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.objectMapper = new ObjectMapper();
    }

//...................................
    //commandfrom centralsystem, orgin and destination
    public CommandResult assignRoute(int originFloor, int destinationFloor) {
        if (elevator.getState() == ElevatorState.OUT_OF_SERVICE) {
            return CommandResult.error("The elevator " + elevator.getId() + " is out of service.");
        }

        if (!isValidFloor(originFloor)) {
            return CommandResult.error("Invalid origin floor. Valid range: " + minFloor + " to " + maxFloor + ".");
        }

        if (!isValidFloor(destinationFloor)) {
            return CommandResult.error("Invalid destination floor. Valid range: " + minFloor + " to " + maxFloor + ".");
        }

        if (originFloor == destinationFloor) {
            return CommandResult.error("The origin floor and destination floor are the same.");
        }

        boolean okPickup = stopManager.addStop(originFloor);
        boolean okDropoff = stopManager.addStop(destinationFloor);

        if (!okPickup && !okDropoff) {
            return CommandResult.error("Failed to add stops.");
        }

        return CommandResult.ok(
                elevator.getId(),
                "The command was accepted for the elevator " + elevator.getId()
        );
    }

    public String getStatusSummary() {
        List<Integer> stops = stopManager.getStops();
        return "Elevator " + elevator.getId()
                + "floor: " + elevator.getCurrentFloor()
                + "direction: " + elevator.getDirection()
                + "status: " + elevator.getState()
                + "stops: " + stops;
    }

    public boolean isValidFloor(int floor) {
        return floor >= minFloor && floor <= maxFloor;
    }


    //temp result until json with centralsystem
     public record CommandResult(boolean accepted, String elevatorId, String message) {
        public static CommandResult ok(String elevatorId, String message) {
            return new CommandResult(true, elevatorId, message);
        }

        public static CommandResult error(String message) {
            return new CommandResult(false, null, message);
        }
    }

    //temp interface for stopmanager
     public interface StopManager {
        boolean addStop(int floor);
        List<Integer> getStops();
        boolean hasPendingStops();
        Integer getNextStop();
        void completeStop(int floor);
    }
}

