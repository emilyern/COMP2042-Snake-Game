
package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.GameMode;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

// F09 - Capture one completed result per gameplay attempt.
public final class LeaderboardSession {

    private final Game game;

    private final Clock clock;

    private final Optional<LeaderboardCategory> category;

    private boolean completed;

    private CompletedScore completedScore;

    public LeaderboardSession(
            Game game,
            Clock clock) {

        this.game = Objects.requireNonNull(game);

        this.clock = Objects.requireNonNull(clock);

        this.category = resolveCategory(game);
    }

    private static Optional<LeaderboardCategory>
    resolveCategory(Game game) {

        if (game.getGameMode() == GameMode.ADVENTURE) {

            return game.getConfig()
                    .getLevelConfig()
                    .map(level ->
                            LeaderboardCategory.adventure(
                                    level.levelNumber()
                            )
                    );
        }

        return Optional.of(
                LeaderboardCategory.endless(
                        game.getConfig()
                                .getDifficultyProfile()
                )
        );
    }

    public Optional<LeaderboardCategory> getCategory() {

        return category;
    }

    public Optional<CompletedScore> finish() {

        if (completed) {

            return getCompletedScore();
        }

        completedScore = category.map(value ->
                new CompletedScore(
                        value,
                        game.getScorePoints(),
                        game.getCollectedCoinCount(),
                        clock.instant()
                )
        ).orElse(null);

        completed = true;

        return getCompletedScore();
    }

    public Optional<CompletedScore> getCompletedScore() {

        return Optional.ofNullable(
                completedScore
        );
    }

    public boolean isCompleted() {

        return completed;
    }

    public void reset() {

        completed = false;

        completedScore = null;
    }
}
