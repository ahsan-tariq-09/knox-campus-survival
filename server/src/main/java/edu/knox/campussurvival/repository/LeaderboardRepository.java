package edu.knox.campussurvival.repository;

import edu.knox.campussurvival.model.LeaderboardEntry;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class LeaderboardRepository {
    private final List<LeaderboardEntry> entries = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public synchronized LeaderboardEntry add(LeaderboardEntry entry) {
        entry.setId(nextId.getAndIncrement());
        entries.add(entry);
        return entry;
    }

    public synchronized List<LeaderboardEntry> findAllSorted() {
        return entries.stream()
                .sorted(Comparator.comparingInt(LeaderboardEntry::getFinalScore).reversed())
                .toList();
    }
}
