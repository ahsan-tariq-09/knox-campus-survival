package edu.knox.campussurvival.model;

public record InventoryItem(
        String itemId,
        String name,
        String description,
        int moneyEffect,
        int gradesEffect,
        int stressEffect,
        boolean consumable
) {
}
