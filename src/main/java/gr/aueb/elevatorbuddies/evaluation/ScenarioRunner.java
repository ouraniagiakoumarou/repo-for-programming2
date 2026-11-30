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
        //ανάκτηση λίστας αιτημάτων
        List<int[]> requests = scenario.getRequests(); //κάθε στοιχείο είναι [originFloor, destinationFloor]
        long delayMs = scenario.getDelayBetweenRequestsMs();
        
        //αρχικοποίηση μετρητών και αθροιστών για την καταγραφή τησ απόδοσης
        int totalRequests = requests.size();
        int successfulRequests = 0;
        int failedRequests = 0;
        int reportedErrors = 0;
        double totalWaitingTime = 0.0;
        double totalTravelTime = 0.0;
        
        //διαδοχική επεξεργασία και αποστολή κάθε αιτήματος του σεναρίου
        for (int[] req : requests) {
            int originFloor = req[0];
            int destinationFloor = req[1];
            try {
                //αίτημα μέσω REST
                double[] times = sendRequestToCentralSystem(originFloor, destinationFloor);
                //αν το αίτημα εξυπηρετηθεί επιτυχώς, καταγράφονται οι χρόνοι αναμονής και διαδρομής
                if (times != null) {
                    successfulRequests++;
                    totalWaitingTime += times[0];
                    totalTravelTime += times[1];
                } else {
                    //η απάντηση έδειξε αδυναμία εξυπηρέτησης ή απόρριψη αιτήματος
                    failedRequests++;
                }
                //προσομοίωση χρονικού διαστήματος μεταξύ διαδοχικών κλήσεων χρηστών
                if (delayMs > 0) {
                    Thread.sleep(delayMs);
                }
            } catch (InterruptedException e) {
                //επαναφορά του interrupt flag του νήματος και ασφαλής διακοπή του σεναρίου
                Thread.currentThread().interrupt();
                reportedErrors++;
                break;
            } catch (Exception e) {
                //καταγραφή σφαλμάτων επικοινωνίας
                reportedErrors++;
                failedRequests++;
            }
        }
     
    //υπολογισμός μέσων όρων
    double avgWaiting = (successfulRequests > 0) ? (totalWaitingTime / successfulRequests) : 0.0;
    double avgTravel = (successfulRequests > 0) ? (totalTravelTime / successfulRequests) : 0.0;
    //δημιουργία και επιστροφή του τελικού αντικειμένου μετρικών για την EvaluationReport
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