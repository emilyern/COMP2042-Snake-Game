package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;

import java.io.IOException;
import java.util.Optional;

/**
 * F11 - Abstraction for persistent gameplay storage.
 *
 * Each game mode has one independent save slot.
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
}