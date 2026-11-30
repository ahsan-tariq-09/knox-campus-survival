package edu.knox.campussurvival.model;

import java.util.List;

public record CampusLocation(
        String locationId,
        String displayName,
        int mapX,
        int mapY,
        int markerWidth,
        int markerHeight,
        List<String> availableActionIds,
        List<String> possibleEventIds
) {
}
