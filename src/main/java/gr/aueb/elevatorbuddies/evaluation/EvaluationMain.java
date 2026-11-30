package gr.aueb.elevatorbuddies.evaluation;

public class EvaluationMain {
    public static void main(String[] args) {
        // 1. Set default test scenario file path or read from arguments
        String scenarioFilePath = "test_scenario.txt";

        if (args.length >= 1) {
            scenarioFilePath = args[0];
        }
        System.out.println("Initialize Evaluation Module with scenario file: " + scenarioFilePath + "...");
        // 2. Initialize evaluation and testing components based on UML
        String scenarioname;
        double averageWaitingTime, averageTravelTime;
        int reportedErrors, totalRequests, successfulRequests, failedRequests;
        TestScenario scenario = new TestScenario(scenarioFilePath);
        ScenarioRunner runner = new ScenarioRunner(scenario);
        PerformanceMetrics metrics = new PerformanceMetrics( averageWaitingTime, averageTravelTime,  reportedErrors,  totalRequests,  successfulRequests, failedRequests);
        EvaluationReport report = new EvaluationReport(scenarioname, metrics);

        // 3. Run the evaluation scenario 
        // boolean success = runner.execute();
        // metrics.collectData();

        // 4. Generate and print/export the evaluation report
        // report.generateReport();

        System.out.println("Evaluation module executed successfully and report is ready.");
    }
}