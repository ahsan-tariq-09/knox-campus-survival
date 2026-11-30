package edu.knox.campussurvival.dto;

import edu.knox.campussurvival.enums.Difficulty;
import edu.knox.campussurvival.enums.EventSeverity;
import edu.knox.campussurvival.enums.EventType;
import edu.knox.campussurvival.enums.GameStatus;
import edu.knox.campussurvival.enums.ResultType;

import java.util.List;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record StartGameRequest(String playerName, Difficulty difficulty) {
    }

    public record MoveRequest(String locationId) {
    }

    public record ActionRequest(String actionId) {
    }

    public record SaveGameRequest(String note) {
    }

    public record EffectDto(int moneyChange, int gradesChange, int stressChange) {
    }

    public record EventDto(
            String eventId,
            String name,
            EventType type,
            EventSeverity severity,
            String message,
            EffectDto effect
    ) {
    }

    public record ActionDto(String actionId, String displayName, String description) {
    }

    public record LocationDto(
            String locationId,
            String displayName,
            int mapX,
            int mapY,
            int markerWidth,
            int markerHeight,
            List<ActionDto> availableActions
    ) {
    }

    public record EventLogEntryDto(
            int day,
            String locationName,
            String actionName,
            String serverEventName,
            String message,
            int moneyChange,
            int gradesChange,
            int stressChange
    ) {
    }

    public record GameStateResponse(
            Long gameId,
            String playerName,
            int day,
            int actionsLeft,
            int money,
            int grades,
            int stress,
            String currentLocationId,
            String currentLocationName,
            Difficulty difficulty,
            GameStatus gameStatus,
            ResultType resultType,
            String dailyGoalDescription,
            List<String> inventoryItems,
            List<EventLogEntryDto> recentEventLog,
            List<ActionDto> availableActions
    ) {
    }

    public record MoveResponse(
            String locationId,
            String locationName,
            List<ActionDto> availableActions,
            GameStateResponse gameState
    ) {
    }

    public record ActionResponse(
            String message,
            EffectDto baseEffect,
            EventDto serverEvent,
            EffectDto totalEffect,
            boolean dailyGoalCompleted,
            String dailyGoalMessage,
            GameStateResponse gameState
    ) {
    }

    public record SaveGameResponse(Long gameId, String message) {
    }

    public record LeaderboardEntryDto(
            String playerName,
            int finalScore,
            ResultType resultType,
            Difficulty difficulty,
            int finalMoney,
            int finalGrades,
            int finalStress,
            String completedAt
    ) {
    }

    public record LeaderboardResponse(List<LeaderboardEntryDto> entries) {
    }
}
