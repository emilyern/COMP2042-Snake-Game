package com.comp2042.model.leaderboard;

import com.comp2042.persistence.LeaderboardRepository;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

// F09 - Coordinate qualification, ranking and persistence.

/**
 * Coordinates leaderboard qualification, ranking and
 * persistent storage operations.
 *
 * <p>This service depends on the {@link LeaderboardRepository}
 * abstraction instead of a concrete storage implementation.
 * Ranking rules remain the responsibility of
 * {@link Leaderboard}.</p>
 *
 * <p>Existing records are loaded before score submission
 * so that previously saved rankings are preserved.
 * Loading failures are propagated rather than replacing
 * the existing leaderboard with an empty collection.</p>
 *
 * <p>Dependency injection allows the repository to be
 * replaced with a test implementation without changing
 * the service's qualification and submission behaviour.</p>
 *
 * @see Leaderboard
 * @see LeaderboardEntry
 * @see CompletedScore
 * @see LeaderboardRepository
 */
public final class LeaderboardService {

    /** Repository responsible for persistent leaderboard operations. */
    private final LeaderboardRepository repository;

    /**
     * Creates a leaderboard service using the supplied repository.
     *
     * @param repository the repository used to load and save rankings
     * @throws NullPointerException if the repository is null
     */
    public LeaderboardService(
            LeaderboardRepository repository) {

        this.repository = Objects.requireNonNull(
                repository,
                "Leaderboard repository must not be null"
        );
    }

    /**
     * Loads and returns the highest recorded score
     * for the requested category.
     *
     * @param category the requested leaderboard category
     * @return the highest recorded score, or zero if no
     *         entries exist for the category
     * @throws NullPointerException if the category is null
     * @throws IOException if the leaderboard cannot be loaded
     */
    public int getHighScore(
            LeaderboardCategory category)
            throws IOException {

        Objects.requireNonNull(category);

        return repository.load()
                .getHighScore(category);
    }

    /**
     * Loads the current ranked entries for the requested category.
     *
     * @param category the requested leaderboard category
     * @return an unmodifiable list of ranked entries,
     *         or an empty list when no records exist
     * @throws NullPointerException if the category is null
     * @throws IOException if the leaderboard cannot be loaded
     */
    public List<LeaderboardEntry> getEntries(
            LeaderboardCategory category)
            throws IOException {

        Objects.requireNonNull(category);

        return repository.load()
                .getEntries(category);
    }

    /**
     * Determines whether a completed gameplay result
     * qualifies for leaderboard submission.
     *
     * <p>Zero-score results are rejected without accessing
     * persistent storage. Other results are compared
     * against the currently saved ranking.</p>
     *
     * <p>A temporary player name is used to construct
     * the candidate entry because player names do not
     * affect ranking priority.</p>
     *
     * <p>This operation does not save or modify rankings.</p>
     *
     * @param result the completed gameplay result
     * @return {@code true} if the result qualifies for
     *         leaderboard inclusion
     * @throws NullPointerException if the result is null
     * @throws IOException if existing rankings cannot be loaded
     */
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

    /**
     * Attempts to submit and persist a completed gameplay result.
     *
     * <p>A leaderboard entry is created using the supplied
     * player name. Zero-score entries are rejected.</p>
     *
     * <p>Existing rankings are loaded before the proposed
     * entry is evaluated. The ranking operation checks
     * qualification again because records may have changed
     * since the initial qualification check.</p>
     *
     * <p>The updated leaderboard is saved only if the entry
     * has been accepted. A failed load prevents any
     * subsequent save operation.</p>
     *
     * <p>This method is synchronised to serialise submission
     * operations performed through the same service instance.</p>
     *
     * @param result the completed gameplay result
     * @param playerName the name associated with the submitted score
     * @return {@code true} if the entry qualifies and the
     *         updated leaderboard is successfully saved;
     *         otherwise {@code false}
     * @throws NullPointerException if the result or player name is null
     * @throws IllegalArgumentException if the player name is invalid
     * @throws IOException if loading or saving the leaderboard fails
     */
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