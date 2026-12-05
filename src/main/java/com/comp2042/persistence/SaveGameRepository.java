package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * F11 - Persistent gameplay storage and completed
 * session protection.
 */
public interface SaveGameRepository {

    Optional<SavedGame> load(GameMode mode)
            throws IOException;

    void save(SavedGame savedGame)
            throws IOException;

    boolean exists(GameMode mode)
            throws IOException;

    boolean delete(GameMode mode)
            throws IOException;

    /**
     * Checks whether the session has already completed.
     */
    boolean isCompleted(UUID sessionId)
            throws IOException;

    /**
     * Permanently claims a session's completion.
     *
     * @return true for the first successful claim,
     *         false if already completed
     */
    boolean claimCompletion(UUID sessionId)
            throws IOException;
}