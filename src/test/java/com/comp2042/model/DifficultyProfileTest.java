
package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyProfileTest {

    @Test
    void shouldPreserveEasyDifficultyProperties() {

        Difficulty difficulty = Difficulty.EASY;

        assertEquals('E', difficulty.getCode());

        assertEquals(
                8.5,
                difficulty.getSpeed(),
                0.0001
        );

        assertTrue(difficulty.isNoBorder());
    }

    @Test
    void shouldPreserveNormalDifficultyProperties() {

        Difficulty difficulty = Difficulty.NORMAL;

        assertEquals('N', difficulty.getCode());

        assertEquals(
                8.5,
                difficulty.getSpeed(),
                0.0001
        );

        assertFalse(difficulty.isNoBorder());
    }

    @Test
    void shouldPreserveHardDifficultyProperties() {

        Difficulty difficulty = Difficulty.HARD;

        assertEquals('H', difficulty.getCode());

        assertEquals(
                13.0,
                difficulty.getSpeed(),
                0.0001
        );

        assertFalse(difficulty.isNoBorder());
    }

    @Test
    void shouldConvertAllSupportedLegacyCodes() {

        assertSame(
                Difficulty.EASY,
                Difficulty.fromCode('E')
        );

        assertSame(
                Difficulty.NORMAL,
                Difficulty.fromCode('N')
        );

        assertSame(
                Difficulty.HARD,
                Difficulty.fromCode('H')
        );
    }

    @Test
    void shouldRejectUnsupportedDifficultyCode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> Difficulty.fromCode('X')
        );
    }

    @Test
    void shouldRejectLowercaseDifficultyCodes() {

        assertThrows(
                IllegalArgumentException.class,
                () -> Difficulty.fromCode('e')
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> Difficulty.fromCode('n')
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> Difficulty.fromCode('h')
        );
    }

    @Test
    void shouldIncludeInvalidCodeInExceptionMessage() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> Difficulty.fromCode('X')
                );

        assertEquals(
                "Invalid difficulty: X. Expected E, N or H.",
                exception.getMessage()
        );
    }

    @Test
    void shouldPreserveDifficultyDuringCodeRoundTrip() {

        for (Difficulty difficulty : Difficulty.values()) {

            assertSame(
                    difficulty,
                    Difficulty.fromCode(
                            difficulty.getCode()
                    )
            );
        }
    }
}
