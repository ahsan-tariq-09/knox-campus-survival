package edu.knox.campussurvival.service;

import edu.knox.campussurvival.enums.Difficulty;
import edu.knox.campussurvival.enums.EventSeverity;
import edu.knox.campussurvival.enums.EventType;
import edu.knox.campussurvival.model.CampusEvent;
import edu.knox.campussurvival.model.GameSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class EventService {
    private final Random random = new Random();
    private final List<CampusEvent> events = new ArrayList<>();

    public EventService() {
        seedEvents();
    }

    public CampusEvent chooseEvent(GameSession session, String actionId) {
        EventType desiredType = chooseType(session.getDifficulty());
        List<CampusEvent> candidates = events.stream()
                .filter(event -> event.type() == desiredType)
                .filter(event -> event.allowedLocationIds().contains(session.getCurrentLocationId()))
                .filter(event -> event.allowedActionIds().isEmpty() || event.allowedActionIds().contains(actionId))
                .filter(event -> !(session.isLastEventWasMajorBad()
                        && event.type() == EventType.BAD
                        && event.severity() == EventSeverity.MAJOR))
                .toList();

        if (candidates.isEmpty()) {
            candidates = events.stream()
                    .filter(event -> event.type() == EventType.NEUTRAL)
                    .filter(event -> event.allowedLocationIds().contains(session.getCurrentLocationId()))
                    .toList();
        }

        if (candidates.isEmpty()) {
            candidates = events.stream().filter(event -> event.eventId().equals("NORMAL_DAY")).toList();
        }

        CampusEvent selected = candidates.get(random.nextInt(candidates.size()));
        session.setLastEventWasMajorBad(selected.type() == EventType.BAD && selected.severity() == EventSeverity.MAJOR);
        return selected;
    }

    private EventType chooseType(Difficulty difficulty) {
        int roll = random.nextInt(100);
        return switch (difficulty) {
            case EASY -> roll < 35 ? EventType.GOOD : roll < 55 ? EventType.BAD : EventType.NEUTRAL;
            case NORMAL -> roll < 25 ? EventType.GOOD : roll < 60 ? EventType.BAD : EventType.NEUTRAL;
            case HARD -> roll < 15 ? EventType.GOOD : roll < 60 ? EventType.BAD : EventType.NEUTRAL;
        };
    }

    private void seedEvents() {
        add("NORMAL_DAY", "Normal Day", EventType.NEUTRAL, EventSeverity.MINOR, 0, 0, 0,
                List.of("RESIDENCE_HALL", "SEYMOUR_LIBRARY", "SEYMOUR_UNION", "CTL", "UMBECK", "OLD_MAIN",
                        "ALUMNI_HALL", "HEALTH_COUNSELING", "FITNESS_CENTER", "STANDISH_PARK"),
                List.of(), "The day stays steady. Nothing unexpected changes your stats.");
        add("QUIET_LIBRARY_SPOT", "Quiet Library Spot", EventType.GOOD, EventSeverity.MINOR, 0, 5, -5,
                List.of("SEYMOUR_LIBRARY"), List.of("STUDY", "RESEARCH_PAPER"),
                "A quiet spot in the library helped you focus.");
        add("FOUND_STUDY_GROUP", "Found Study Group", EventType.GOOD, EventSeverity.NORMAL, 0, 7, -3,
                List.of("CTL", "UMBECK", "OLD_MAIN"), List.of("TUTORING", "CS_LAB", "ATTEND_CLASS"),
                "A helpful study group made the material easier.");
        add("FREE_SNACKS", "Free Snacks", EventType.GOOD, EventSeverity.MINOR, 5, 0, -4,
                List.of("SEYMOUR_UNION", "ALUMNI_HALL"), List.of("CAMPUS_EVENT", "CAREER_APPOINTMENT"),
                "A campus event had free snacks and lifted your mood.");
        add("CLEAR_WEATHER", "Clear Weather", EventType.GOOD, EventSeverity.MINOR, 0, 0, -6,
                List.of("FITNESS_CENTER", "STANDISH_PARK"), List.of("EXERCISE", "WALK", "CLEAR_HEAD"),
                "Good weather made the break more refreshing.");
        add("PRINTER_JAM", "Printer Jam", EventType.BAD, EventSeverity.NORMAL, -4, -2, 8,
                List.of("SEYMOUR_LIBRARY", "CTL"), List.of("RESEARCH_PAPER", "REVIEW_HOMEWORK"),
                "A printer jam delayed your work and raised your stress.");
        add("BUGGY_STARTER_CODE", "Buggy Starter Code", EventType.BAD, EventSeverity.MAJOR, 0, -8, 14,
                List.of("UMBECK"), List.of("DEBUG_CODE", "FINISH_ASSIGNMENT", "CS_LAB"),
                "The starter code had a hidden issue that cost extra time.");
        add("POP_QUIZ", "Pop Quiz", EventType.BAD, EventSeverity.NORMAL, 0, -6, 10,
                List.of("OLD_MAIN"), List.of("ATTEND_CLASS", "ASK_QUESTION"),
                "A pop quiz exposed a topic you still need to review.");
        add("EXTRA_SHIFT", "Extra Shift", EventType.BAD, EventSeverity.NORMAL, 12, -4, 12,
                List.of("ALUMNI_HALL"), List.of("WORK_SHIFT"),
                "Your work shift ran long. The money helped, but schoolwork suffered.");
        add("DINING_LINE", "Long Dining Line", EventType.BAD, EventSeverity.MINOR, -2, 0, 7,
                List.of("SEYMOUR_UNION"), List.of("EAT_MEAL", "SOCIALIZE"),
                "A long dining line ate into your mental energy.");
        add("APPOINTMENT_OPENING", "Appointment Opening", EventType.GOOD, EventSeverity.NORMAL, 0, 0, -12,
                List.of("HEALTH_COUNSELING"), List.of("STRESS_CHECK_IN", "WELLNESS_VISIT"),
                "A same-day appointment helped you reset.");
    }

    private void add(String id, String name, EventType type, EventSeverity severity, int money, int grades, int stress,
                     List<String> locations, List<String> actions, String message) {
        events.add(new CampusEvent(id, name, type, severity, money, grades, stress, locations, actions, message));
    }
}
