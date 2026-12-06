package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;

// F06 - Centralised timed power-up configuration.

/**
 * Defines the supported timed power-up effects.
 *
 * <p>Each type contains a display name, configured duration
 * and effect group. Effects belonging to the same group
 * are mutually exclusive when they are different types.</p>
 *
 * <p>Centralising these properties ensures that gameplay
 * timing, HUD presentation and saved-state validation
 * can use consistent power-up definitions.</p>
 *
 * @see PowerUpManager
 * @see ActivePowerUp
 * @see TimedPowerUpContext
 */
public enum PowerUpType {

    /** Movement-rate increase lasting six seconds. */
    RAINBOW(
            "Rainbow",
            Duration.ofSeconds(6),
            EffectGroup.SPEED
    ),

    /** Temporary border wrapping lasting eight seconds. */
    GHOST(
            "Ghost",
            Duration.ofSeconds(8),
            EffectGroup.BORDER_WRAPPING
    ),

    /** One-hit collision protection lasting up to ten seconds. */
    SHIELD(
            "Shield",
            Duration.ofSeconds(10),
            EffectGroup.COLLISION_PROTECTION
    ),

    /** Movement-rate reduction lasting eight seconds. */
    SLOW_MOTION(
            "Slow Motion",
            Duration.ofSeconds(8),
            EffectGroup.SPEED
    );

    // Slow Motion retains 65% of the original movement rate.

    /** Fraction of the base movement rate retained during Slow Motion. */
    public static final double SLOW_MOTION_SPEED_MULTIPLIER =
            0.65;

    // Effects within the same group cannot stack.

    /**
     * Categorises timed effects according to the gameplay
     * property that they modify.
     *
     * <p>Different effects in the same group cannot remain
     * active simultaneously.</p>
     */
    public enum EffectGroup {

        /** Effects modifying the movement rate. */
        SPEED,

        /** Effects modifying board boundary behaviour. */
        BORDER_WRAPPING,

        /** Effects providing collision protection. */
        COLLISION_PROTECTION
    }

    /** User-facing name displayed in the power-up HUD. */
    private final String displayName;

    /** Full activation duration of the effect. */
    private final Duration duration;

    /** Group used to determine effect conflicts. */
    private final EffectGroup group;

    /**
     * Defines a timed power-up's presentation and timing metadata.
     *
     * @param displayName the user-facing effect name
     * @param duration the full configured duration
     * @param group the effect compatibility group
     */
    PowerUpType(
            String displayName,
            Duration duration,
            EffectGroup group) {

        this.displayName = displayName;

        this.duration = duration;

        this.group = group;
    }

    /**
     * Returns the display name of the effect.
     *
     * @return the user-facing name
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the full configured effect duration.
     *
     * @return the duration of a newly activated effect
     */
    public Duration getDuration() {
        return duration;
    }

    /**
     * Returns the compatibility group of this effect.
     *
     * @return the effect group
     */
    public EffectGroup getGroup() {
        return group;
    }

    // F06 - Determine whether two different effects conflict.

    /**
     * Determines whether this effect conflicts with another effect.
     *
     * <p>A conflict exists when two different effect types
     * belong to the same group. An effect does not conflict
     * with itself because repeated activation refreshes
     * its remaining duration.</p>
     *
     * @param other the effect type to compare
     * @return {@code true} if the effects are mutually exclusive
     * @throws NullPointerException if the other type is null
     */
    public boolean conflictsWith(PowerUpType other) {

        Objects.requireNonNull(
                other,
                "Power-up type must not be null"
        );

        return this != other
                && group == other.group;
    }
}