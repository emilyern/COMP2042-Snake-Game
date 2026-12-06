package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;

// R13 - Immutable snapshot of gameplay event information.

/**
 * Represents an immutable snapshot of a gameplay notification.
 *
 * <p>Contains the event type and relevant gameplay state
 * at the time the notification is constructed.</p>
 *
 * <p>Coin metadata is required for coin collection events
 * and prohibited for all other event types.</p>
 *
 * <p>Using immutable event data prevents listeners from
 * directly modifying the published gameplay information.</p>
 *
 * @param type the type of gameplay notification
 * @param score the gameplay score captured by the event
 * @param coinType the collected coin type, or null for other events
 * @param state the gameplay lifecycle state
 * @param won whether the gameplay session has been won
 * @param dead whether the snake is dead
 *
 * @see GameEventType
 * @see GameEventPublisher
 * @see GameEventListener
 */
public record GameEvent(
        GameEventType type,
        int score,
        CoinType coinType,
        GameState state,
        boolean won,
        boolean dead) {

    /**
     * Constructs and validates a gameplay event snapshot.
     *
     * @param type the gameplay event type
     * @param score the captured gameplay score
     * @param coinType the collected coin type, when applicable
     * @param state the captured gameplay state
     * @param won whether gameplay has been won
     * @param dead whether the snake is dead
     * @throws NullPointerException if the event type or state
     *         is null, or if a coin collection event has no coin type
     * @throws IllegalArgumentException if coin metadata is supplied
     *         for an event other than coin collection
     */
    public GameEvent {

        Objects.requireNonNull(
                type,
                "Event type must not be null"
        );

        Objects.requireNonNull(
                state,
                "Game state must not be null"
        );

        if (type == GameEventType.COIN_COLLECTED) {

            Objects.requireNonNull(
                    coinType,
                    "Collected coin type must not be null"
            );

        } else if (coinType != null) {

            throw new IllegalArgumentException(
                    "Coin type is only valid for COIN_COLLECTED events"
            );
        }
    }
}