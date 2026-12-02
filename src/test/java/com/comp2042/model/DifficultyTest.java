
package com.comp2042.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyTest {

    // B11 - Difficulty validation

    @Test
    void shouldSetCorrectEasyDifficultySpeed() {

        Game game = new Game(20, 20, true, 'E');

        assertEquals(8.5, game.getSpeed(), 0.0001);
    }

    @Test
    void shouldDisableBorderCollisionInEasyDifficulty() {

        Game game = new Game(20, 20, true, 'E');

        assertTrue(game.isNoBorder());
    }

    @Test
    void shouldSetCorrectNormalDifficultySpeed() {

        Game game = new Game(20, 20, true, 'N');

        assertEquals(8.5, game.getSpeed(), 0.0001);
    }

    @Test
    void shouldEnableBorderCollisionInNormalDifficulty() {

        Game game = new Game(20, 20, true, 'N');

        assertFalse(game.isNoBorder());
    }

    @Test
    void shouldSetCorrectHardDifficultySpeed() {

        Game game = new Game(20, 20, true, 'H');

        assertEquals(13.0, game.getSpeed(), 0.0001);
    }

    @Test
    void shouldEnableBorderCollisionInHardDifficulty() {

        Game game = new Game(20, 20, true, 'H');

        assertFalse(game.isNoBorder());
    }

    @ParameterizedTest
    @ValueSource(chars = {'X', 'A', 'Z'})
    void shouldRejectUnsupportedAlphabeticDifficulty(
            char difficulty) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(20, 20, true, difficulty)
        );
    }

    @ParameterizedTest
    @ValueSource(chars = {'0', '1', '9'})
    void shouldRejectNumericDifficulty(
            char difficulty) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(20, 20, true, difficulty)
        );
    }

    @ParameterizedTest
    @ValueSource(chars = {' ', '\t', '\n'})
    void shouldRejectWhitespaceDifficulty(
            char difficulty) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(20, 20, true, difficulty)
        );
    }

    @ParameterizedTest
    @ValueSource(chars = {'e', 'n', 'h'})
    void shouldRejectUnsupportedLowercaseDifficulty(
            char difficulty) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Game(20, 20, true, difficulty)
        );
    }

    @Test
    void shouldProvideMeaningfulValidationMessage() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Game(20, 20, true, 'X')
        );

        assertNotNull(exception.getMessage());

        assertTrue(
                exception.getMessage().contains("X"),
                "Validation message should identify the invalid difficulty"
        );
    }

    @ParameterizedTest
    @ValueSource(chars = {'E', 'N', 'H'})
    void shouldPreserveEnabledPowerUpConfiguration(
            char difficulty) {

        Game game = new Game(
                20, 20, true, difficulty
        );

        assertTrue(game.isPowerUp());
    }

    @ParameterizedTest
    @ValueSource(chars = {'E', 'N', 'H'})
    void shouldPreserveDisabledPowerUpConfiguration(
            char difficulty) {

        Game game = new Game(
                20, 20, false, difficulty
        );

        assertFalse(game.isPowerUp());
    }
}
