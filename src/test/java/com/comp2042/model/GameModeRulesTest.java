package com.comp2042.model.mode;

import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameModeRulesTest {

    // Test 1
    @Test
    void adventureShouldContinueBeforeTarget() {

        GameModeRules rules =
                new AdventureModeRules(10);

        assertFalse(
                rules.isCompleted(9, 398)
        );
    }

    // Test 2
    @Test
    void adventureShouldCompleteAtTarget() {

        GameModeRules rules =
                new AdventureModeRules(10);

        assertTrue(
                rules.isCompleted(10, 398)
        );
    }

    // Test 3
    @Test
    void adventureShouldRemainCompleteBeyondTarget() {

        GameModeRules rules =
                new AdventureModeRules(10);

        assertTrue(
                rules.isCompleted(15, 398)
        );
    }

    // Test 4
    @Test
    void adventureShouldRespectReducedBoardCapacity() {

        GameModeRules rules =
                new AdventureModeRules(10);

        assertFalse(
                rules.isCompleted(4, 5)
        );

        assertTrue(
                rules.isCompleted(5, 5)
        );
    }

    // Test 5
    @Test
    void endlessShouldContinueBeyondAdventureTarget() {

        GameModeRules rules =
                new EndlessModeRules();

        assertFalse(
                rules.isCompleted(10, 398)
        );

        assertFalse(
                rules.isCompleted(100, 398)
        );

        assertFalse(
                rules.isCompleted(397, 398)
        );
    }

    // Test 6
    @Test
    void endlessShouldCompleteWhenBoardIsFull() {

        GameModeRules rules =
                new EndlessModeRules();

        assertTrue(
                rules.isCompleted(398, 398)
        );
    }

    // Test 7
    @Test
    void factoryShouldSelectCorrectStrategy() {

        GameModeRules adventure =
                GameModeRulesFactory.create(
                        GameConfig.forMode(GameMode.ADVENTURE)
                );

        GameModeRules endless =
                GameModeRulesFactory.create(
                        GameConfig.forMode(GameMode.ENDLESS)
                );

        assertInstanceOf(
                AdventureModeRules.class,
                adventure
        );

        assertInstanceOf(
                EndlessModeRules.class,
                endless
        );
    }

    // Test 8
    @Test
    void adventureShouldRejectInvalidTarget() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AdventureModeRules(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AdventureModeRules(-1)
        );
    }

    // Test 9
    @Test
    void factoryShouldRejectNullConfiguration() {

        assertThrows(
                NullPointerException.class,
                () -> GameModeRulesFactory.create(null)
        );
    }
}