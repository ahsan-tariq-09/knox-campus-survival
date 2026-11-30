package edu.knox.campussurvival.model;

public record DailyGoal(
        String goalId,
        String description,
        String requiredLocationId,
        String requiredActionId,
        int rewardMoney,
        int rewardGrades,
        int rewardStress
) {
}
