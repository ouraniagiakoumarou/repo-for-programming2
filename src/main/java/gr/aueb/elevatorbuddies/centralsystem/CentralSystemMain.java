package gr.aueb.elevatorbuddies.centralsystem;
import gr.aueb.elevatorbuddies.elevatorcontrol.Elevator;
import java.util.Map;
import java.util.HashMap;


public class CentralSystemMain {
    public static void main(String[] args) {
        // 1. Set default values or read from arguments
        int numberOfElevators = 4;
        int totalFloors = 10;
        if (args.length > 0) {
            if (args.length !=2) {
                System.err.println("Error please provide exactly two arguments:" + "numberOfElevators and totalFloors");
                return;
            }
        
        
            try {
                numberOfElevators = Integer.parseInt(args[0]);
                totalFloors = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Error: Parameters must be integer numbers.");
                return;
            }
        }
        // 2. Validate bounds according to specifications
        if (numberOfElevators < 2 || numberOfElevators > 20) {
            System.err.println("Error: The number of elevators must be between 2 and 20.");
            return;
        }
        if (totalFloors < 3 || totalFloors > 200) {
            System.err.println("Error: The total number of floors must be between 3 and 200.");
            return;
        }
        System.out.println("Starting Central System with " + numberOfElevators + " elevators and " + totalFloors + "floors...");
        // 3. Initialize core Central System classes
        ElevatorRegistry registry = new ElevatorRegistry();
        ElevatorAssigner assigner = new ElevatorAssigner(registry, totalFloors);
        Map<String, String> elevatorBaseUrls = new HashMap<>();
        ElevatorClient client = new ElevatorClient(elevatorBaseUrls);
        RequestController controller = new RequestController(assigner, client, totalFloors);

        // 4. Start the REST server / request handling mechanism
        // controller.startServer();
        System.out.println("Central System started successfully and is awaiting requests.");
    }
}