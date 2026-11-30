package edu.knox.campussurvival.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.knox.campussurvival.model.GameSession;
import edu.knox.campussurvival.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class SaveLoadService {
    private final ObjectMapper objectMapper;
    private final GameRepository gameRepository;
    private final Path saveDirectory = Path.of("saved-games");

    public SaveLoadService(ObjectMapper objectMapper, GameRepository gameRepository) {
        this.objectMapper = objectMapper;
        this.gameRepository = gameRepository;
    }

    public void save(GameSession session) {
        try {
            Files.createDirectories(saveDirectory);
            objectMapper.writeValue(savePath(session.getGameId()).toFile(), session);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save game " + session.getGameId() + ".", ex);
        }
    }

    public GameSession load(Long gameId) {
        Path path = savePath(gameId);
        if (!Files.exists(path)) {
            throw new IllegalArgumentException("Saved game " + gameId + " was not found.");
        }
        try {
            GameSession session = objectMapper.readValue(path.toFile(), GameSession.class);
            gameRepository.save(session);
            return session;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not load game " + gameId + ".", ex);
        }
    }

    private Path savePath(Long gameId) {
        return saveDirectory.resolve("game-" + gameId + ".json");
    }
}
