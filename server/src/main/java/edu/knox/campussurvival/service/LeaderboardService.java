package edu.knox.campussurvival.service;

import edu.knox.campussurvival.dto.ApiDtos.LeaderboardEntryDto;
import edu.knox.campussurvival.dto.ApiDtos.LeaderboardResponse;
import edu.knox.campussurvival.model.GameSession;
import edu.knox.campussurvival.model.LeaderboardEntry;
import edu.knox.campussurvival.repository.LeaderboardRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class LeaderboardService {
    private final LeaderboardRepository repository;

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    public void recordFinalResult(GameSession session) {
        int finalScore = session.getGrades() + session.getMoney() - session.getStress();
        repository.add(new LeaderboardEntry(
                null,
                session.getPlayerName(),
                finalScore,
                session.getResultType(),
                session.getDifficulty(),
                session.getMoney(),
                session.getGrades(),
                session.getStress(),
                Instant.now().toString()
        ));
    }

    public LeaderboardResponse getLeaderboard() {
        return new LeaderboardResponse(repository.findAllSorted().stream()
                .map(entry -> new LeaderboardEntryDto(
                        entry.getPlayerName(),
                        entry.getFinalScore(),
                        entry.getResultType(),
                        entry.getDifficulty(),
                        entry.getFinalMoney(),
                        entry.getFinalGrades(),
                        entry.getFinalStress(),
                        entry.getCompletedAt()
                ))
                .toList());
    }
}
