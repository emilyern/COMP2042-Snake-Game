
package com.comp2042.model;

import java.util.Objects;
import java.util.Optional;

// F04 - Represents the final outcome of a game session.

public enum GameOutcome {

    ADVENTURE_VICTORY,

    ENDLESS_VICTORY,

    GAME_OVER,

    PLACEMENT_EXHAUSTED;

    public static Optional<GameOutcome> resolve(
            Game game,
            GameState state,
            boolean snakeDead,
            boolean placementExhausted) {

        Objects.requireNonNull(
                game,
                "Game must not be null"
        );

        Objects.requireNonNull(
                state,
                "Game state must not be null"
        );

        // Active or disposed sessions have no end screen.

        if (state != GameState.FINISHED) {

            return Optional.empty();
        }

        // Collision takes priority over victory.

        if (snakeDead) {

            return Optional.of(GAME_OVER);
        }

        // Placement failure must not be treated as victory.

        if (placementExhausted) {

            return Optional.of(PLACEMENT_EXHAUSTED);
        }

        // Use existing game mode completion rules.

        if (!game.gameWon()) {

            return Optional.empty();
        }

        return Optional.of(
                switch (game.getGameMode()) {

                    case ADVENTURE -> ADVENTURE_VICTORY;

                    case ENDLESS -> ENDLESS_VICTORY;
                }
        );
    }

    public boolean isVictory() {

        return this == ADVENTURE_VICTORY
                || this == ENDLESS_VICTORY;
    }
}
