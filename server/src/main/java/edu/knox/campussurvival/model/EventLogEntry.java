package edu.knox.campussurvival.model;

public class EventLogEntry {
    private int day;
    private String locationId;
    private String locationName;
    private String actionId;
    private String actionName;
    private String eventId;
    private String serverEventName;
    private String message;
    private int moneyBefore;
    private int gradesBefore;
    private int stressBefore;
    private int moneyAfter;
    private int gradesAfter;
    private int stressAfter;

    public EventLogEntry() {
    }

    public EventLogEntry(int day, String locationId, String locationName, String actionId, String actionName,
                         String eventId, String serverEventName, String message, int moneyBefore, int gradesBefore,
                         int stressBefore, int moneyAfter, int gradesAfter, int stressAfter) {
        this.day = day;
        this.locationId = locationId;
        this.locationName = locationName;
        this.actionId = actionId;
        this.actionName = actionName;
        this.eventId = eventId;
        this.serverEventName = serverEventName;
        this.message = message;
        this.moneyBefore = moneyBefore;
        this.gradesBefore = gradesBefore;
        this.stressBefore = stressBefore;
        this.moneyAfter = moneyAfter;
        this.gradesAfter = gradesAfter;
        this.stressAfter = stressAfter;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public String getActionName() {
        return actionName;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getServerEventName() {
        return serverEventName;
    }

    public void setServerEventName(String serverEventName) {
        this.serverEventName = serverEventName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getMoneyBefore() {
        return moneyBefore;
    }

    public void setMoneyBefore(int moneyBefore) {
        this.moneyBefore = moneyBefore;
    }

    public int getGradesBefore() {
        return gradesBefore;
    }

    public void setGradesBefore(int gradesBefore) {
        this.gradesBefore = gradesBefore;
    }

    public int getStressBefore() {
        return stressBefore;
    }

    public void setStressBefore(int stressBefore) {
        this.stressBefore = stressBefore;
    }

    public int getMoneyAfter() {
        return moneyAfter;
    }

    public void setMoneyAfter(int moneyAfter) {
        this.moneyAfter = moneyAfter;
    }

    public int getGradesAfter() {
        return gradesAfter;
    }

    public void setGradesAfter(int gradesAfter) {
        this.gradesAfter = gradesAfter;
    }

    public int getStressAfter() {
        return stressAfter;
    }

    public void setStressAfter(int stressAfter) {
        this.stressAfter = stressAfter;
    }
}
