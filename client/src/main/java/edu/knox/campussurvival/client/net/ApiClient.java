package edu.knox.campussurvival.client.net;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.knox.campussurvival.client.model.ClientAction;
import edu.knox.campussurvival.client.model.ClientGameState;
import edu.knox.campussurvival.client.model.ClientLocation;
import edu.knox.campussurvival.client.model.LeaderboardEntry;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private static final String DEFAULT_BASE_URL = "http://localhost:8080/api";
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final String baseUrl;

    public ApiClient() {
        this(DEFAULT_BASE_URL);
    }

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public ClientGameState postStartGame(String playerName, String difficulty) throws IOException, InterruptedException {
        return post("/game/start", Map.of("playerName", playerName, "difficulty", difficulty), ClientGameState.class);
    }

    public MoveResponse postMove(long gameId, String locationId) throws IOException, InterruptedException {
        return post("/game/" + gameId + "/move", Map.of("locationId", locationId), MoveResponse.class);
    }

    public ActionResponse postAction(long gameId, String actionId) throws IOException, InterruptedException {
        return post("/game/" + gameId + "/action", Map.of("actionId", actionId), ActionResponse.class);
    }

    public ClientGameState postEndDay(long gameId) throws IOException, InterruptedException {
        return post("/game/" + gameId + "/end-day", Map.of(), ClientGameState.class);
    }

    public String postSave(long gameId) throws IOException, InterruptedException {
        JsonNode node = post("/game/" + gameId + "/save", Map.of(), JsonNode.class);
        return node.path("message").asText("Game saved.");
    }

    public ClientGameState getGameState(long gameId) throws IOException, InterruptedException {
        return get("/game/" + gameId, ClientGameState.class);
    }

    public ClientGameState getLoad(long gameId) throws IOException, InterruptedException {
        return get("/game/" + gameId + "/load", ClientGameState.class);
    }

    public List<ClientLocation> getLocations() throws IOException, InterruptedException {
        return get("/locations", new TypeReference<List<ClientLocation>>() {
        });
    }

    public List<LeaderboardEntry> getLeaderboard() throws IOException, InterruptedException {
        JsonNode node = get("/leaderboard", JsonNode.class);
        return objectMapper.convertValue(node.path("entries"), new TypeReference<List<LeaderboardEntry>>() {
        });
    }

    private <T> T get(String path, Class<T> responseType) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();
        return send(request, responseType);
    }

    private <T> T get(String path, TypeReference<T> responseType) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(8))
                .GET()
                .build();
        return send(request, responseType);
    }

    private <T> T post(String path, Object body, Class<T> responseType) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(8))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                .build();
        return send(request, responseType);
    }

    private <T> T send(HttpRequest request, Class<T> responseType) throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        checkResponse(response);
        return objectMapper.readValue(response.body(), responseType);
    }

    private <T> T send(HttpRequest request, TypeReference<T> responseType) throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        checkResponse(response);
        return objectMapper.readValue(response.body(), responseType);
    }

    private void checkResponse(HttpResponse<String> response) throws IOException {
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return;
        }
        JsonNode node = objectMapper.readTree(response.body());
        String message = node.path("error").asText("Server returned HTTP " + response.statusCode());
        throw new IOException(message);
    }

    public static class MoveResponse {
        public String locationId;
        public String locationName;
        public List<ClientAction> availableActions;
        public ClientGameState gameState;
    }

    public static class ActionResponse {
        public String message;
        public boolean dailyGoalCompleted;
        public String dailyGoalMessage;
        public ClientGameState gameState;
    }
}
