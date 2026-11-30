package edu.knox.campussurvival.model;

import edu.knox.campussurvival.enums.EventSeverity;
import edu.knox.campussurvival.enums.EventType;

import java.util.List;

public record CampusEvent(
        String eventId,
        String name,
        EventType type,
        EventSeverity severity,
        int moneyChange,
        int gradesChange,
        int stressChange,
        List<String> allowedLocationIds,
        List<String> allowedActionIds,
        String message
) {
}
