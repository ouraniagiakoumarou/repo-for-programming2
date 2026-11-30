package gr.aueb.elevatorbuddies.evaluation;
public class PerformanceMetrics {
    private double averageWaitingTime;
    private double averageTravelTime;
    private int reportedErrors;
    private int totalRequests;
    private int successfulRequests;
    private int failedRequests;
    double waitingTime;
    double travelTime;
    double maxWaitingTime;
    double maxTravelTime;
    double minWaitingTime;
    double minTravelTime;
    public PerformanceMetrics() {
        this.averageWaitingTime = 0.0;
        this.averageTravelTime = 0.0;
        this.reportedErrors = 0;
        this.totalRequests = 0;
        this.successfulRequests = 0;
        this.failedRequests = 0;
        this.waitingTime = 0.0;
        this.travelTime = 0.0;
        this.maxWaitingTime = 0.0;
        this.maxTravelTime = 0.0;
        this.minWaitingTime = 0.0;
        this.minTravelTime = 0.0; 
    }
    public void recordCompletedRequest(double submissionTime, double pickupTime, double dropoffTime) {
        if (pickupTime < submissionTime || dropoffTime < pickupTime) {
            recordFailedRequest();
            recordError();
            return;
        } else {
            waitingTime = pickupTime - submissionTime;
            travelTime = dropoffTime - pickupTime;
            if (successfulRequests == 0) {
                minWaitingTime = waitingTime;
                minTravelTime = travelTime;
            } else {
                if (waitingTime < minWaitingTime) {
                    minWaitingTime = waitingTime;
                }
                if (travelTime < minTravelTime) {
                    minTravelTime = travelTime;
                }
            }
            successfulRequests++;
            totalRequests++;
            averageWaitingTime = ((averageWaitingTime * successfulRequests-1) + waitingTime) / (successfulRequests);
            averageTravelTime = ((averageTravelTime * successfulRequests-1) + travelTime) / (successfulRequests);
            if (waitingTime > maxWaitingTime) {
                maxWaitingTime = waitingTime;
            }
            if (travelTime > maxTravelTime) {
                maxTravelTime = travelTime;
            }
        }
    }
    public void recordFailedRequest() {
        failedRequests++;
        totalRequests++;
    }
    public void recordError() {
        reportedErrors++;
    }
    public PerformanceMetrics(double averageWaitingTime, double averageTravelTime, int reportedErrors, int totalRequests, int successfulRequests, int failedRequests) {
        this.averageWaitingTime = averageWaitingTime;
        this.averageTravelTime = averageTravelTime;
        this.reportedErrors = reportedErrors;
        this.totalRequests = totalRequests;
        this.successfulRequests = successfulRequests;
        this.failedRequests = failedRequests;
    }
    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }
    public double getAverageTravelTime() {
        return averageTravelTime;
    }
    public int getReportedErrors() {
        return reportedErrors;
    }
    public int getTotalRequests() {
        return totalRequests;
    }
    public double getSuccessPercentage() {
        if (totalRequests == 0) {
            return 0.0; // Avoid division by zero
        }
        return ((double) successfulRequests / totalRequests) * 100.0;
    }
    public int getSuccessfulRequests() {
        return successfulRequests;
    }
    public int getFailedRequests() {
        return failedRequests;
    }
    public double getMaxWaitingTime() {
        return maxWaitingTime;
    }
    public double getMaxTravelTime() {
        return maxTravelTime;
    }
    public double getWaitingTime() {
        return waitingTime;
    }
    public double getTravelTime() {
        return travelTime;
    }
    public double getMinWaitingTime() {
        if (successfulRequests == 0) {
            return 0.0; // No successful requests, return 0
        }
        return minWaitingTime; // Return the last recorded waiting time
    }
    public double getMinTravelTime() {
        if (successfulRequests == 0) {
            return 0.0; // No successful requests, return 0
        }
        return minTravelTime; // Return the last recorded travel time
    }
}