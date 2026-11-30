package gr.aueb.elevatorbuddies.centralsystem;

import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator.Direction;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator.ElevatorState;


import java.util.List;
import java.util.Objects;

public class ElevatorAssigner {

    private final ElevatorRegistry elevatorRegistry;
    private final int totalFloors;

    public ElevatorAssigner (ElevatorRegistry elevatorRegistry, int totalFloors) {
        this.elevatorRegistry = Objects.requireNonNull(elevatorRegistry, "elevatorRegistry must not be null");
        if (totalFloors <= 0) {
            throw new IllegalArgumentException("totalFloors must be positive");
        }
        this.totalFloors = totalFloors;
    }

    //return id of best elevator or null
    public String assignElevator(int origin, int destination) {
        // Ignore requests where the passenger is already at the destination floor
        if (origin == destination) {
            return null;
        }

        boolean goingUp = destination > origin;

        //fetch elevator status from registry
         List<Elevator> elevators = elevatorRegistry.getAllElevatorStatuses();
        if (elevators == null || elevators.isEmpty()) {
            return null;
        }

        Elevator bestElevator = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Elevator elevator : elevators) {
            //skip null entries and elevators that are out of service
            if (elevator == null || elevator.getState() == ElevatorState.OUT_OF_SERVICE) {
                continue;
            }

            //higher score = better match for the request
            double score = calculateScore(elevator, origin, goingUp);
            if (bestElevator == null || score > bestScore) {
                bestScore = score;
                bestElevator = elevator;
            }
        }

        //return null if no available elevator was found
        return bestElevator != null ? bestElevator.getId() : null;
    }

    //score based on distance and on where elevator is moving
    private double calculateScore(Elevator elevator, int origin, boolean goingUp) {
        int currentFloor = elevator.getCurrentFloor();
        Direction dir = elevator.getDirection();

        //penalize distance relative to building size
        int distance = Math.abs(currentFloor - origin);
        double penalty = (totalFloors > 0) ? (distance * 100.0) / totalFloors : distance * 10.0;
        double score = 1000.0 - penalty;

        //plus points for elevators already heading toward the origin floor in the passenger's direction
        if ((goingUp && dir == Direction.UP && currentFloor <= origin) ||
            (!goingUp && dir == Direction.DOWN && currentFloor >= origin)) {
            score += 50.0;
        }

        return score;
    }
}


