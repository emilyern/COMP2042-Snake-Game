
package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;

// R13 - Immutable snapshot of gameplay event information.
public record GameEvent(
        GameEventType type,
        int score,
        CoinType coinType,
        GameState state,
        boolean won,
        boolean dead) {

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
