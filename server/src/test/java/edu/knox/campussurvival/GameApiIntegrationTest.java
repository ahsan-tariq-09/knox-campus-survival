package edu.knox.campussurvival;

import edu.knox.campussurvival.dto.ApiDtos.ActionRequest;
import edu.knox.campussurvival.dto.ApiDtos.ActionResponse;
import edu.knox.campussurvival.dto.ApiDtos.GameStateResponse;
import edu.knox.campussurvival.dto.ApiDtos.MoveRequest;
import edu.knox.campussurvival.dto.ApiDtos.MoveResponse;
import edu.knox.campussurvival.dto.ApiDtos.StartGameRequest;
import edu.knox.campussurvival.enums.Difficulty;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GameApiIntegrationTest {
    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void startMoveAndTakeActionUpdatesServerState() {
        ResponseEntity<GameStateResponse> startResponse = restTemplate.postForEntity(
                "/api/game/start",
                new StartGameRequest("Ahsan", Difficulty.NORMAL),
                GameStateResponse.class
        );

        assertThat(startResponse.getStatusCode().is2xxSuccessful()).isTrue();
        GameStateResponse startState = startResponse.getBody();
        assertThat(startState).isNotNull();
        assertThat(startState.gameId()).isNotNull();
        assertThat(startState.actionsLeft()).isEqualTo(3);

        ResponseEntity<MoveResponse> moveResponse = restTemplate.postForEntity(
                "/api/game/" + startState.gameId() + "/move",
                new MoveRequest("SEYMOUR_LIBRARY"),
                MoveResponse.class
        );

        assertThat(moveResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(moveResponse.getBody()).isNotNull();
        assertThat(moveResponse.getBody().availableActions()).extracting("actionId").contains("STUDY");

        ResponseEntity<ActionResponse> actionResponse = restTemplate.postForEntity(
                "/api/game/" + startState.gameId() + "/action",
                new ActionRequest("STUDY"),
                ActionResponse.class
        );

        assertThat(actionResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(actionResponse.getBody()).isNotNull();
        assertThat(actionResponse.getBody().gameState().actionsLeft()).isEqualTo(2);
    }

    @Test
    void thirdActionAutomaticallyEndsDayAndAppliesMissedGoalPenalty() {
        ResponseEntity<GameStateResponse> startResponse = restTemplate.postForEntity(
                "/api/game/start",
                new StartGameRequest("Ahsan", Difficulty.NORMAL),
                GameStateResponse.class
        );
        Long gameId = startResponse.getBody().gameId();

        restTemplate.postForEntity("/api/game/" + gameId + "/action", new ActionRequest("PLAN_DAY"), ActionResponse.class);
        restTemplate.postForEntity("/api/game/" + gameId + "/action", new ActionRequest("REST"), ActionResponse.class);
        ResponseEntity<ActionResponse> thirdActionResponse = restTemplate.postForEntity(
                "/api/game/" + gameId + "/action",
                new ActionRequest("REVIEW_CALENDAR"),
                ActionResponse.class
        );

        assertThat(thirdActionResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(thirdActionResponse.getBody()).isNotNull();
        GameStateResponse state = thirdActionResponse.getBody().gameState();
        assertThat(state.day()).isEqualTo(2);
        assertThat(state.actionsLeft()).isEqualTo(3);
        assertThat(state.recentEventLog()).extracting("serverEventName").contains("Missed Daily Goal");
    }

    @Test
    void playerCanEndDayEarlyAndMissedGoalIsPenalized() {
        ResponseEntity<GameStateResponse> startResponse = restTemplate.postForEntity(
                "/api/game/start",
                new StartGameRequest("Ahsan", Difficulty.NORMAL),
                GameStateResponse.class
        );
        Long gameId = startResponse.getBody().gameId();

        ResponseEntity<GameStateResponse> endDayResponse = restTemplate.postForEntity(
                "/api/game/" + gameId + "/end-day",
                null,
                GameStateResponse.class
        );

        assertThat(endDayResponse.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(endDayResponse.getBody()).isNotNull();
        assertThat(endDayResponse.getBody().day()).isEqualTo(2);
        assertThat(endDayResponse.getBody().actionsLeft()).isEqualTo(3);
        assertThat(endDayResponse.getBody().recentEventLog()).extracting("serverEventName").contains("Missed Daily Goal");
    }
}
