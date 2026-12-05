
package com.comp2042.model;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpInstructionsTest {

    private String description(
            InstructionTopic topic,
            String title) {

        return GameInstructions.getEntries(topic)
                .stream()
                .filter(entry ->
                        entry.title().equals(title))
                .findFirst()
                .orElseThrow()
                .description()
                .toLowerCase(Locale.ROOT);
    }

    private GameInstructions.Entry coinEntry(
            String name) {

        return GameInstructions
                .getEntries(InstructionTopic.POWER_UPS)
                .stream()
                .filter(entry ->
                        entry.title().startsWith(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void shouldDisplayAllSevenCoinTypes() {

        List<GameInstructions.Entry> entries =
                GameInstructions.getEntries(
                        InstructionTopic.POWER_UPS
                );

        assertEquals(
                CoinType.values().length,
                entries.size()
        );

        assertEquals(7, entries.size());
    }

    @Test
    void shieldShouldDescribeItsMarkerAndProtection() {

        GameInstructions.Entry shield =
                coinEntry("Shield");

        assertTrue(
                shield.title().contains("(S)")
        );

        assertTrue(
                shield.description().contains(
                        "one fatal collision"
                )
        );

        assertTrue(
                shield.description().contains(
                        "10 seconds"
                )
        );

        assertTrue(
                shield.description().contains(
                        "750 ms"
                )
        );

        assertTrue(
                shield.description().contains(
                        "without stacking protection"
                )
        );
    }

    @Test
    void slowMotionShouldDescribeItsMarkerAndReduction() {

        GameInstructions.Entry slowMotion =
                coinEntry("Slow Motion");

        assertTrue(
                slowMotion.title().contains("(M)")
        );

        assertTrue(
                slowMotion.description().contains("35%")
        );

        assertTrue(
                slowMotion.description().contains(
                        "8 seconds"
                )
        );

        assertTrue(
                slowMotion.description().contains(
                        "Replaces Rainbow"
                )
        );
    }

    @Test
    void rainbowShouldDescribeTimedSpeedBonus() {

        GameInstructions.Entry rainbow =
                coinEntry("Rainbow");

        assertTrue(
                rainbow.description().contains(
                        String.valueOf(
                                CoinType.RAINBOW_SPEED_BONUS
                        )
                )
        );

        assertTrue(
                rainbow.description().contains(
                        "6 seconds"
                )
        );

        assertTrue(
                rainbow.description().contains(
                        "refreshes its duration"
                )
        );

        assertTrue(
                rainbow.description().contains(
                        "Replaces Slow Motion"
                )
        );
    }

    @Test
    void ghostShouldDescribeWrappingAndLimitations() {

        GameInstructions.Entry ghost =
                coinEntry("Blue");

        assertTrue(
                ghost.description().contains(
                        "border wrapping"
                )
        );

        assertTrue(
                ghost.description().contains(
                        "8 seconds"
                )
        );

        assertTrue(
                ghost.description().contains(
                        "Does not protect against obstacles"
                )
        );

        assertTrue(
                ghost.description().contains(
                        "self-collision"
                )
        );
    }

    @Test
    void normalAndGoldShouldPreserveActiveEffects() {

        assertTrue(
                coinEntry("Normal")
                        .description()
                        .contains(
                                "Does not cancel active power-ups"
                        )
        );

        assertTrue(
                coinEntry("Gold")
                        .description()
                        .contains(
                                "Does not cancel active power-ups"
                        )
        );
    }

    @Test
    void instructionsShouldExplainPauseAndResumeTiming() {

        String timing = description(
                InstructionTopic.RULES,
                "Power-Up Timing"
        );

        assertTrue(
                timing.contains("active gameplay")
        );

        assertTrue(
                timing.contains("pause")
        );

        assertTrue(
                timing.contains("resume")
        );

        assertTrue(
                timing.contains("freeze")
        );

        String pauseControl = description(
                InstructionTopic.CONTROLS,
                "P"
        );

        assertTrue(
                pauseControl.contains("countdowns freeze")
        );
    }

    @Test
    void instructionsShouldExplainEffectInteractions() {

        String interactions = description(
                InstructionTopic.RULES,
                "Power-Up Interactions"
        );

        assertTrue(
                interactions.contains("rainbow")
        );

        assertTrue(
                interactions.contains("slow motion")
        );

        assertTrue(
                interactions.contains(
                        "cannot be active at the same time"
                )
        );

        assertTrue(
                interactions.contains("shield")
        );

        assertTrue(
                interactions.contains("ghost")
        );

        assertTrue(
                interactions.contains("coexist")
        );

        assertTrue(
                interactions.contains("without stacking")
        );
    }

    @Test
    void instructionsShouldExplainPowerUpHud() {

        String hud = description(
                InstructionTopic.RULES,
                "Power-Up HUD"
        );

        assertTrue(
                hud.contains("below the gameplay board")
        );

        assertTrue(
                hud.contains("remaining time")
        );

        assertTrue(
                hud.contains("progress bar")
        );

        assertTrue(
                hud.contains("expired or consumed")
        );
    }

    @Test
    void instructionsShouldExplainShieldRecovery() {

        String recovery = description(
                InstructionTopic.RULES,
                "Shield Recovery"
        );

        assertTrue(
                recovery.contains("one fatal collision")
        );

        assertTrue(
                recovery.contains("invalid cell")
        );

        assertTrue(
                recovery.contains("750 ms")
        );

        assertTrue(
                recovery.contains("safe direction")
        );
    }

    @Test
    void instructionsShouldExplainPowerUpAvailability() {

        String availability = description(
                InstructionTopic.RULES,
                "Power-Up Availability"
        );

        assertTrue(
                availability.contains(
                        "only normal coins"
                )
        );

        assertTrue(
                availability.contains("disabled")
        );

        assertTrue(
                availability.contains("silver coins")
        );

        assertTrue(
                availability.contains("obstacles")
        );
    }

    @Test
    void instructionsShouldExplainLifecycleCleanup() {

        String reset = description(
                InstructionTopic.RULES,
                "Power-Up Reset"
        );

        assertTrue(
                reset.contains("restarting")
        );

        assertTrue(
                reset.contains("completing a level")
        );

        assertTrue(
                reset.contains("game over")
        );

        assertTrue(
                reset.contains("victory")
        );

        assertTrue(
                reset.contains("clears all active power-ups")
        );

        assertTrue(
                reset.contains(
                        "never carry into the next level"
                )
        );
    }

    @Test
    void newCoinsShouldReuseNormalCoinArtwork() {

        String normalImage =
                coinEntry("Normal").imagePath();

        assertEquals(
                normalImage,
                coinEntry("Shield").imagePath()
        );

        assertEquals(
                normalImage,
                coinEntry("Slow Motion").imagePath()
        );
    }

    @Test
    void allCoinDescriptionsShouldRetainCorrectPoints() {

        List<GameInstructions.Entry> entries =
                GameInstructions.getEntries(
                        InstructionTopic.POWER_UPS
                );

        CoinType[] types =
                CoinType.values();

        for (int index = 0;
             index < types.length;
             index++) {

            assertTrue(
                    entries.get(index)
                            .title()
                            .contains(
                                    "+"
                                            + types[index].getPoints()
                                            + " points"
                            )
            );
        }
    }
}
