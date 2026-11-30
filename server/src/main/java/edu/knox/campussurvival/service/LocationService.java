package edu.knox.campussurvival.service;

import edu.knox.campussurvival.dto.ApiDtos.ActionDto;
import edu.knox.campussurvival.dto.ApiDtos.LocationDto;
import edu.knox.campussurvival.model.CampusLocation;
import edu.knox.campussurvival.model.GameAction;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class LocationService {
    private final Map<String, CampusLocation> locations = new LinkedHashMap<>();
    private final Map<String, GameAction> actions = new LinkedHashMap<>();

    public LocationService() {
        seedActions();
        seedLocations();
    }

    public List<LocationDto> getLocationDtos() {
        return locations.values().stream().map(this::toLocationDto).toList();
    }

    public List<ActionDto> getActionDtosForLocation(String locationId) {
        CampusLocation location = requireLocation(locationId);
        return location.availableActionIds().stream()
                .map(this::requireAction)
                .map(this::toActionDto)
                .toList();
    }

    public CampusLocation requireLocation(String locationId) {
        CampusLocation location = locations.get(locationId);
        if (location == null) {
            throw new IllegalArgumentException("Location " + locationId + " does not exist.");
        }
        return location;
    }

    public GameAction requireAction(String actionId) {
        GameAction action = actions.get(actionId);
        if (action == null) {
            throw new IllegalArgumentException("Action " + actionId + " does not exist.");
        }
        return action;
    }

    public boolean isActionAllowedAt(String actionId, String locationId) {
        GameAction action = requireAction(actionId);
        return action.allowedLocationIds().contains(locationId);
    }

    private LocationDto toLocationDto(CampusLocation location) {
        return new LocationDto(
                location.locationId(),
                location.displayName(),
                location.mapX(),
                location.mapY(),
                location.markerWidth(),
                location.markerHeight(),
                getActionDtosForLocation(location.locationId())
        );
    }

    private ActionDto toActionDto(GameAction action) {
        return new ActionDto(action.actionId(), action.displayName(), action.description());
    }

    private void seedActions() {
        addAction("PLAN_DAY", "Plan Day", "Review goals and make a survival plan.", 0, 2, -4,
                "RESIDENCE_HALL");
        addAction("REST", "Rest", "Recover in your room before the next push.", 0, -1, -14,
                "RESIDENCE_HALL");
        addAction("REVIEW_CALENDAR", "Review Calendar", "Check deadlines and upcoming classes.", 0, 3, -2,
                "RESIDENCE_HALL");
        addAction("STUDY", "Study", "Study in a quiet academic space.", 0, 8, 6,
                "SEYMOUR_LIBRARY");
        addAction("RESEARCH_PAPER", "Work on Research Paper", "Push a major writing assignment forward.", 0, 10, 9,
                "SEYMOUR_LIBRARY");
        addAction("QUIET_BREAK", "Take Quiet Break", "Reset without leaving the library.", 0, 1, -8,
                "SEYMOUR_LIBRARY");
        addAction("EAT_MEAL", "Eat Meal", "Buy a meal and recover some energy.", -8, 0, -10,
                "SEYMOUR_UNION");
        addAction("CAMPUS_EVENT", "Attend Campus Event", "Connect with campus life.", -3, 2, -8,
                "SEYMOUR_UNION");
        addAction("SOCIALIZE", "Socialize", "Spend time with friends.", -2, 0, -12,
                "SEYMOUR_UNION");
        addAction("TUTORING", "Attend Tutoring", "Get help from the Center for Teaching and Learning.", 0, 9, 3,
                "CTL");
        addAction("REVIEW_HOMEWORK", "Review Homework", "Find and fix mistakes before submission.", 0, 7, 4,
                "CTL");
        addAction("ASK_STUDY_QUESTION", "Ask Study Question", "Get a confusing topic unstuck.", 0, 5, -1,
                "CTL");
        addAction("CS_LAB", "Attend CS Lab", "Work through a programming lab.", 0, 9, 7,
                "UMBECK");
        addAction("DEBUG_CODE", "Debug Code", "Track down a stubborn bug.", 0, 7, 9,
                "UMBECK");
        addAction("FINISH_ASSIGNMENT", "Finish Assignment", "Submit a major homework task.", 0, 11, 10,
                "UMBECK");
        addAction("ATTEND_CLASS", "Attend Class", "Go to class and take useful notes.", 0, 7, 3,
                "OLD_MAIN");
        addAction("MEET_PROFESSOR", "Meet Professor", "Ask for guidance during office hours.", 0, 6, -3,
                "OLD_MAIN");
        addAction("ASK_QUESTION", "Ask Question", "Clarify a confusing lecture topic.", 0, 5, -2,
                "OLD_MAIN");
        addAction("CAREER_APPOINTMENT", "Career Appointment", "Plan for internships and future work.", 0, 3, 2,
                "ALUMNI_HALL");
        addAction("RESUME_REVIEW", "Resume Review", "Improve your resume with staff feedback.", 0, 2, 1,
                "ALUMNI_HALL");
        addAction("WORK_SHIFT", "Work Shift", "Earn money from a campus job.", 18, -2, 9,
                "ALUMNI_HALL");
        addAction("STRESS_CHECK_IN", "Stress Check-In", "Talk with a counselor about stress.", 0, 0, -16,
                "HEALTH_COUNSELING");
        addAction("WELLNESS_VISIT", "Wellness Visit", "Handle health needs before they get worse.", -5, 0, -15,
                "HEALTH_COUNSELING");
        addAction("EXERCISE", "Exercise", "Move your body and reduce stress.", 0, 0, -13,
                "FITNESS_CENTER");
        addAction("WATCH_GAME", "Watch Game", "Cheer for Knox and take a mental break.", -4, 0, -10,
                "FITNESS_CENTER");
        addAction("WALK", "Walk", "Walk through Standish Park.", 0, 0, -11,
                "STANDISH_PARK");
        addAction("CLEAR_HEAD", "Clear Head", "Take a longer reset outdoors.", 0, 1, -14,
                "STANDISH_PARK");
    }

    private void seedLocations() {
        addLocation("RESIDENCE_HALL", "Residence Hall", 740, 1080, 58, 42, "PLAN_DAY", "REST", "REVIEW_CALENDAR");
        addLocation("SEYMOUR_LIBRARY", "Henry M. Seymour Library", 895, 785, 58, 42, "STUDY", "RESEARCH_PAPER", "QUIET_BREAK");
        addLocation("SEYMOUR_UNION", "Lyman K. Seymour Union", 1168, 925, 58, 42, "EAT_MEAL", "CAMPUS_EVENT", "SOCIALIZE");
        addLocation("CTL", "Center for Teaching and Learning", 525, 1210, 54, 40, "TUTORING", "REVIEW_HOMEWORK", "ASK_STUDY_QUESTION");
        addLocation("UMBECK", "Umbeck Science-Mathematics Center", 455, 760, 58, 42, "CS_LAB", "DEBUG_CODE", "FINISH_ASSIGNMENT");
        addLocation("OLD_MAIN", "Old Main", 1490, 760, 54, 40, "ATTEND_CLASS", "MEET_PROFESSOR", "ASK_QUESTION");
        addLocation("ALUMNI_HALL", "Alumni Hall / Career Center", 1210, 660, 58, 42, "CAREER_APPOINTMENT", "RESUME_REVIEW", "WORK_SHIFT");
        addLocation("HEALTH_COUNSELING", "Health & Counseling Center", 735, 1745, 54, 40, "STRESS_CHECK_IN", "WELLNESS_VISIT");
        addLocation("FITNESS_CENTER", "Fitness Center", 1765, 1580, 54, 40, "EXERCISE", "WATCH_GAME");
        addLocation("STANDISH_PARK", "Standish Park", 1215, 210, 68, 44, "WALK", "CLEAR_HEAD");
    }

    private void addAction(String id, String name, String description, int money, int grades, int stress,
                           String... allowedLocations) {
        actions.put(id, new GameAction(id, name, description, money, grades, stress, List.of(allowedLocations)));
    }

    private void addLocation(String id, String name, int x, int y, int w, int h, String... actionIds) {
        locations.put(id, new CampusLocation(id, name, x, y, w, h, List.of(actionIds), List.of()));
    }
}
