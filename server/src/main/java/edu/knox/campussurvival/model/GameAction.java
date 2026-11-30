package edu.knox.campussurvival.model;

import java.util.List;

public record GameAction(
        String actionId,
        String displayName,
        String description,
        int baseMoneyChange,
        int baseGradesChange,
        int baseStressChange,
        List<String> allowedLocationIds
) {
}
