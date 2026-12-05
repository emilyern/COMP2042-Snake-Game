package com.comp2042.model.save;

import com.comp2042.model.GameMode;
import com.comp2042.persistence.SaveGameRepository;

import java.io.IOException;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F11 - Coordinates saving, loading and completion
 * protection for gameplay sessions.
 */
public final class SaveGameService {

    private static final Logger LOGGER =
            Logger.getLogger(
                    SaveGameService.class.getName()
            );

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

        if (repository.isCompleted(sessionId)) {

            throw new IOException(
                    "Completed gameplay cannot be saved again"
            );
        }

        GameMode mode =
                snapshot.configuration().mode();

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

        Optional<SavedGame> savedGame =
                repository.load(mode);

        if (savedGame.isPresent()
                && repository.isCompleted(
                savedGame.get().sessionId()
        )) {

            throw new IOException(
                    "This saved session has already completed "
                            + "and cannot be resumed"
            );
        }

        return savedGame;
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

    // =====================================================
    // F11 - Check completed session
    // =====================================================

    public synchronized boolean isCompleted(
            UUID sessionId) throws IOException {

        Objects.requireNonNull(sessionId);

        return repository.isCompleted(sessionId);
    }

    // =====================================================
    // F11 - Complete gameplay session
    // =====================================================

    /**
     * Claims the first completion opportunity before
     * leaderboard submission.
     *
     * A failed completion claim must prevent score
     * submission to avoid duplicate records.
     */
    public synchronized boolean completeSession(
            GameMode mode,
            UUID sessionId) throws IOException {

        Objects.requireNonNull(mode);

        Objects.requireNonNull(sessionId);

        // Permanently mark the session first.

        boolean firstCompletion =
                repository.claimCompletion(sessionId);

        // Remove the associated save if present.
        // Never delete an unrelated gameplay session.

        removeMatchingSave(
                mode,
                sessionId
        );

        return firstCompletion;
    }

    private void removeMatchingSave(
            GameMode mode,
            UUID sessionId) {

        try {

            Optional<SavedGame> saved =
                    repository.load(mode);

            if (saved.isPresent()
                    && saved.get()
                    .sessionId()
                    .equals(sessionId)) {

                repository.delete(mode);
            }

        } catch (IOException
                 | SecurityException exception) {

            // The completion marker remains present.
            // Loading the completed session will still
            // be rejected even if deletion fails.

            LOGGER.log(
                    Level.WARNING,
                    "Unable to remove completed saved game",
                    exception
            );
        }
    }
}