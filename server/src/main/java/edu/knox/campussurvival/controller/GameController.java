package edu.knox.campussurvival.controller;

import edu.knox.campussurvival.dto.ApiDtos.ActionRequest;
import edu.knox.campussurvival.dto.ApiDtos.ActionResponse;
import edu.knox.campussurvival.dto.ApiDtos.GameStateResponse;
import edu.knox.campussurvival.dto.ApiDtos.MoveRequest;
import edu.knox.campussurvival.dto.ApiDtos.MoveResponse;
import edu.knox.campussurvival.dto.ApiDtos.SaveGameResponse;
import edu.knox.campussurvival.dto.ApiDtos.StartGameRequest;
import edu.knox.campussurvival.service.GameService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {
    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @PostMapping("/start")
    public GameStateResponse startGame(@RequestBody StartGameRequest request) {
        return gameService.startGame(request.playerName(), request.difficulty());
    }

    @PostMapping("/{gameId}/move")
    public MoveResponse move(@PathVariable Long gameId, @RequestBody MoveRequest request) {
        return gameService.move(gameId, request.locationId());
    }

    @PostMapping("/{gameId}/action")
    public ActionResponse action(@PathVariable Long gameId, @RequestBody ActionRequest request) {
        return gameService.takeAction(gameId, request.actionId());
    }

    @PostMapping("/{gameId}/end-day")
    public GameStateResponse endDay(@PathVariable Long gameId) {
        return gameService.endDay(gameId);
    }

    @PostMapping("/{gameId}/save")
    public SaveGameResponse save(@PathVariable Long gameId) {
        return gameService.save(gameId);
    }

    @GetMapping("/{gameId}")
    public GameStateResponse getGame(@PathVariable Long gameId) {
        return gameService.getGameState(gameId);
    }

    @GetMapping("/{gameId}/load")
    public GameStateResponse load(@PathVariable Long gameId) {
        return gameService.load(gameId);
    }
}
