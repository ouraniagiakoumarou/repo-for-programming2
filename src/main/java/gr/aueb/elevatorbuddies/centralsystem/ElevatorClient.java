package gr.aueb.elevatorbuddies.centralsystem;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;


public class ElevatorClient {
    private static final Duration DEFAULT_CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration DEFAULT_REQUEST_TIMEOUT = Duration.ofSeconds(5);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Map<String, String> elevatorBaseUrls;
    private final Duration requestTimeout;

    public ElevatorClient(Map<String, String> elevatorBaseUrls) {
        this(
            HttpClient.newBuilder()
                        .connectTimeout(DEFAULT_CONNECT_TIMEOUT)
                        .build(),
                new ObjectMapper(),
                elevatorBaseUrls,
                DEFAULT_REQUEST_TIMEOUT
        );
    }

    public ElevatorClient(
        HttpClient httpClient,
            ObjectMapper objectMapper,
            Map<String, String> elevatorBaseUrls,
            Duration requestTimeout
    ) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient is required");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is required");
        this.requestTimeout = Objects.requireNonNull(requestTimeout, "requestTimeout is required");
        this.elevatorBaseUrls = new ConcurrentHashMap<>();
        if (elevatorBaseUrls != null) {
            elevatorBaseUrls.forEach(this::registerElevator);
        }
    }

    public void registerElevator(String elevatorId, String baseUrl) {
        if (elevatorId == null || elevatorId.isBlank()) {
            throw new IllegalArgumentException("elevatorId must not be blank");
        }
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("baseUrl must not be blank");
        }
        elevatorBaseUrls.put(elevatorId.trim(), normalizeBaseUrl(baseUrl));
    }

    public void unregisterElevator(String elevatorId) {
        if (elevatorId != null) {
            elevatorBaseUrls.remove(elevatorId.trim());
        }
    }

    //sends endpoint POST command
    public CommandOutcome sendStopCommand(String elevatorId, int targetFloor) {
        String baseUrl;
        try {
            baseUrl = resolveBaseUrl(elevatorId);
        } catch (IllegalArgumentException ex) {
            return CommandOutcome.rejected(elevatorId, 0, ex.getMessage());
        }

        String encodedId = encodePathSegment(elevatorId.trim());
        URI uri = URI.create(baseUrl + "/api/elevator/" + encodedId + "/stop");

        try {
            String requestBody = objectMapper.writeValueAsString(
                    new StopCommandRequest(elevatorId.trim(), targetFloor)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(requestTimeout)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status >= 200 && status < 300) {
                return CommandOutcome.accepted(elevatorId.trim(), status, response.body());
            }

            String errorMsg = extractErrorMessage(response.body(), "HTTP " + status);
            return CommandOutcome.rejected(elevatorId.trim(), status, errorMsg);

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return CommandOutcome.communicationError(
                    elevatorId.trim(),
                    "Interrupted while sending stop command: " + ex.getMessage(),
                    ex
            );
        } catch (IOException ex) {
            return CommandOutcome.communicationError(
                    elevatorId.trim(),
                    "Communication error while sending stop command: " + ex.getMessage(),
                    ex
            );
        }
    }

    //gets elevator status from endpiint GET
    public StatusOutcome fetchElevatorStatus(String elevatorId) {
        String baseUrl;
        try {
            baseUrl = resolveBaseUrl(elevatorId);
        } catch (IllegalArgumentException ex) {
            return StatusOutcome.error(elevatorId, OutcomeType.INVALID_REQUEST, 0, ex.getMessage(), null);
        }

        String encodedId = encodePathSegment(elevatorId.trim());
        URI uri = URI.create(baseUrl + "/api/elevator/" + encodedId + "/status");

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(requestTimeout)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status < 200 || status >= 300) {
                String errorMsg = extractErrorMessage(response.body(), "HTTP " + status);
                return StatusOutcome.error(elevatorId.trim(), OutcomeType.REJECTED, status, errorMsg, null);
            }

            if (response.body() == null || response.body().isBlank()) {
                return StatusOutcome.error(
                        elevatorId.trim(),
                        OutcomeType.INVALID_RESPONSE,
                        status,
                        "Empty status response body",
                        null
                );
            }

            ElevatorStatusDTO dto = objectMapper.readValue(response.body(), ElevatorStatusDTO.class);
            return StatusOutcome.success(elevatorId.trim(), status, dto);

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return StatusOutcome.error(
                    elevatorId.trim(),
                    OutcomeType.COMMUNICATION_ERROR,
                    0,
                    "Interrupted while fetching status: " + ex.getMessage(),
                    ex
            );
        } catch (IOException ex) {
            OutcomeType type = (ex instanceof com.fasterxml.jackson.core.JsonProcessingException)
                    ? OutcomeType.INVALID_RESPONSE
                    : OutcomeType.COMMUNICATION_ERROR;
            return StatusOutcome.error(elevatorId.trim(), type, 0, ex.getMessage(), ex);
        }
    }

    private String resolveBaseUrl(String elevatorId) {
        if (elevatorId == null || elevatorId.isBlank()) {
            throw new IllegalArgumentException("elevatorId must not be blank");
        }
        String baseUrl = elevatorBaseUrls.get(elevatorId.trim());
        if (baseUrl == null) {
            throw new IllegalArgumentException("No endpoint registered for elevator '" + elevatorId.trim() + "'");
        }
        return baseUrl;
    }

    private static String normalizeBaseUrl(String baseUrl) {
        String trimmed = baseUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static String encodePathSegment(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private String extractErrorMessage(String body, String fallback) {
        if (body == null || body.isBlank()) {
            return fallback;
        }
        try {
            var tree = objectMapper.readTree(body);
            if (tree.hasNonNull("message")) {
                return tree.get("message").asText();
            }
            if (tree.hasNonNull("error")) {
                return tree.get("error").asText();
            }
        } catch (IOException ignored) {
            //if not JSON, return raw text or the fallback
        }
        return body.length() > 200 ? body.substring(0, 200) + "..." : body;
    }

    public enum OutcomeType {
        ACCEPTED,
        REJECTED,
        COMMUNICATION_ERROR,
        INVALID_RESPONSE,
        INVALID_REQUEST
    }

    public record StopCommandRequest(String elevatorId, int targetFloor) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ElevatorStatusDTO(
            String elevatorId,
            int currentFloor,
            String direction,
            String doorState,
            List<Integer> nextStops
    ) {
        public ElevatorStatusDTO {
            nextStops = (nextStops == null) ? Collections.emptyList() : List.copyOf(nextStops);
        }
    }

    public record CommandOutcome(
            OutcomeType type,
            String elevatorId,
            int httpStatus,
            String message,
            Throwable cause
    ) {
        public boolean isAccepted() {
            return type == OutcomeType.ACCEPTED;
        }

        public static CommandOutcome accepted(String elevatorId, int httpStatus, String message) {
            return new CommandOutcome(OutcomeType.ACCEPTED, elevatorId, httpStatus, message, null);
        }

        public static CommandOutcome rejected(String elevatorId, int httpStatus, String message) {
            return new CommandOutcome(OutcomeType.REJECTED, elevatorId, httpStatus, message, null);
        }

        public static CommandOutcome communicationError(String elevatorId, String message, Throwable cause) {
            return new CommandOutcome(OutcomeType.COMMUNICATION_ERROR, elevatorId, 0, message, cause);
        }
    }

    public record StatusOutcome(
            OutcomeType type,
            String elevatorId,
            int httpStatus,
            ElevatorStatusDTO status,
            String message,
            Throwable cause
    ) {
        public boolean isSuccess() {
            return type == OutcomeType.ACCEPTED && status != null;
        }

        public static StatusOutcome success(String elevatorId, int httpStatus, ElevatorStatusDTO status) {
            return new StatusOutcome(OutcomeType.ACCEPTED, elevatorId, httpStatus, status, "OK", null);
        }

        public static StatusOutcome error(
                String elevatorId,
                OutcomeType type,
                int httpStatus,
                String message,
                Throwable cause
        ) {
            return new StatusOutcome(type, elevatorId, httpStatus, null, message, cause);
        }
    }
}
