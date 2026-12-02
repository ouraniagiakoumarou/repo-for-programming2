package gr.aueb.elevatorbuddies.centralsystem;

import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator.Direction;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator.ElevatorState;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class ElevatorAssigner {
    private static final double BASE_SCORE = 1000.0;
    private static final double DISTANCE_PENALTY_WEIGHT = 100.0;
    private static final double SAME_DIRECTION_BONUS = 50.0;
    private static final double STOP_PENALTY_PER_STOP = 25.0;

    private final ElevatorRegistry elevatorRegistry;
    private final int totalFloors;

    public ElevatorAssigner(ElevatorRegistry elevatorRegistry, int totalFloors) {
        this.elevatorRegistry = Objects.requireNonNull(elevatorRegistry, "elevatorRegistry must not be null");
        if (totalFloors < 2) {
            throw new IllegalArgumentException("totalFloors must be at least 2");
        }
        this.totalFloors = totalFloors;
    }

    //return id of best elevator (or null if none available or request not valid)

    public String assignElevator(int orgin, int destination) {
      AssignmentResult result = evaluateAssignment(origin, destination);
        return result.status() == AssignmentStatus.ASSIGNED ? result.elevatorId() : null;  
    }

    public AssignmentResult evaluateAssignment(int origin, int destination) {
        if (origin == destination) {
            return AssignmentResult.invalidRequest("Origin and destination floors are the same.");
        }

        boolean goingUp = destination > origin;

        List<Elevator> elevators = elevatorRegistry.getAllElevatorStatuses();
        if (elevators == null || elevators.isEmpty()) {
            return AssignmentResult.noElevatorAvailable("No elevators registered.");
        }

        Elevator bestElevator = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (Elevator elevator : elevators) {
            if (elevator == null || elevator.getState() == ElevatorState.OUT_OF_SERVICE) {
                continue;
            }

            double score = calculateScore(elevator, origin, goingUp);
            if (bestElevator == null || isBetterCandidate(elevator, score, bestElevator, bestScore)) {
                bestScore = score;
                bestElevator = elevator;
            }
        }

        if (bestElevator == null) {
            return AssignmentResult.noElevatorAvailable("No available elevator found.");
        }

        return AssignmentResult.assigned(bestElevator.getId(), bestScore);
    }

    private double calculateScore(Elevator elevator, int origin, boolean goingUp) {
        int currentFloor = elevator.getCurrentFloor();
        Direction dir = elevator.getDirection();

        int distance = Math.abs(currentFloor - origin);
        double distancePenalty = (distance * DISTANCE_PENALTY_WEIGHT) / totalFloors;
        double score = BASE_SCORE - distancePenalty;

        //bonus points if elevator goes towrds orgin floor and same direction
        boolean headingTowardsOriginInSameDirection =
                (goingUp && dir == Direction.UP && currentFloor <= origin) ||
                (!goingUp && dir == Direction.DOWN && currentFloor >= origin);

        if (headingTowardsOriginInSameDirection) {
            score += SAME_DIRECTION_BONUS;
        }

        //penalty for planned stops
        int pendingStopsCount = getPendingStopsCount(elevator);
        score -= pendingStopsCount * STOP_PENALTY_PER_STOP;

        return score;
    }

    private int getPendingStopsCount(Elevator elevator) {
        try {
            var method = elevator.getClass().getMethod("getStops");
            Object result = method.invoke(elevator);
            if (result instanceof List<?> stops) {
                return stops.size();
            }
        } catch (ReflectiveOperationException ignored) {
            //if class Elevator hasnt got getStops(), program not affected
        }
        return 0;
    }

    private boolean isBetterCandidate(
            Elevator candidate,
            double candidateScore,
            Elevator currentBest,
            double currentBestScore
    ) {
        int cmp = Double.compare(candidateScore, currentBestScore);
        if (cmp != 0) {
            return cmp > 0;
        }

        //in case of same points: choose elevator that is not moving 
        boolean candidateIdle = isIdle(candidate);
        boolean bestIdle = isIdle(currentBest);
        if (candidateIdle != bestIdle) {
            return candidateIdle;
        }

        //final tie-breaker from elevator id
        String candId = Objects.toString(candidate.getId(), "");
        String bestId = Objects.toString(currentBest.getId(), "");
        return Comparator.<String>naturalOrder().compare(candId, bestId) < 0;
    }

    private boolean isIdle(Elevator elevator) {
        return elevator.getDirection() == Direction.NONE || elevator.getState() == ElevatorState.IDLE;
    }

    public enum AssignmentStatus {
        ASSIGNED,
        INVALID_REQUEST,
        NO_ELEVATOR_AVAILABLE
    }

    public record AssignmentResult(
            AssignmentStatus status,
            String elevatorId,
            double score,
            String message
    ) {
        public static AssignmentResult assigned(String elevatorId, double score) {
            return new AssignmentResult(AssignmentStatus.ASSIGNED, elevatorId, score, "Elevator assigned.");
        }

        public static AssignmentResult invalidRequest(String message) {
            return new AssignmentResult(AssignmentStatus.INVALID_REQUEST, null, 0.0, message);
        }

        public static AssignmentResult noElevatorAvailable(String message) {
            return new AssignmentResult(AssignmentStatus.NO_ELEVATOR_AVAILABLE, null, 0.0, message);
        }
    }
}