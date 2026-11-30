package edu.knox.campussurvival.model;

import edu.knox.campussurvival.enums.Difficulty;
import edu.knox.campussurvival.enums.GameStatus;
import edu.knox.campussurvival.enums.ResultType;

import java.util.ArrayList;
import java.util.List;

public class GameSession {
    private Long gameId;
    private String playerName;
    private Difficulty difficulty;
    private int day;
    private int actionsLeft;
    private int money;
    private int grades;
    private int stress;
    private String currentLocationId;
    private GameStatus gameStatus;
    private ResultType resultType;
    private String dailyGoalId;
    private boolean dailyGoalCompletedToday;
    private List<String> inventoryItemIds = new ArrayList<>();
    private List<EventLogEntry> eventLog = new ArrayList<>();
    private boolean lastEventWasMajorBad;

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getActionsLeft() {
        return actionsLeft;
    }

    public void setActionsLeft(int actionsLeft) {
        this.actionsLeft = actionsLeft;
    }

    public int getMoney() {
        return money;
    }

    public void setMoney(int money) {
        this.money = money;
    }

    public int getGrades() {
        return grades;
    }

    public void setGrades(int grades) {
        this.grades = grades;
    }

    public int getStress() {
        return stress;
    }

    public void setStress(int stress) {
        this.stress = stress;
    }

    public String getCurrentLocationId() {
        return currentLocationId;
    }

    public void setCurrentLocationId(String currentLocationId) {
        this.currentLocationId = currentLocationId;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    public ResultType getResultType() {
        return resultType;
    }

    public void setResultType(ResultType resultType) {
        this.resultType = resultType;
    }

    public String getDailyGoalId() {
        return dailyGoalId;
    }

    public void setDailyGoalId(String dailyGoalId) {
        this.dailyGoalId = dailyGoalId;
    }

    public boolean isDailyGoalCompletedToday() {
        return dailyGoalCompletedToday;
    }

    public void setDailyGoalCompletedToday(boolean dailyGoalCompletedToday) {
        this.dailyGoalCompletedToday = dailyGoalCompletedToday;
    }

    public List<String> getInventoryItemIds() {
        return inventoryItemIds;
    }

    public void setInventoryItemIds(List<String> inventoryItemIds) {
        this.inventoryItemIds = inventoryItemIds;
    }

    public List<EventLogEntry> getEventLog() {
        return eventLog;
    }

    public void setEventLog(List<EventLogEntry> eventLog) {
        this.eventLog = eventLog;
    }

    public boolean isLastEventWasMajorBad() {
        return lastEventWasMajorBad;
    }

    public void setLastEventWasMajorBad(boolean lastEventWasMajorBad) {
        this.lastEventWasMajorBad = lastEventWasMajorBad;
    }
}
