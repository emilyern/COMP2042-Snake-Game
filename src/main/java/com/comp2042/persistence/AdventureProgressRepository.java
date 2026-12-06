package com.comp2042.persistence;

import java.io.IOException;

/**
 * F11 - Persistence abstraction for Adventure progression.
 *
 * <p>Stores and retrieves the highest completed Adventure
 * level independently of the underlying storage mechanism.</p>
 *
 * <p>A value of zero represents a new Adventure with
 * no completed levels.</p>
 *
 * <p>This interface allows the progression service to
 * depend on a storage abstraction instead of a concrete
 * file-based implementation.</p>
 *
 * @see FileAdventureProgressRepository
 * @see com.comp2042.model.level.AdventureProgressService
 */
public interface AdventureProgressRepository {

    /**
     * Loads the highest completed Adventure level.
     *
     * @return the highest completed level, or zero when
     *         no previous progression exists
     * @throws IOException if progression cannot be loaded
     */
    int load() throws IOException;

    /**
     * Persists the highest completed Adventure level.
     *
     * @param highestCompletedLevel the highest completed
     *                              Adventure level
     * @throws IOException if progression cannot be saved
     */
    void save(int highestCompletedLevel)
            throws IOException;
}