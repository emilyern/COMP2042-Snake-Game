package com.comp2042.model.save;

import com.comp2042.model.GameMode;
import com.comp2042.persistence.SaveGameRepository;

import java.io.IOException;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * F11 - Coordinates saved gameplay operations.
 *
 * Storage implementation is provided through
 * the SaveGameRepository abstraction.
 */
public final class SaveGameService {

    public enum SaveResult {

        SAVED,

        OVERWRITE_REQUIRED
    }

    private final SaveGameRepository repository;

    private final Clock clock;

    public SaveGameService(
            SaveGameRepository repository) {

        this(repository, Clock.systemUTC());
    }

    public SaveGameService(
            SaveGameRepository repository,
            Clock clock) {

        this.repository =
                Objects.requireNonNull(repository);

        this.clock =
                Objects.requireNonNull(clock);
    }

    // =====================================================
    // Save gameplay
    // =====================================================

    public synchronized SaveResult save(
            UUID sessionId,
            GameSnapshot snapshot,
            boolean overwriteConfirmed)
            throws IOException {

        Objects.requireNonNull(sessionId);

        Objects.requireNonNull(snapshot);

        GameMode mode =
                snapshot.configuration().mode();

        // Existing saves must not be overwritten
        // without explicit player confirmation.

        if (!overwriteConfirmed
                && repository.exists(mode)) {

            return SaveResult.OVERWRITE_REQUIRED;
        }

        SavedGame savedGame =
                new SavedGame(
                        sessionId,
                        clock.instant(),
                        snapshot
                );

        repository.save(savedGame);

        return SaveResult.SAVED;
    }

    // =====================================================
    // Load gameplay
    // =====================================================

    public synchronized Optional<SavedGame> load(
            GameMode mode) throws IOException {

        Objects.requireNonNull(mode);

        return repository.load(mode);
    }

    // =====================================================
    // Save availability
    // =====================================================

    public synchronized boolean hasSave(
            GameMode mode) throws IOException {

        Objects.requireNonNull(mode);

        return repository.exists(mode);
    }

    public synchronized boolean hasValidSave(
            GameMode mode) throws IOException {

        return load(mode).isPresent();
    }

    // =====================================================
    // Delete saved gameplay
    // =====================================================

    public synchronized boolean delete(
            GameMode mode) throws IOException {

        Objects.requireNonNull(mode);

        return repository.delete(mode);
    }
}