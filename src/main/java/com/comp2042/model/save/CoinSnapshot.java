
package com.comp2042.model.save;

import com.comp2042.model.GridPoint;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;

/**
 * F11 - Immutable position and type of the current coin.
 */
public record CoinSnapshot(

        GridPoint position,

        CoinType type) {

    public CoinSnapshot {

        Objects.requireNonNull(
                position,
                "Coin position must not be null"
        );

        Objects.requireNonNull(
                type,
                "Coin type must not be null"
        );
    }
}
