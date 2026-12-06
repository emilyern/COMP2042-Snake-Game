package com.comp2042.model;

/**
 * Represents the possible lifecycle states of a game session.
 *
 * <p>Using explicit state values allows session behaviour
 * to be controlled consistently without relying on several
 * independent Boolean flags.</p>
 *
 * <p>Valid transitions between these states are managed
 * by {@link GameStateMachine}.</p>
 *
 * @see GameStateMachine
 * @see GameOutcome
 */
public enum GameState {

    /**
     * The session is initialised and ready to start,
     * but active gameplay has not yet begun.
     */
    READY,

    /**
     * The session is actively running and gameplay
     * movement is permitted.
     */
    RUNNING,

    /**
     * The session is temporarily suspended and may
     * subsequently be resumed.
     */
    PAUSED,

    /**
     * The session has reached a terminal gameplay outcome.
     */
    FINISHED,

    /**
     * The session has been disposed of and is no longer
     * available for normal gameplay operations.
     */
    DISPOSED
}