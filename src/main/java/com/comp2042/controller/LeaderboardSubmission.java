
package com.comp2042.controller;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardService;

import java.io.IOException;
import java.util.Objects;

// F09 - Prevent duplicate submissions of a completed game.
public final class LeaderboardSubmission {

    private final CompletedScore result;

    private final LeaderboardService service;

    private boolean submitted;

    public LeaderboardSubmission(
            CompletedScore result,
            LeaderboardService service) {

        this.result = Objects.requireNonNull(result);

        this.service = Objects.requireNonNull(service);
    }

    public CompletedScore getResult() {

        return result;
    }

    public boolean qualifies() throws IOException {

        return !submitted
                && service.qualifies(result);
    }

    public boolean submit(String playerName)
            throws IOException {

        if (submitted) {

            return false;
        }

        boolean saved = service.submit(
                result,
                playerName
        );

        if (saved) {

            submitted = true;
        }

        return saved;
    }

    public boolean isSubmitted() {

        return submitted;
    }
}
