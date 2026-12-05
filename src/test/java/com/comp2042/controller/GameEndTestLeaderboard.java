
package com.comp2042.controller;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategories;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.persistence.LeaderboardRepository;

import java.time.Instant;

// F09 - Isolate existing game end integration tests
// from real leaderboard storage and name entry.
public final class GameEndTestLeaderboard {

    private GameEndTestLeaderboard() {
    }

    public static LeaderboardService create() {

        LeaderboardRepository repository =
                new LeaderboardRepository() {

                    @Override
                    public Leaderboard load() {

                        Leaderboard leaderboard =
                                new Leaderboard();

                        for (LeaderboardCategory category
                                : LeaderboardCategories.all()) {

                            for (int index = 0;
                                 index < Leaderboard.MAX_ENTRIES;
                                 index++) {

                                leaderboard.recordScore(
                                        category,
                                        new LeaderboardEntry(
                                                "Test Player " + (index + 1),
                                                Integer.MAX_VALUE,
                                                Integer.MAX_VALUE,
                                                Instant.EPOCH.plusSeconds(index)
                                        )
                                );
                            }
                        }

                        return leaderboard;
                    }

                    @Override
                    public void save(
                            Leaderboard leaderboard) {

                        throw new AssertionError(
                                "Game end tests must not save leaderboard records"
                        );
                    }
                };

        return new LeaderboardService(repository);
    }
}
