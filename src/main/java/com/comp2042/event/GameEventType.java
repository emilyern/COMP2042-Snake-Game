package com.comp2042.event;

/**
 * Defines the supported gameplay notification types.
 *
 * <p>Includes presentation updates, score changes,
 * coin collection and gameplay lifecycle transitions.</p>
 *
 * <p>Using an enumeration provides type-safe event
 * identification and allows observers to subscribe
 * only to the notifications they require.</p>
 *
 * @see GameEvent
 * @see GameEventDispatcher
 * @see GameEventPublisher
 */
public enum GameEventType {

    /** Indicates that gameplay presentation requires an update. */
    PRESENTATION_UPDATED,

    /** Indicates that the snake has collected a coin. */
    COIN_COLLECTED,

    /** Indicates that the gameplay score has changed. */
    SCORE_CHANGED,

    /** Indicates that a ready gameplay session has started. */
    GAME_STARTED,

    /** Indicates that active gameplay has been paused. */
    GAME_PAUSED,

    /** Indicates that paused gameplay has resumed. */
    GAME_RESUMED,

    /** Indicates that gameplay has ended unsuccessfully. */
    GAME_OVER,

    /** Indicates that gameplay has been won. */
    GAME_WON,

    /** Indicates that gameplay has been reset. */
    GAME_RESET,

    /** Indicates that a gameplay session has been disposed. */
    GAME_DISPOSED
}