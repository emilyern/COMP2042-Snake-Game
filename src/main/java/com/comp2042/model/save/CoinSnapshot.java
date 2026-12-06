package com.comp2042.model.save;

import com.comp2042.model.GridPoint;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;

/**
 * F11 - Immutable position and type of the current coin.
 *
 * <p>Captures the information required to restore a coin
 * without generating a new random position or selecting
 * a different coin type.</p>
 *
 * <p>The graphical image and gameplay effect can be
 * reconstructed from the saved coin type, so they do
 * not need to be included in the snapshot.</p>
 *
 * @param position the saved grid position of the coin
 * @param type the saved coin type
 * @see GameSnapshot
 * @see CoinType
 * @see GridPoint
 */
public record CoinSnapshot(

        GridPoint position,

        CoinType type) {

    /**
     * Creates and validates an immutable coin snapshot.
     *
     * @param position the saved coin position
     * @param type the saved coin type
     * @throws NullPointerException if the position or type is null
     */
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