package edu.knox.campussurvival.client.controller;

import edu.knox.campussurvival.client.model.ClientGameState;
import edu.knox.campussurvival.client.model.ClientLocation;
import edu.knox.campussurvival.client.model.LeaderboardEntry;
import edu.knox.campussurvival.client.net.ApiClient;
import edu.knox.campussurvival.client.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class GameClientController {
    private final MainFrame frame;
    private final ApiClient apiClient;
    private ClientGameState currentState;

    public GameClientController(MainFrame frame, ApiClient apiClient) {
        this.frame = frame;
        this.apiClient = apiClient;
    }

    public void loadLocations() {
        runAsync(() -> {
            List<ClientLocation> locations = apiClient.getLocations();
            SwingUtilities.invokeLater(() -> frame.showLocations(locations));
        });
    }

    public void startGame(String playerName, String difficulty) {
        runAsync(() -> {
            ClientGameState state = apiClient.postStartGame(playerName, difficulty);
            SwingUtilities.invokeLater(() -> applyState(state, startInstructions()));
        });
    }

    public void move(String locationId) {
        if (!hasGame()) {
            return;
        }
        runAsync(() -> {
            ApiClient.MoveResponse response = apiClient.postMove(currentState.gameId, locationId);
            if ((response.gameState.availableActions == null || response.gameState.availableActions.isEmpty())
                    && response.availableActions != null) {
                response.gameState.availableActions = new ArrayList<>(response.availableActions);
            }
            SwingUtilities.invokeLater(() -> applyState(response.gameState, "Moved to " + response.locationName + "."));
        });
    }

    public void takeAction(String actionId) {
        if (!hasGame()) {
            return;
        }
        runAsync(() -> {
            ApiClient.ActionResponse response = apiClient.postAction(currentState.gameId, actionId);
            SwingUtilities.invokeLater(() -> {
                applyState(response.gameState, response.message);
            });
        });
    }

    public void endDay() {
        if (!hasGame()) {
            return;
        }
        runAsync(() -> {
            ClientGameState state = apiClient.postEndDay(currentState.gameId);
            SwingUtilities.invokeLater(() -> applyState(state, "Advanced day."));
        });
    }

    public void refresh() {
        if (!hasGame()) {
            return;
        }
        runAsync(() -> {
            ClientGameState state = apiClient.getGameState(currentState.gameId);
            SwingUtilities.invokeLater(() -> applyState(state, "Stats refreshed."));
        });
    }

    public void save() {
        if (!hasGame()) {
            return;
        }
        runAsync(() -> {
            String message = apiClient.postSave(currentState.gameId);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, message));
        });
    }

    public void load(long gameId) {
        runAsync(() -> {
            ClientGameState state = apiClient.getLoad(gameId);
            SwingUtilities.invokeLater(() -> applyState(state, "Loaded game " + gameId + "."));
        });
    }

    public void showLeaderboard() {
        runAsync(() -> {
            List<LeaderboardEntry> entries = apiClient.getLeaderboard();
            SwingUtilities.invokeLater(() -> frame.showLeaderboard(entries));
        });
    }

    private boolean hasGame() {
        if (currentState == null) {
            JOptionPane.showMessageDialog(frame, "Start or load a game first.");
            return false;
        }
        return true;
    }

    private void applyState(ClientGameState state, String message) {
        currentState = state;
        frame.showState(state, message);
        if ("ENDED".equals(state.gameStatus)) {
            frame.showEndScreen(state);
        }
    }

    private String startInstructions() {
        return "Game started." + System.lineSeparator()
                + "Instructions: click a map marker to move, then choose one of the available actions."
                + System.lineSeparator()
                + "Each day allows 3 actions. You may press End Day early, and the day ends automatically after the third action."
                + System.lineSeparator()
                + "Complete the daily goal before the day ends to avoid the missed-goal penalty.";
    }

    private void runAsync(ThrowingRunnable runnable) {
        frame.setBusy(true);
        CompletableFuture.runAsync(() -> {
            try {
                runnable.run();
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(frame, ex.getMessage(), "Knox Campus Survival", JOptionPane.ERROR_MESSAGE));
            } finally {
                SwingUtilities.invokeLater(() -> frame.setBusy(false));
            }
        });
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
