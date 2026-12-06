package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * F11 - Persistent gameplay storage and completed
 * session protection.
 *
 * <p>Defines operations for loading, saving, checking
 * and deleting saved gameplay associated with individual
 * game modes.</p>
 *
 * <p>Also provides persistent completion tracking
 * through unique gameplay session identifiers.</p>
 *
 * <p>Completion claims allow the saved-game service
 * to prevent repeated processing of a previously
 * completed gameplay session.</p>
 *
 * <p>The underlying storage implementation remains
 * independent of gameplay controllers and presentation.</p>
 *
 * @see SavedGame
 * @see FileSaveGameRepository
 * @see CompletedSessionStore
 * @see com.comp2042.model.save.SaveGameService
 */
public interface SaveGameRepository {

    /**
     * Loads the saved gameplay associated with a game mode.
     *
     * @param mode the gameplay mode whose save is requested
     * @return an optional containing the saved gameplay,
     *         or an empty optional when no save exists
     * @throws IOException if the saved gameplay cannot be loaded
     */
    Optional<SavedGame> load(GameMode mode)
            throws IOException;

    /**
     * Persists a saved gameplay session.
     *
     * <p>The saved game's mode determines its associated
     * storage slot.</p>
     *
     * @param savedGame the gameplay session to persist
     * @throws IOException if the session cannot be saved
     */
    void save(SavedGame savedGame)
            throws IOException;

    /**
     * Determines whether a save exists for the specified mode.
     *
     * <p>Existence does not necessarily establish that
     * the saved content can be successfully decoded.</p>
     *
     * @param mode the gameplay mode to check
     * @return {@code true} if a save exists;
     *         otherwise {@code false}
     * @throws IOException if save availability cannot be determined
     */
    boolean exists(GameMode mode)
            throws IOException;

    /**
     * Deletes the saved gameplay associated with a game mode.
     *
     * @param mode the gameplay mode whose save should be deleted
     * @return {@code true} if an existing save was deleted;
     *         {@code false} if no save existed
     * @throws IOException if deletion fails
     */
    boolean delete(GameMode mode)
            throws IOException;

    /**
     * Checks whether the session has already completed.
     *
     * @param sessionId the unique gameplay session identifier
     * @return {@code true} if completion has been recorded;
     *         otherwise {@code false}
     * @throws IOException if completion status cannot be determined
     */
    boolean isCompleted(UUID sessionId)
            throws IOException;

    /**
     * Permanently claims a session's completion.
     *
     * <p>Repeated claims for the same completed session
     * must not be reported as successful first-time claims.</p>
     *
     * @param sessionId the unique gameplay session identifier
     * @return true for the first successful claim,
     *         false if already completed
     * @throws IOException if completion cannot be recorded
     *         or verified
     */
    boolean claimCompletion(UUID sessionId)
            throws IOException;
}