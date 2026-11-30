package gr.aueb.elevatorbuddies.centralsystem;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.io.OutputStream;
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
            server.createContext("/api/central/request", this:: handleElevatorRequest);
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
            String requestBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            //empty request
            if (requestBody.isBlank()) {
                sendResponse(exchange, 400, "{\" error\" : \"Empty request body.\"}");
                return;
            }
            //parse json request
            JsonObject jsonRequest = JsonParser.parseString(requestBody).getAsJsonObject();
            // check required fileds
            if (!jsonRequest.get("fromFloor").isJsonPrimitive()
            || !jsonRequest.get("fromFloor").getAsJsonPrimitive().isNumber()
            || !jsonRequest.get("toFloor").isJsonPrimitive()
            || !jsonRequest.get("toFloor").getAsJsonPrimitive().isNumber()) {
                sendResponse( exchange, 400, "{\" error\":\"Floor values must be numbers.\"}");
                return;
            }
            int fromFloor = jsonRequest.get("fromFloor").getAsInt();
            int toFloor = jsonRequest.get("toFloor").getAsInt();
            // validate floor range
            if (fromFloor < 1 || fromFloor > totalFloors 
                || toFloor < 1 || toFloor > totalFloors
            ) {
                sendResponse( exchange , 400 , "{\" error\":\"Invalid floor.\"}" );
                return;
            }
            if (fromFloor == toFloor) {
                sendResponse(
                    exchange, 400 , "{\" error\":\"Origin and destination cannot be the same.\"}" 
                );
                return;
            }
            System.out.println("Recieved elevator request: " + fromFloor + " -> " + toFloor);
            //assign elevator
            String elevatorId = assigner.assignElevator(fromFloor, toFloor);
            if (elevatorId == null || elevatorId.isBlank()) {
                sendResponse(exchange, 503, "{\" error\":\"No available elevator.\"}");
                return;
            }
            // successfull json
            JsonObject jsonResponse = new JsonObject();
            jsonResponse.addProperty("elevatorId", elevatorId);
            sendResponse(exchange, 200, jsonResponse.toString());

        } catch (JsonParseException | IllegalStateException | UnsupportedOperationException e) {
            sendResponse(exchange, 400, "{\" error\":\"Invalid JSON request.\"}");
        }
        

    }
    private void sendResponse( HttpExchange exchange, int statusCode, String responseBody) throws IOException {
        byte[] responseBytes= responseBody.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "Application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream outputStream= exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
    public void stopServer() {
        if (server != null) {
            server.stop(0);
            System.out.println("Central System Server stopped");
        }
    }
}