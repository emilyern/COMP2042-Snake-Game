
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
 * The session identifier must remain unchanged when the
 * same gameplay session is saved again or restored.
 */
public record SavedGame(

        UUID sessionId,

        Instant savedAt,

        GameSnapshot snapshot) {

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

    public GameMode mode() {

        return snapshot.configuration().mode();
    }

    public int score() {

        return snapshot.score();
    }

    public int coinsCollected() {

        return snapshot.coinsCollected();
    }

    public int levelNumber() {

        return snapshot.configuration().levelNumber();
    }

    public Optional<Difficulty> difficulty() {

        return Optional.ofNullable(
                snapshot.configuration().difficulty()
        );
    }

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
