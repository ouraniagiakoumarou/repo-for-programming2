package gr.aueb.elevatorbuddies.elevatorcontrol;

public class ElevatorMain {
    public static void main(String[] args) {
        // 1. Set default values or read from command line arguments
        // Parameters: elevator ID (e.g., 1 to 4) and total floors (3 to 200)
        int elevatorId = 1;
        int totalFloors = 10;

        if (args.length >= 2) {
            try {
                elevatorId = Integer.parseInt(args[0]);
                totalFloors = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Error: Parameters must be integer numbers.");
                return;
            }
        }
        // 2. Validate bounds according to project specificatios
        // Building has 4 elevators (1 to 4) and 3 to 200 floors
        if (elevatorId < 1 || elevatorId > 20) {
            System.err.println("Error: Elevator ID must be between 1 and 20.");
            return;
        }
        if (totalFloors < 3 || totalFloors > 200) {
            System.err.println("Error: The total number of floors must be between 3 and 200.");
            return;
        }
        System.out.println("Starting Elevator #" + elevatorId + " in a building with " +totalFloors + " floors...");

        // 3. Initialize core Elevator Control components based on UML
        int minFloor = 0;
        int  maxFloor = totalFloors -1;
        int startFloor = minFloor;
        String Id = "A";
        long floorTravelTimes = 1000L;
        long  doorTimeMs = 2000L;
        Elevator elevator = new Elevator(Id, startFloor, minFloor, maxFloor);

// Create StopManager
StopManager stopManager = new StopManager(elevator, minFloor, maxFloor);

// Create Simulator
ElevatorSimulator simulator = new ElevatorSimulator(
        elevator,
        stopManager,
        floorTravelTimes,
        doorTimeMs
);

// Create Controller
ElevatorController control = new ElevatorController(
        elevator,
        stopManager,
        minFloor,
        maxFloor,
        simulator
);
        
      
        // 4. Start simulation / control loop 
        // simulator.start();

        System.out.println("Elevator #" + elevatorId + " initialized successfully and is ready.");
    }
    
}
