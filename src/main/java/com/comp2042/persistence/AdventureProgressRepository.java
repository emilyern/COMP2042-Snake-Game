package com.comp2042.persistence;

import java.io.IOException;

/**
 * F11 - Persistence abstraction for Adventure progression.
 *
 * Zero represents a new Adventure with no completed levels.
 */
public interface AdventureProgressRepository {

    int load() throws IOException;

    void save(int highestCompletedLevel)
            throws IOException;
}