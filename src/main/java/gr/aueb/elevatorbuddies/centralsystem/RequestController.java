package gr.aueb.elevatorbuddies.centralsystem;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
public class RequestController {
    private ElevatorAssigner assigner;
    private ElevatorClient client;
    private int  totalFloors;
    private HttpServer server;
    public RequestController(
        ElevatorAssigner assigner,
        ElevatorClient client,
        int totalFloors) {
            if (assigner == null || client == null) {
                throw new IllegalArgumentException("Assigner and client cannot be null");
            }
            if (totalFloors < 3){
                throw new IllegalArgumentException("Total floors must be at least 3");
            }
            this.assigner = assigner;
            this.client = client;
            this.totalFloors = totalFloors;
        }
        // ai generated method start server
    public void startServer() {
        try {
            server = HttpServer.create(new InetSocketAddress(8080),0);
            server.createContext("/api/central/request", this: : handleElevatorRequest);
            server.setExecutor(null);
            server.start();
            System.out.println("Central System server started on port 8080");
        } catch (IOException e) {
            System.out.println("Error: Could not start Central System server.");
            e.printStackTrace();
        }
    }
    //ai generated method
    private void handleElevatorRequest(HttpExchange exchange)
    throws IOException {
        //accept only post requests
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendResponse( exchange, 405, "{\"error\":\"Method not allowed.\"}");
            return;
        }
        try {
            //read json
            InputStream inputStream = exchange.getRequestBody();
            String requestBody = new String(inputStream.readAllBytes(), StandardCharSets.UTF_8);
            //empty request
            if (requestBody.isBlank()) {
                sendResponse(exchange, 400, "{\" error\" : \"Empty request body.\"}");
                return;
            }
            //parse
        }

    }
}