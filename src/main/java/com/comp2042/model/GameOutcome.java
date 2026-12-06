package com.comp2042.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Represents the possible final outcomes of a game session.
 *
 * <p>This enum centralises outcome resolution so that the
 * controller and graphical interface can respond consistently
 * to victories, fatal collisions and exhausted placement
 * opportunities.</p>
 *
 * <p>Outcome resolution is performed only for finished
 * sessions. Fatal collisions take priority over placement
 * exhaustion and successful completion.</p>
 *
 * @see Game
 * @see GameState
 * @see GameMode
 */
// F04 - Represents the final outcome of a game session.

public enum GameOutcome {

    /**
     * An Adventure session has successfully completed
     * its configured objective.
     */
    ADVENTURE_VICTORY,

    /**
     * An Endless session has satisfied its existing
     * game completion conditions.
     */
    ENDLESS_VICTORY,

    /**
     * The snake has suffered a fatal collision.
     */
    GAME_OVER,

    /**
     * No suitable placement position remains available,
     * preventing the session from continuing normally.
     */
    PLACEMENT_EXHAUSTED;

    /**
     * Resolves the final outcome of a game session
     * using its current state and completion conditions.
     *
     * <p>Outcomes are resolved in the following order:</p>
     *
     * <ol>
     *     <li>Return an empty result if the session
     *         has not finished.</li>
     *     <li>Return game over if the snake is dead.</li>
     *     <li>Return placement exhaustion if no suitable
     *         placement position remains available.</li>
     *     <li>Return the corresponding game mode victory
     *         if the game completion condition is satisfied.</li>
     * </ol>
     *
     * <p>If the session is finished but none of the
     * recognised outcome conditions are satisfied,
     * an empty result is returned.</p>
     *
     * @param game the game model containing the selected
     *             mode and completion conditions
     * @param state the current lifecycle state of the session
     * @param snakeDead whether the snake has suffered
     *                  a fatal collision
     * @param placementExhausted whether suitable placement
     *                           positions have been exhausted
     * @return an optional containing the resolved outcome,
     *         or an empty optional if no outcome is applicable
     * @throws NullPointerException if the game or state is null
     */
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

    /**
     * Determines whether this outcome represents
     * successful completion of a game session.
     *
     * @return {@code true} for Adventure or Endless victory;
     *         otherwise {@code false}
     */
    public boolean isVictory() {

        return this == ADVENTURE_VICTORY
                || this == ENDLESS_VICTORY;
    }
}