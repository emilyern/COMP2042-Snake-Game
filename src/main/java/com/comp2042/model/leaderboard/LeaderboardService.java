
package com.comp2042.model.leaderboard;

import com.comp2042.persistence.LeaderboardRepository;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

// F09 - Coordinate qualification, ranking and persistence.
public final class LeaderboardService {

    private final LeaderboardRepository repository;

    public LeaderboardService(
            LeaderboardRepository repository) {

        this.repository = Objects.requireNonNull(
                repository,
                "Leaderboard repository must not be null"
        );
    }

    public int getHighScore(
            LeaderboardCategory category)
            throws IOException {

        Objects.requireNonNull(category);

        return repository.load()
                .getHighScore(category);
    }

    public List<LeaderboardEntry> getEntries(
            LeaderboardCategory category)
            throws IOException {

        Objects.requireNonNull(category);

        return repository.load()
                .getEntries(category);
    }

    public boolean qualifies(CompletedScore result)
            throws IOException {

        Objects.requireNonNull(result);

        if (result.score() == 0) {

            return false;
        }

        Leaderboard leaderboard =
                repository.load();

        return leaderboard.qualifies(
                result.category(),
                result.toEntry("Player")
        );
    }

    public synchronized boolean submit(
            CompletedScore result,
            String playerName)
            throws IOException {

        Objects.requireNonNull(result);

        LeaderboardEntry entry =
                result.toEntry(playerName);

        if (entry.score() == 0) {

            return false;
        }

        // Load existing records before modifying them.
        // A failed load must never overwrite the saved file.

        Leaderboard leaderboard =
                repository.load();

        if (!leaderboard.recordScore(
                result.category(),
                entry)) {

            return false;
        }

        repository.save(leaderboard);

        return true;
    }
}
