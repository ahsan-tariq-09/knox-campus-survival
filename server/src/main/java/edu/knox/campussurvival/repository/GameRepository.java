package edu.knox.campussurvival.repository;

import edu.knox.campussurvival.model.GameSession;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class GameRepository {
    private final ConcurrentMap<Long, GameSession> activeGames = new ConcurrentHashMap<>();
    private final AtomicLong nextGameId = new AtomicLong(1);

    public GameSession saveNew(GameSession session) {
        session.setGameId(nextGameId.getAndIncrement());
        activeGames.put(session.getGameId(), session);
        return session;
    }

    public GameSession save(GameSession session) {
        activeGames.put(session.getGameId(), session);
        advanceNextGameIdPast(session.getGameId());
        return session;
    }

    public Optional<GameSession> findById(Long gameId) {
        return Optional.ofNullable(activeGames.get(gameId));
    }

    public Collection<GameSession> findAll() {
        return activeGames.values();
    }

    private void advanceNextGameIdPast(Long gameId) {
        if (gameId == null) {
            return;
        }
        long nextCandidate = gameId + 1;
        long current;
        do {
            current = nextGameId.get();
            if (current >= nextCandidate) {
                return;
            }
        } while (!nextGameId.compareAndSet(current, nextCandidate));
    }
}
