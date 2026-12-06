package com.comp2042.persistence;

import com.comp2042.model.leaderboard.Leaderboard;

import java.io.IOException;

// F09 - Abstraction for leaderboard persistence.

/**
 * Defines persistent storage operations for leaderboard records.
 *
 * <p>Separates leaderboard ranking and qualification
 * logic from the underlying storage mechanism.</p>
 *
 * <p>Implementations are responsible for reconstructing
 * and persisting leaderboard data, while the leaderboard
 * model remains responsible for ranking rules.</p>
 *
 * <p>This abstraction supports dependency injection
 * and isolated testing using alternative repository
 * implementations.</p>
 *
 * @see Leaderboard
 * @see FileLeaderboardRepository
 * @see com.comp2042.model.leaderboard.LeaderboardService
 */
public interface LeaderboardRepository {

    /**
     * Loads the persisted leaderboard.
     *
     * @return the reconstructed leaderboard, or an empty
     *         leaderboard when no saved records exist
     * @throws IOException if leaderboard data cannot be loaded
     */
    Leaderboard load() throws IOException;

    /**
     * Persists the supplied leaderboard.
     *
     * @param leaderboard the leaderboard containing
     *                    the records to save
     * @throws IOException if leaderboard data cannot be saved
     */
    void save(Leaderboard leaderboard) throws IOException;
}