package edu.knox.campussurvival.client.model;

import java.util.ArrayList;
import java.util.List;

public class ClientGameState {
    public long gameId;
    public String playerName;
    public int day;
    public int actionsLeft;
    public int money;
    public int grades;
    public int stress;
    public String currentLocationId;
    public String currentLocationName;
    public String difficulty;
    public String gameStatus;
    public String resultType;
    public String dailyGoalDescription;
    public List<String> inventoryItems = new ArrayList<>();
    public List<ClientEventLogEntry> recentEventLog = new ArrayList<>();
    public List<ClientAction> availableActions = new ArrayList<>();
}
