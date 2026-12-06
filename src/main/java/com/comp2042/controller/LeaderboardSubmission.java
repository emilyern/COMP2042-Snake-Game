package com.comp2042.controller;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardService;

import java.io.IOException;
import java.util.Objects;

// F09 - Prevent duplicate submissions of a completed game.

/**
 * Coordinates submission of a completed gameplay result
 * to the leaderboard.
 *
 * <p>Qualification and persistent score submission are
 * delegated to {@link LeaderboardService}.</p>
 *
 * <p>Each submission instance tracks whether its result
 * has already been successfully saved. Once submitted,
 * subsequent qualification and submission requests
 * are rejected.</p>
 *
 * <p>Rejected scores and failed persistence operations
 * do not mark the result as submitted, allowing the
 * caller to retry when appropriate.</p>
 *
 * <p>This class provides duplicate-submission protection
 * for an individual submission instance. Persistent
 * completed-session protection is handled separately
 * by the saved-game system.</p>
 *
 * @see LeaderboardSession
 * @see CompletedScore
 * @see LeaderboardService
 */
public final class LeaderboardSubmission {

    /** Immutable completed gameplay result being submitted. */
    private final CompletedScore result;

    /** Service responsible for qualification and persistence. */
    private final LeaderboardService service;

    /** Whether the result has already been successfully submitted. */
    private boolean submitted;

    /**
     * Creates a submission coordinator for a completed result.
     *
     * @param result the completed gameplay result
     * @param service the leaderboard qualification and storage service
     * @throws NullPointerException if either argument is null
     */
    public LeaderboardSubmission(
            CompletedScore result,
            LeaderboardService service) {

        this.result = Objects.requireNonNull(result);

        this.service = Objects.requireNonNull(service);
    }

    /**
     * Returns the completed result associated with this submission.
     *
     * @return the immutable gameplay result
     */
    public CompletedScore getResult() {

        return result;
    }

    /**
     * Determines whether the result remains eligible
     * for leaderboard submission.
     *
     * <p>Already submitted results return false without
     * invoking the leaderboard service. Otherwise,
     * qualification is delegated to the service.</p>
     *
     * @return {@code true} if the result has not been submitted
     *         and qualifies for the leaderboard;
     *         otherwise {@code false}
     * @throws IOException if existing rankings cannot be loaded
     */
    public boolean qualifies() throws IOException {

        return !submitted
                && service.qualifies(result);
    }

    /**
     * Attempts to submit the completed result using
     * the supplied player name.
     *
     * <p>Previously submitted results are rejected immediately.</p>
     *
     * <p>The result is marked submitted only after the
     * leaderboard service reports successful persistence.
     * If the service rejects the score or throws an
     * exception, the submission flag remains unchanged.</p>
     *
     * @param playerName the name associated with the result
     * @return {@code true} if the score is successfully submitted;
     *         otherwise {@code false}
     * @throws IOException if leaderboard loading or saving fails
     * @throws NullPointerException if the player name is null
     *         and the submission reaches service validation
     * @throws IllegalArgumentException if the player name
     *         fails service validation
     */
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

    /**
     * Determines whether the result has been successfully submitted.
     *
     * @return {@code true} if a previous submission succeeded
     */
    public boolean isSubmitted() {

        return submitted;
    }
}