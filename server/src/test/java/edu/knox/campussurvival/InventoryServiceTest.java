package edu.knox.campussurvival;

import edu.knox.campussurvival.model.DailyGoal;
import edu.knox.campussurvival.model.GameSession;
import edu.knox.campussurvival.model.InventoryItem;
import edu.knox.campussurvival.service.InventoryService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class InventoryServiceTest {
    private final InventoryService inventoryService = new InventoryService();

    @Test
    void completedDailyGoalAwardsItemAndAppliesEffectOnce() {
        GameSession session = new GameSession();
        session.setMoney(50);
        session.setGrades(70);
        session.setStress(30);
        DailyGoal goal = new DailyGoal("STUDY_LIBRARY", "Visit Seymour Library and study.",
                "SEYMOUR_LIBRARY", "STUDY", 0, 5, -3);

        Optional<InventoryItem> firstAward = inventoryService.awardForCompletedGoal(goal, session);
        Optional<InventoryItem> duplicateAward = inventoryService.awardForCompletedGoal(goal, session);

        assertThat(firstAward).isPresent();
        assertThat(firstAward.get().itemId()).isEqualTo("STUDY_GUIDE");
        assertThat(duplicateAward).isEmpty();
        assertThat(session.getInventoryItemIds()).containsExactly("STUDY_GUIDE");
        assertThat(session.getMoney()).isEqualTo(50);
        assertThat(session.getGrades()).isEqualTo(74);
        assertThat(session.getStress()).isEqualTo(29);
    }

    @Test
    void describesInventoryForClientDisplay() {
        assertThat(inventoryService.describeInventory(java.util.List.of("WELLNESS_PLAN")))
                .containsExactly("Wellness Plan - A simple stress-management plan.");
    }
}
