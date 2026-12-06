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
 *
 * <p>This service separates saved-game operations from
 * their underlying storage implementation by depending
 * on the {@link SaveGameRepository} abstraction.</p>
 *
 * <p>It manages overwrite confirmation, save availability,
 * completed-session validation and removal of completed
 * saved games. Session identifiers are used to prevent
 * completed gameplay from being resumed or saved again.</p>
 *
 * <p>An injectable {@link Clock} allows save timestamps
 * to be controlled during automated testing.</p>
 *
 * <p>Public saved-game operations are synchronised on
 * the service instance to serialise access through
 * that instance.</p>
 *
 * @see SaveGameRepository
 * @see SavedGame
 * @see GameSnapshot
 */
public final class SaveGameService {

    /** Logger used to report failures during save cleanup. */
    private static final Logger LOGGER =
            Logger.getLogger(
                    SaveGameService.class.getName()
            );

    /**
     * Represents the result of a save request.
     */
    public enum SaveResult {

        /** The gameplay snapshot was successfully saved. */
        SAVED,

        /**
         * A save already exists for the requested mode
         * and replacement has not been confirmed.
         */
        OVERWRITE_REQUIRED
    }

    /** Repository responsible for persistent saved-game operations. */
    private final SaveGameRepository repository;

    /** Clock used to generate save timestamps. */
    private final Clock clock;

    /**
     * Creates a saved-game service using the system UTC clock.
     *
     * @param repository the repository used for saved-game storage
     * @throws NullPointerException if the repository is null
     */
    public SaveGameService(
            SaveGameRepository repository) {

        this(repository, Clock.systemUTC());
    }

    /**
     * Creates a saved-game service with an injected clock.
     *
     * <p>Injecting the clock allows save timestamps to be
     * reproduced deterministically during testing.</p>
     *
     * @param repository the saved-game repository
     * @param clock the clock supplying save timestamps
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Attempts to save an unfinished gameplay session.
     *
     * <p>Previously completed session identifiers are
     * rejected. When a save already exists for the
     * selected game mode, explicit overwrite confirmation
     * is required before replacing it.</p>
     *
     * <p>A successful save combines the session identifier,
     * current clock timestamp and immutable snapshot
     * into a {@link SavedGame} record.</p>
     *
     * @param sessionId the gameplay session identifier
     * @param snapshot the unfinished gameplay state
     * @param overwriteConfirmed whether replacement of
     *                           an existing save is authorised
     * @return {@link SaveResult#SAVED} following successful
     *         storage, or {@link SaveResult#OVERWRITE_REQUIRED}
     *         when confirmation is needed
     * @throws NullPointerException if the session identifier
     *         or snapshot is null
     * @throws IOException if the session is already completed
     *         or the repository operation fails
     */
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

    /**
     * Loads the saved gameplay associated with the given mode.
     *
     * <p>A stored session cannot be resumed if its
     * session identifier has already been marked completed,
     * even if the corresponding save remains in storage.</p>
     *
     * @param mode the mode whose saved game is requested
     * @return an optional containing the saved game,
     *         or an empty optional when no save exists
     * @throws NullPointerException if the game mode is null
     * @throws IOException if loading fails or the saved
     *         session has already been completed
     */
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

    /**
     * Checks whether a save exists for the selected game mode.
     *
     * <p>This method checks existence only and does not
     * confirm that the saved session can be loaded.</p>
     *
     * @param mode the gameplay mode to check
     * @return {@code true} if a save exists
     * @throws NullPointerException if the mode is null
     * @throws IOException if the repository operation fails
     */
    public synchronized boolean hasSave(
            GameMode mode) throws IOException {

        Objects.requireNonNull(mode);

        return repository.exists(mode);
    }

    /**
     * Checks whether an available saved game can be loaded
     * by this service.
     *
     * <p>Unlike {@link #hasSave(GameMode)}, this method
     * performs the loading operation and checks whether
     * the saved session has already completed. Further
     * gameplay reconstruction checks occur separately.</p>
     *
     * @param mode the gameplay mode to check
     * @return {@code true} if an eligible saved game is loaded;
     *         {@code false} if no save exists
     * @throws NullPointerException if the mode is null
     * @throws IOException if the save cannot be loaded
     *         or belongs to a completed session
     */
    public synchronized boolean hasValidSave(
            GameMode mode) throws IOException {

        return load(mode).isPresent();
    }

    // =====================================================
    // Delete saved gameplay
    // =====================================================

    /**
     * Deletes the saved game associated with a gameplay mode.
     *
     * @param mode the gameplay mode whose save should be deleted
     * @return the deletion result reported by the repository
     * @throws NullPointerException if the mode is null
     * @throws IOException if the deletion operation fails
     */
    public synchronized boolean delete(
            GameMode mode) throws IOException {

        Objects.requireNonNull(mode);

        return repository.delete(mode);
    }

    // =====================================================
    // F11 - Check completed session
    // =====================================================

    /**
     * Checks whether the gameplay session has previously
     * been marked completed.
     *
     * @param sessionId the gameplay session identifier
     * @return {@code true} if a completion marker exists
     * @throws NullPointerException if the identifier is null
     * @throws IOException if the completion state cannot be read
     */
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
     * <p>A failed completion claim must prevent score
     * submission to avoid duplicate records.</p>
     *
     * <p>The completion marker is recorded before removing
     * the associated saved game. Cleanup only removes a
     * save belonging to the same session identifier,
     * protecting unrelated saved gameplay.</p>
     *
     * <p>If save cleanup fails, the completion marker
     * remains available to prevent the completed session
     * from being loaded again.</p>
     *
     * @param mode the gameplay mode of the completed session
     * @param sessionId the completed gameplay session identifier
     * @return {@code true} if the first completion opportunity
     *         was successfully claimed; {@code false} if
     *         completion was already claimed
     * @throws NullPointerException if either argument is null
     * @throws IOException if the completion claim fails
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

    /**
     * Attempts to remove a save belonging to the specified
     * gameplay session.
     *
     * <p>The stored session identifier must match the
     * supplied identifier before deletion is attempted.</p>
     *
     * <p>Input/output and security failures during cleanup
     * are logged rather than propagated. The existing
     * completion marker remains responsible for preventing
     * the completed session from being resumed.</p>
     *
     * @param mode the gameplay mode whose save is inspected
     * @param sessionId the session identifier eligible for deletion
     */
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