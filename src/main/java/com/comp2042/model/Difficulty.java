
package com.comp2042.model;

public enum Difficulty {

    EASY('E', 8.5, true),

    NORMAL('N', 8.5, false),

    HARD('H', 13.0, false);

    private final char code;

    private final double speed;

    private final boolean noBorder;

    Difficulty(
            char code,
            double speed,
            boolean noBorder) {

        this.code = code;

        this.speed = speed;

        this.noBorder = noBorder;
    }

    public char getCode() {

        return code;
    }

    public double getSpeed() {

        return speed;
    }

    public boolean isNoBorder() {

        return noBorder;
    }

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
