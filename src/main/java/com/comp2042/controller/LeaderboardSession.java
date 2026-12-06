package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.GameMode;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;

// F09 - Capture one completed result per gameplay attempt.

/**
 * Manages leaderboard result capture for a gameplay attempt.
 *
 * <p>The leaderboard category is determined from the game's
 * Adventure level or Endless difficulty during construction.</p>
 *
 * <p>When gameplay finishes, the current score, collected
 * coin count and achievement timestamp are captured as
 * an immutable {@link CompletedScore}.</p>
 *
 * <p>Repeated finish requests return the previously captured
 * result instead of creating additional completed results.
 * Resetting the session allows another gameplay attempt
 * to capture a new result.</p>
 *
 * <p>An injected {@link Clock} supports deterministic
 * achievement timestamps during automated testing.</p>
 *
 * @see CompletedScore
 * @see LeaderboardCategory
 * @see LeaderboardSubmission
 */
public final class LeaderboardSession {

    /** Game model supplying the current gameplay result. */
    private final Game game;

    /** Clock supplying the achievement timestamp. */
    private final Clock clock;

    /** Leaderboard category associated with this game configuration. */
    private final Optional<LeaderboardCategory> category;

    /** Whether the current gameplay attempt has been completed. */
    private boolean completed;

    /** Captured immutable result, or null when unavailable. */
    private CompletedScore completedScore;

    /**
     * Creates a leaderboard session for the supplied game.
     *
     * <p>The leaderboard category is resolved once using
     * the existing game configuration.</p>
     *
     * @param game the game whose completed result will be captured
     * @param clock the clock supplying the achievement timestamp
     * @throws NullPointerException if either argument is null
     */
    public LeaderboardSession(
            Game game,
            Clock clock) {

        this.game = Objects.requireNonNull(game);

        this.clock = Objects.requireNonNull(clock);

        this.category = resolveCategory(game);
    }

    /**
     * Resolves the leaderboard category for the supplied game.
     *
     * <p>Adventure games use their configured level number.
     * An Adventure game without a level configuration
     * does not receive a leaderboard category.</p>
     *
     * <p>Endless games use their configured difficulty profile.</p>
     *
     * @param game the game containing the relevant configuration
     * @return an optional containing the associated category,
     *         or an empty optional when no Adventure level is configured
     */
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

    /**
     * Returns the leaderboard category associated with the session.
     *
     * @return an optional containing the resolved category,
     *         or an empty optional when no category is available
     */
    public Optional<LeaderboardCategory> getCategory() {

        return category;
    }

    /**
     * Marks the current gameplay attempt as completed
     * and captures its result when a category is available.
     *
     * <p>The current score, collected coin count and
     * achievement timestamp are captured only during
     * the first successful completion operation.</p>
     *
     * <p>Subsequent calls return the previously captured
     * result without reading updated scores or timestamps.</p>
     *
     * <p>If no leaderboard category is available, the
     * attempt is still marked completed but no score
     * record is created.</p>
     *
     * <p>The caller is responsible for invoking this
     * method when gameplay has actually ended. This
     * method does not independently validate the game
     * lifecycle or perform persistent score submission.</p>
     *
     * @return an optional containing the captured completed result,
     *         or an empty optional when no category is available
     */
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

    /**
     * Returns the previously captured gameplay result.
     *
     * <p>This query does not capture a new score or
     * modify the completion state.</p>
     *
     * @return an optional containing the completed result,
     *         or an empty optional when no result is available
     */
    public Optional<CompletedScore> getCompletedScore() {

        return Optional.ofNullable(
                completedScore
        );
    }

    /**
     * Determines whether the current gameplay attempt
     * has been marked completed.
     *
     * <p>A completed attempt may have no leaderboard
     * result if no category was available.</p>
     *
     * @return {@code true} if completion has been recorded
     */
    public boolean isCompleted() {

        return completed;
    }

    /**
     * Resets the result-capture state for another gameplay attempt.
     *
     * <p>The existing completed result is discarded and
     * the completion flag is cleared. The game model,
     * clock and resolved category remain unchanged.</p>
     *
     * <p>This operation does not reset the underlying game
     * or delete any persisted leaderboard records.</p>
     */
    public void reset() {

        completed = false;

        completedScore = null;
    }
}