package com.comp2042.model.save;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * F11 - A saved gameplay snapshot with persistent metadata.
 *
 * <p>The session identifier must remain unchanged when the
 * same gameplay session is saved again or restored.</p>
 *
 * <p>This record combines the immutable gameplay snapshot
 * with a unique session identifier and save timestamp.
 * Convenience methods expose information required by
 * the saved-game selection interface.</p>
 *
 * @param sessionId the unique identifier of the gameplay session
 * @param savedAt the time at which the game was saved
 * @param snapshot the captured gameplay state
 * @see GameSnapshot
 * @see SaveGameService
 */
public record SavedGame(

        UUID sessionId,

        Instant savedAt,

        GameSnapshot snapshot) {

    /**
     * Creates a saved game with its persistent metadata.
     *
     * @param sessionId the gameplay session identifier
     * @param savedAt the save timestamp
     * @param snapshot the saved gameplay state
     * @throws NullPointerException if any argument is null
     */
    public SavedGame {

        Objects.requireNonNull(
                sessionId,
                "Session identifier must not be null"
        );

        Objects.requireNonNull(
                savedAt,
                "Save time must not be null"
        );

        Objects.requireNonNull(
                snapshot,
                "Game snapshot must not be null"
        );
    }

    /**
     * Returns the saved gameplay mode.
     *
     * @return the Adventure or Endless mode
     */
    public GameMode mode() {

        return snapshot.configuration().mode();
    }

    /**
     * Returns the score recorded in the snapshot.
     *
     * @return the accumulated score points
     */
    public int score() {

        return snapshot.score();
    }

    /**
     * Returns the number of collected coins.
     *
     * @return the saved collected coin count
     */
    public int coinsCollected() {

        return snapshot.coinsCollected();
    }

    /**
     * Returns the saved Adventure level number.
     *
     * @return the Adventure level number, or zero for Endless
     */
    public int levelNumber() {

        return snapshot.configuration().levelNumber();
    }

    /**
     * Returns the difficulty recorded in the configuration.
     *
     * @return an optional containing the saved difficulty,
     *         or an empty optional if none is recorded
     */
    public Optional<Difficulty> difficulty() {

        return Optional.ofNullable(
                snapshot.configuration().difficulty()
        );
    }

    /**
     * Creates an updated save for the same gameplay session.
     *
     * <p>The existing session identifier is preserved.
     * The replacement snapshot must have an identical
     * gameplay configuration, and the updated timestamp
     * must not precede the previous save timestamp.</p>
     *
     * <p>The original saved game remains unchanged.</p>
     *
     * @param updatedSnapshot the replacement gameplay state
     * @param updatedSaveTime the timestamp of the replacement save
     * @return a new saved game with the original session identifier
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if the configuration
     *         differs or the timestamp precedes the previous save
     */
    public SavedGame withSnapshot(
            GameSnapshot updatedSnapshot,
            Instant updatedSaveTime) {

        Objects.requireNonNull(updatedSnapshot);

        Objects.requireNonNull(updatedSaveTime);

        if (!snapshot.configuration().equals(
                updatedSnapshot.configuration())) {

            throw new IllegalArgumentException(
                    "A saved session cannot change its game configuration"
            );
        }

        if (updatedSaveTime.isBefore(savedAt)) {

            throw new IllegalArgumentException(
                    "Updated save time must not precede the previous save"
            );
        }

        return new SavedGame(
                sessionId,
                updatedSaveTime,
                updatedSnapshot
        );
    }
}