package gr.aueb.elevatorbuddies.evaluation;
import java.util.List;
//Εκτελεί ένα σενάριο δοκιμής (TestScenario), καταγράφει χρόνους κ σφάλματα
//Επιστρέφει συγκεντρωμένα τα αποτελέσματα σε αντικείμενο PerformanceMetrics
public class ScenarioRunner {
    private final String centralSystemUrl;
    public ScenarioRunner(String centralSystemUrl) {
        this.centralSystemUrl = centralSystemUrl;
    }
    public PerformanceMetrics runScenario(TestScenario scenario) {
        List<int[]> requests = scenario.getRequests(); //κάθε στοιχείο είναι [originFloor, destinationFloor]
        long delayMs = scenario.getDelayBetweenRequestsMs();
        int totalRequests = requests.size();
        int successfulRequests = 0;
        int failedRequests = 0;
        int reportedErrors = 0;
        double totalWaitingTime = 0.0;
        double totalTravelTime = 0.0;
        for (int[] req : requests) {
            int originFloor = req[0];
            int destinationFloor = req[1];
            try {
                //αίτημα μέσω REST
                double[] times = sendRequestToCentralSystem(originFloor, destinationFloor);
                if (times != null) {
                    successfulRequests++;
                    totalWaitingTime += times[0];
                    totalTravelTime += times[1];
                } else {
                    failedRequests++;
                }
                if (delayMs > 0) {
                    Thread.sleep(delayMs);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                reportedErrors++;
                break;
            } catch (Exception e) {
                reportedErrors++;
                failedRequests++;
            }
        }
     
    double avgWaiting = (successfulRequests > 0) ? (totalWaitingTime / successfulRequests) : 0.0;
    double avgTravel = (successfulRequests > 0) ? (totalTravelTime / successfulRequests) : 0.0;
    return new PerformanceMetrics(
        avgWaiting,
        avgTravel,
        reportedErrors,
        totalRequests,
        successfulRequests,
        failedRequests);
    }
    // σημείο σύνδεσης REST API
    private double[] sendRequestToCentralSystem(int originFloor, int destinationFloor) throws Exception {
        return new double[]{1.5, 3.0};
    }
}