
package com.comp2042.model.powerup;

import java.time.Duration;
import java.util.Objects;

// F06 - Centralised timed power-up configuration.

public enum PowerUpType {

    RAINBOW(
            "Rainbow",
            Duration.ofSeconds(6),
            EffectGroup.SPEED
    ),

    GHOST(
            "Ghost",
            Duration.ofSeconds(8),
            EffectGroup.BORDER_WRAPPING
    ),

    SHIELD(
            "Shield",
            Duration.ofSeconds(10),
            EffectGroup.COLLISION_PROTECTION
    ),

    SLOW_MOTION(
            "Slow Motion",
            Duration.ofSeconds(8),
            EffectGroup.SPEED
    );

    // Slow Motion retains 65% of the original movement rate.

    public static final double SLOW_MOTION_SPEED_MULTIPLIER =
            0.65;

    // Effects within the same group cannot stack.

    public enum EffectGroup {

        SPEED,

        BORDER_WRAPPING,

        COLLISION_PROTECTION
    }

    private final String displayName;

    private final Duration duration;

    private final EffectGroup group;

    PowerUpType(
            String displayName,
            Duration duration,
            EffectGroup group) {

        this.displayName = displayName;

        this.duration = duration;

        this.group = group;
    }

    public String getDisplayName() {

        return displayName;
    }

    public Duration getDuration() {

        return duration;
    }

    public EffectGroup getGroup() {

        return group;
    }

    // F06 - Determine whether two different effects conflict.

    public boolean conflictsWith(PowerUpType other) {

        Objects.requireNonNull(
                other,
                "Power-up type must not be null"
        );

        return this != other
                && group == other.group;
    }
}
