package edu.knox.campussurvival.service;

import edu.knox.campussurvival.dto.ApiDtos.ActionResponse;
import edu.knox.campussurvival.dto.ApiDtos.EffectDto;
import edu.knox.campussurvival.dto.ApiDtos.EventDto;
import edu.knox.campussurvival.dto.ApiDtos.EventLogEntryDto;
import edu.knox.campussurvival.dto.ApiDtos.GameStateResponse;
import edu.knox.campussurvival.dto.ApiDtos.MoveResponse;
import edu.knox.campussurvival.dto.ApiDtos.SaveGameResponse;
import edu.knox.campussurvival.enums.Difficulty;
import edu.knox.campussurvival.enums.GameStatus;
import edu.knox.campussurvival.enums.ResultType;
import edu.knox.campussurvival.model.CampusEvent;
import edu.knox.campussurvival.model.CampusLocation;
import edu.knox.campussurvival.model.DailyGoal;
import edu.knox.campussurvival.model.EventLogEntry;
import edu.knox.campussurvival.model.GameAction;
import edu.knox.campussurvival.model.GameSession;
import edu.knox.campussurvival.model.InventoryItem;
import edu.knox.campussurvival.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class GameService {
    private static final int ACTIONS_PER_DAY = 3;

    private final GameRepository gameRepository;
    private final LocationService locationService;
    private final EventService eventService;
    private final SaveLoadService saveLoadService;
    private final LeaderboardService leaderboardService;
    private final InventoryService inventoryService;
    private final Random random = new Random();
    private final List<DailyGoal> dailyGoals = List.of(
            new DailyGoal("STUDY_LIBRARY", "Visit Seymour Library and study.", "SEYMOUR_LIBRARY", "STUDY", 0, 5, -3),
            new DailyGoal("GET_TUTORING", "Go to CTL and attend tutoring.", "CTL", "TUTORING", 0, 6, -2),
            new DailyGoal("ATTEND_CLASS", "Attend class in Old Main.", "OLD_MAIN", "ATTEND_CLASS", 0, 5, 0),
            new DailyGoal("WORK_SHIFT", "Complete a work shift at Alumni Hall.", "ALUMNI_HALL", "WORK_SHIFT", 8, 0, -2),
            new DailyGoal("WELLNESS", "Visit Health & Counseling for a stress check-in.", "HEALTH_COUNSELING", "STRESS_CHECK_IN", 0, 0, -8),
            new DailyGoal("CLEAR_HEAD", "Walk in Standish Park to clear your head.", "STANDISH_PARK", "WALK", 0, 2, -6)
    );

    public GameService(GameRepository gameRepository, LocationService locationService, EventService eventService,
                       SaveLoadService saveLoadService, LeaderboardService leaderboardService,
                       InventoryService inventoryService) {
        this.gameRepository = gameRepository;
        this.locationService = locationService;
        this.eventService = eventService;
        this.saveLoadService = saveLoadService;
        this.leaderboardService = leaderboardService;
        this.inventoryService = inventoryService;
    }

    public GameStateResponse startGame(String playerName, Difficulty difficulty) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name is required.");
        }
        Difficulty selectedDifficulty = difficulty == null ? Difficulty.NORMAL : difficulty;
        GameSession session = new GameSession();
        session.setPlayerName(playerName.trim());
        session.setDifficulty(selectedDifficulty);
        session.setDay(1);
        session.setActionsLeft(ACTIONS_PER_DAY);
        session.setCurrentLocationId("RESIDENCE_HALL");
        session.setGameStatus(GameStatus.IN_PROGRESS);
        session.setDailyGoalId(randomDailyGoal().goalId());
        session.setDailyGoalCompletedToday(false);
        setStartingStats(session);
        gameRepository.saveNew(session);
        return toGameStateResponse(session);
    }

    public MoveResponse move(Long gameId, String locationId) {
        GameSession session = requireActiveGame(gameId);
        CampusLocation location = locationService.requireLocation(locationId);
        session.setCurrentLocationId(location.locationId());
        gameRepository.save(session);
        return new MoveResponse(
                location.locationId(),
                location.displayName(),
                locationService.getActionDtosForLocation(location.locationId()),
                toGameStateResponse(session)
        );
    }

    public ActionResponse takeAction(Long gameId, String actionId) {
        GameSession session = requireActiveGame(gameId);
        if (session.getActionsLeft() <= 0) {
            throw new IllegalArgumentException("No actions left today. End the day to continue.");
        }
        if (!locationService.isActionAllowedAt(actionId, session.getCurrentLocationId())) {
            CampusLocation location = locationService.requireLocation(session.getCurrentLocationId());
            throw new IllegalArgumentException("Action " + actionId + " is not available at " + location.displayName() + ".");
        }

        GameAction action = locationService.requireAction(actionId);
        CampusLocation location = locationService.requireLocation(session.getCurrentLocationId());
        CampusEvent event = eventService.chooseEvent(session, actionId);

        int beforeMoney = session.getMoney();
        int beforeGrades = session.getGrades();
        int beforeStress = session.getStress();

        session.setMoney(session.getMoney() + action.baseMoneyChange() + event.moneyChange());
        session.setGrades(session.getGrades() + action.baseGradesChange() + event.gradesChange());
        session.setStress(session.getStress() + action.baseStressChange() + event.stressChange());

        DailyGoal activeGoal = currentDailyGoal(session);
        boolean dailyGoalCompleted = activeGoal.requiredLocationId().equals(session.getCurrentLocationId())
                && activeGoal.requiredActionId().equals(actionId);
        boolean firstDailyGoalCompletion = dailyGoalCompleted && !session.isDailyGoalCompletedToday();
        Optional<InventoryItem> awardedItem = Optional.empty();
        if (firstDailyGoalCompletion) {
            session.setMoney(session.getMoney() + activeGoal.rewardMoney());
            session.setGrades(session.getGrades() + activeGoal.rewardGrades());
            session.setStress(session.getStress() + activeGoal.rewardStress());
            awardedItem = inventoryService.awardForCompletedGoal(activeGoal, session);
            session.setDailyGoalCompletedToday(true);
        }
        String dailyGoalMessage = "";
        if (dailyGoalCompleted) {
            dailyGoalMessage = firstDailyGoalCompletion
                    ? "Daily goal completed: " + activeGoal.description()
                    : "Daily goal was already completed today.";
            if (awardedItem.isPresent()) {
                InventoryItem item = awardedItem.get();
                dailyGoalMessage += " Received " + item.name() + ".";
            }
        }

        boolean moneyLoss = session.getMoney() < 0;
        clampStats(session);
        session.setActionsLeft(session.getActionsLeft() - 1);
        if (moneyLoss || session.getGrades() < 50 || session.getStress() >= 100) {
            session.setGameStatus(GameStatus.ENDED);
            session.setResultType(ResultType.LOSS);
            leaderboardService.recordFinalResult(session);
        }

        String message = action.displayName() + ": " + event.message();
        if (!dailyGoalMessage.isBlank()) {
            message += " " + dailyGoalMessage;
        }
        session.getEventLog().add(new EventLogEntry(
                session.getDay(),
                location.locationId(),
                location.displayName(),
                action.actionId(),
                action.displayName(),
                event.eventId(),
                event.name(),
                message,
                beforeMoney,
                beforeGrades,
                beforeStress,
                session.getMoney(),
                session.getGrades(),
                session.getStress()
        ));
        if (session.getGameStatus() == GameStatus.IN_PROGRESS && session.getActionsLeft() == 0) {
            String endDayMessage = finishCurrentDay(session);
            message += " You used all " + ACTIONS_PER_DAY + " actions, so the day ended automatically.";
            if (!endDayMessage.isBlank()) {
                message += " " + endDayMessage;
            }
        }
        gameRepository.save(session);

        EffectDto baseEffect = new EffectDto(action.baseMoneyChange(), action.baseGradesChange(), action.baseStressChange());
        EventDto eventDto = new EventDto(event.eventId(), event.name(), event.type(), event.severity(), event.message(),
                new EffectDto(event.moneyChange(), event.gradesChange(), event.stressChange()));
        EffectDto totalEffect = new EffectDto(
                session.getMoney() - beforeMoney,
                session.getGrades() - beforeGrades,
                session.getStress() - beforeStress
        );
        return new ActionResponse(message, baseEffect, eventDto, totalEffect, dailyGoalCompleted, dailyGoalMessage,
                toGameStateResponse(session));
    }

    public GameStateResponse endDay(Long gameId) {
        GameSession session = requireGame(gameId);
        if (session.getGameStatus() == GameStatus.ENDED) {
            return toGameStateResponse(session);
        }
        finishCurrentDay(session);
        gameRepository.save(session);
        return toGameStateResponse(session);
    }

    public GameStateResponse getGameState(Long gameId) {
        return toGameStateResponse(requireGame(gameId));
    }

    public SaveGameResponse save(Long gameId) {
        GameSession session = requireGame(gameId);
        saveLoadService.save(session);
        return new SaveGameResponse(gameId, "Game " + gameId + " saved on the server.");
    }

    public GameStateResponse load(Long gameId) {
        GameSession session = saveLoadService.load(gameId);
        normalizeCollections(session);
        return toGameStateResponse(session);
    }

    private GameSession requireGame(Long gameId) {
        return gameRepository.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game not found."));
    }

    private GameSession requireActiveGame(Long gameId) {
        GameSession session = requireGame(gameId);
        if (session.getGameStatus() != GameStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("This game has already ended.");
        }
        return session;
    }

    private void setStartingStats(GameSession session) {
        switch (session.getDifficulty()) {
            case EASY -> {
                session.setMoney(60);
                session.setGrades(75);
                session.setStress(20);
            }
            case NORMAL -> {
                session.setMoney(50);
                session.setGrades(70);
                session.setStress(30);
            }
            case HARD -> {
                session.setMoney(40);
                session.setGrades(65);
                session.setStress(40);
            }
        }
    }

    private void clampStats(GameSession session) {
        session.setMoney(clamp(session.getMoney(), 0, 150));
        session.setGrades(clamp(session.getGrades(), 0, 100));
        session.setStress(clamp(session.getStress(), 0, 100));
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private ResultType evaluateFinalResult(GameSession session) {
        if (session.getGrades() >= 90 && session.getStress() <= 45 && session.getMoney() >= 50) {
            return ResultType.EXCELLENT_WIN;
        }
        if (session.getGrades() >= 75 && session.getStress() <= 70 && session.getMoney() >= 25) {
            return ResultType.WIN;
        }
        if (session.getGrades() >= 70 && session.getStress() <= 75 && session.getMoney() >= 20) {
            return ResultType.BALANCED_ENDING;
        }
        return ResultType.SURVIVED_BUT_FAILED;
    }

    private String finishCurrentDay(GameSession session) {
        StringBuilder message = new StringBuilder();
        String penaltyMessage = applyMissedDailyGoalPenalty(session);
        if (!penaltyMessage.isBlank()) {
            message.append(penaltyMessage);
        }
        if (session.getGameStatus() == GameStatus.ENDED) {
            return message.toString();
        }

        if (session.getDay() < 7) {
            session.setDay(session.getDay() + 1);
            session.setActionsLeft(ACTIONS_PER_DAY);
            session.setDailyGoalId(randomDailyGoal().goalId());
            session.setDailyGoalCompletedToday(false);
            appendSentence(message, "Day " + session.getDay() + " begins with a new daily goal.");
        } else {
            session.setGameStatus(GameStatus.ENDED);
            session.setResultType(evaluateFinalResult(session));
            leaderboardService.recordFinalResult(session);
            appendSentence(message, "The week is finished.");
        }
        return message.toString();
    }

    private String applyMissedDailyGoalPenalty(GameSession session) {
        if (session.isDailyGoalCompletedToday()) {
            return "";
        }

        DailyGoal missedGoal = currentDailyGoal(session);
        CampusLocation location = locationService.requireLocation(session.getCurrentLocationId());
        int beforeMoney = session.getMoney();
        int beforeGrades = session.getGrades();
        int beforeStress = session.getStress();

        session.setMoney(session.getMoney() - missedGoal.rewardMoney());
        session.setGrades(session.getGrades() - missedGoal.rewardGrades());
        session.setStress(session.getStress() - missedGoal.rewardStress());

        boolean moneyLoss = session.getMoney() < 0;
        clampStats(session);
        String message = "Missed daily goal: " + missedGoal.description() + " Penalty: Money "
                + signed(session.getMoney() - beforeMoney) + ", Grades " + signed(session.getGrades() - beforeGrades)
                + ", Stress " + signed(session.getStress() - beforeStress) + ".";
        session.getEventLog().add(new EventLogEntry(
                session.getDay(),
                location.locationId(),
                location.displayName(),
                "END_DAY",
                "End Day",
                "MISSED_DAILY_GOAL",
                "Missed Daily Goal",
                message,
                beforeMoney,
                beforeGrades,
                beforeStress,
                session.getMoney(),
                session.getGrades(),
                session.getStress()
        ));

        if (moneyLoss || session.getGrades() < 50 || session.getStress() >= 100) {
            session.setGameStatus(GameStatus.ENDED);
            session.setResultType(ResultType.LOSS);
            leaderboardService.recordFinalResult(session);
            return message + " The penalty ended the game.";
        }
        return message;
    }

    private void appendSentence(StringBuilder builder, String sentence) {
        if (!builder.isEmpty()) {
            builder.append(' ');
        }
        builder.append(sentence);
    }

    private String signed(int value) {
        return value >= 0 ? "+" + value : Integer.toString(value);
    }

    private DailyGoal currentDailyGoal(GameSession session) {
        return dailyGoals.stream()
                .filter(goal -> goal.goalId().equals(session.getDailyGoalId()))
                .findFirst()
                .orElse(dailyGoals.getFirst());
    }

    private DailyGoal randomDailyGoal() {
        return dailyGoals.get(random.nextInt(dailyGoals.size()));
    }

    private GameStateResponse toGameStateResponse(GameSession session) {
        normalizeCollections(session);
        CampusLocation location = locationService.requireLocation(session.getCurrentLocationId());
        List<EventLogEntryDto> recentEvents = session.getEventLog().stream()
                .skip(Math.max(0, session.getEventLog().size() - 8))
                .map(entry -> new EventLogEntryDto(
                        entry.getDay(),
                        entry.getLocationName(),
                        entry.getActionName(),
                        entry.getServerEventName(),
                        entry.getMessage(),
                        entry.getMoneyAfter() - entry.getMoneyBefore(),
                        entry.getGradesAfter() - entry.getGradesBefore(),
                        entry.getStressAfter() - entry.getStressBefore()
                ))
                .toList();

        return new GameStateResponse(
                session.getGameId(),
                session.getPlayerName(),
                session.getDay(),
                session.getActionsLeft(),
                session.getMoney(),
                session.getGrades(),
                session.getStress(),
                session.getCurrentLocationId(),
                location.displayName(),
                session.getDifficulty(),
                session.getGameStatus(),
                session.getResultType(),
                dailyGoalDescription(session),
                inventoryService.describeInventory(session.getInventoryItemIds()),
                recentEvents,
                locationService.getActionDtosForLocation(location.locationId())
        );
    }

    private String dailyGoalDescription(GameSession session) {
        String description = currentDailyGoal(session).description();
        if (session.isDailyGoalCompletedToday()) {
            return "Completed: " + description;
        }
        return description;
    }

    private void normalizeCollections(GameSession session) {
        if (session.getInventoryItemIds() == null) {
            session.setInventoryItemIds(new ArrayList<>());
        }
        if (session.getEventLog() == null) {
            session.setEventLog(new ArrayList<>());
        }
    }
}
