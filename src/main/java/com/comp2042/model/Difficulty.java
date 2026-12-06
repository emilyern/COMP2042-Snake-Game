package com.comp2042.model;

/**
 * Defines the supported difficulty profiles for gameplay.
 *
 * <p>Each difficulty contains a legacy identification code,
 * a base movement rate and a border-wrapping setting.</p>
 *
 * <p>Centralising these properties in an enum provides
 * type-safe difficulty configuration and avoids duplicated
 * conditional logic throughout the application.</p>
 *
 * @see GameConfig
 * @see Game
 * @see GameMode
 */
public enum Difficulty {

    /**
     * Easy difficulty with a base movement rate of 8.5
     * and border wrapping enabled.
     */
    EASY('E', 8.5, true),

    /**
     * Normal difficulty with a base movement rate of 8.5
     * and border wrapping disabled.
     */
    NORMAL('N', 8.5, false),

    /**
     * Hard difficulty with a faster base movement rate
     * of 13.0 and border wrapping disabled.
     */
    HARD('H', 13.0, false);

    /** Legacy character used to identify the difficulty. */
    private final char code;

    /** Base movement rate associated with the difficulty. */
    private final double speed;

    /** Whether border wrapping is enabled by default. */
    private final boolean noBorder;

    /**
     * Creates a difficulty profile with its configured
     * movement rate and border behaviour.
     *
     * @param code the legacy difficulty identification code
     * @param speed the base movement rate
     * @param noBorder whether border wrapping is enabled
     */
    Difficulty(
            char code,
            double speed,
            boolean noBorder) {

        this.code = code;

        this.speed = speed;

        this.noBorder = noBorder;
    }

    /**
     * Returns the legacy identification code for
     * this difficulty.
     *
     * @return the difficulty code
     */
    public char getCode() {

        return code;
    }

    /**
     * Returns the base movement rate associated
     * with this difficulty.
     *
     * @return the configured movement rate
     */
    public double getSpeed() {

        return speed;
    }

    /**
     * Determines whether this difficulty allows
     * the snake to wrap around board boundaries by default.
     *
     * @return {@code true} if border wrapping is enabled;
     *         otherwise {@code false}
     */
    public boolean isNoBorder() {

        return noBorder;
    }

    /**
     * Converts a legacy character-based difficulty code
     * into its corresponding difficulty profile.
     *
     * <p>This method preserves compatibility with the
     * original character-based configuration while
     * allowing the rest of the application to use
     * type-safe difficulty values.</p>
     *
     * <p>Supported codes are {@code E}, {@code N}
     * and {@code H}. Codes are case-sensitive.</p>
     *
     * @param code the legacy difficulty identification code
     * @return the matching difficulty profile
     * @throws IllegalArgumentException if the supplied code
     *         does not represent a supported difficulty
     */
    // R08 - Preserve compatibility with legacy
    // character-based difficulty configuration.
    public static Difficulty fromCode(char code) {

        for (Difficulty difficulty : values()) {

            if (difficulty.getCode() == code) {

                return difficulty;
            }
        }

        // B11 - Preserve descriptive difficulty validation.
        throw new IllegalArgumentException(
                "Invalid difficulty: "
                        + code
                        + ". Expected E, N or H."
        );
    }
}