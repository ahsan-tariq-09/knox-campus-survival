package edu.knox.campussurvival.service;

import edu.knox.campussurvival.model.DailyGoal;
import edu.knox.campussurvival.model.GameSession;
import edu.knox.campussurvival.model.InventoryItem;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class InventoryService {
    private final Map<String, InventoryItem> items = new LinkedHashMap<>();
    private final Map<String, String> dailyGoalRewards = new LinkedHashMap<>();

    public InventoryService() {
        seedItems();
        seedDailyGoalRewards();
    }

    public Optional<InventoryItem> awardForCompletedGoal(DailyGoal goal, GameSession session) {
        String itemId = dailyGoalRewards.get(goal.goalId());
        if (itemId == null || session.getInventoryItemIds().contains(itemId)) {
            return Optional.empty();
        }
        InventoryItem item = requireItem(itemId);
        session.getInventoryItemIds().add(item.itemId());
        session.setMoney(session.getMoney() + item.moneyEffect());
        session.setGrades(session.getGrades() + item.gradesEffect());
        session.setStress(session.getStress() + item.stressEffect());
        return Optional.of(item);
    }

    public List<String> describeInventory(List<String> itemIds) {
        return itemIds.stream()
                .map(this::requireItem)
                .map(item -> item.name() + " - " + item.description())
                .toList();
    }

    private InventoryItem requireItem(String itemId) {
        InventoryItem item = items.get(itemId);
        if (item == null) {
            throw new IllegalArgumentException("Inventory item " + itemId + " does not exist.");
        }
        return item;
    }

    private void seedItems() {
        addItem("STUDY_GUIDE", "Study Guide", "A compact review sheet from the library.", 0, 4, -1, false);
        addItem("TUTORING_NOTES", "Tutoring Notes", "Worked examples from a CTL session.", 0, 5, -1, false);
        addItem("CLASS_NOTES", "Class Notes", "Clean notes from Old Main lecture.", 0, 4, 0, false);
        addItem("PAYCHECK", "Campus Paycheck", "Extra money from finishing a work shift.", 12, 0, 1, false);
        addItem("WELLNESS_PLAN", "Wellness Plan", "A simple stress-management plan.", 0, 0, -7, false);
        addItem("PARK_RESET", "Park Reset", "A calmer mindset after time outside.", 0, 1, -5, false);
    }

    private void seedDailyGoalRewards() {
        dailyGoalRewards.put("STUDY_LIBRARY", "STUDY_GUIDE");
        dailyGoalRewards.put("GET_TUTORING", "TUTORING_NOTES");
        dailyGoalRewards.put("ATTEND_CLASS", "CLASS_NOTES");
        dailyGoalRewards.put("WORK_SHIFT", "PAYCHECK");
        dailyGoalRewards.put("WELLNESS", "WELLNESS_PLAN");
        dailyGoalRewards.put("CLEAR_HEAD", "PARK_RESET");
    }

    private void addItem(String id, String name, String description, int money, int grades, int stress,
                         boolean consumable) {
        items.put(id, new InventoryItem(id, name, description, money, grades, stress, consumable));
    }
}
