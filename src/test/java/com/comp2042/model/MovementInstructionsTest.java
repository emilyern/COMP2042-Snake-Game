package com.comp2042.model;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F13 - Verifies instructions for the improved
 * movement controls and buffered directions.
 */
class MovementInstructionsTest {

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

    // Test 1 - Existing arrow controls remain available.

    @Test
    void shouldRetainArrowKeyInstructions() {

        String instructions =
                description(
                        InstructionTopic.CONTROLS,
                        "Arrow Keys"
                );

        assertTrue(instructions.contains("movement"));

        assertTrue(instructions.contains("start"));
    }

    // Test 2 - Explain WASD direction mapping.

    @Test
    void shouldExplainWasdMovementControls() {

        String instructions =
                description(
                        InstructionTopic.CONTROLS,
                        "WASD"
                );

        assertAll(

                () -> assertTrue(
                        instructions.contains("w to move up")
                ),

                () -> assertTrue(
                        instructions.contains("a to move left")
                ),

                () -> assertTrue(
                        instructions.contains("s to move down")
                ),

                () -> assertTrue(
                        instructions.contains("d to move right")
                ),

                () -> assertTrue(
                        instructions.contains("arrow keys")
                )
        );
    }

    // Test 3 - Explain the two-direction input buffer.

    @Test
    void shouldExplainBufferedMovement() {

        String instructions =
                description(
                        InstructionTopic.CONTROLS,
                        "Buffered Movement"
                );

        assertAll(

                () -> assertTrue(
                        instructions.contains("up to two")
                ),

                () -> assertTrue(
                        instructions.contains("input order")
                ),

                () -> assertTrue(
                        instructions.contains("per movement tick")
                ),

                () -> assertTrue(
                        instructions.contains("duplicate")
                ),

                () -> assertTrue(
                        instructions.contains("reverse")
                ),

                () -> assertTrue(
                        instructions.contains("buffer is full")
                )
        );
    }

    // Test 4 - Explain pause behaviour.

    @Test
    void shouldExplainBufferedMovementWhilePaused() {

        String instructions =
                description(
                        InstructionTopic.CONTROLS,
                        "P"
                );

        assertTrue(
                instructions.contains(
                        "buffered directions are preserved"
                )
        );

        assertTrue(
                instructions.contains(
                        "new movement inputs are ignored"
                )
        );
    }

    // Test 5 - Restart clears queued inputs.

    @Test
    void shouldExplainBufferReset() {

        String instructions =
                description(
                        InstructionTopic.CONTROLS,
                        "TAB"
                );

        assertTrue(
                instructions.contains(
                        "clears all buffered movement inputs"
                )
        );
    }

    // Test 6 - Invalid direction reversal.

    @Test
    void shouldExplainDirectionRestrictions() {

        String instructions =
                description(
                        InstructionTopic.RULES,
                        "Direction Restrictions"
                );

        assertTrue(
                instructions.contains("180-degree turns")
        );

        assertTrue(
                instructions.contains("queued direction")
        );
    }

    // Test 7 - Shield clears unsafe movement inputs.

    @Test
    void shouldExplainShieldRecoveryBufferBehaviour() {

        String instructions =
                description(
                        InstructionTopic.RULES,
                        "Shield Recovery"
                );

        assertTrue(
                instructions.contains(
                        "unsafe buffered directions are cleared"
                )
        );
    }

    // Test 8 - Save buffered directions.

    @Test
    void shouldExplainBufferedMovementPersistence() {

        String instructions =
                description(
                        InstructionTopic.RULES,
                        "Save Game"
                );

        assertTrue(
                instructions.contains(
                        "buffered movement directions are also saved"
                )
        );
    }

    // Test 9 - Restore buffered directions.

    @Test
    void shouldExplainBufferedMovementRestoration() {

        String instructions =
                description(
                        InstructionTopic.RULES,
                        "Continue Game"
                );

        assertTrue(
                instructions.contains(
                        "buffered movement directions are restored"
                )
        );

        assertTrue(
                instructions.contains("original order")
        );

        assertTrue(
                instructions.contains("paused")
        );
    }

    // Test 10 - Avoid duplicate instruction entries.

    @Test
    void shouldNotContainDuplicateControlTitles() {

        var entries =
                GameInstructions.getEntries(
                        InstructionTopic.CONTROLS
                );

        long uniqueTitles = entries.stream()
                .map(GameInstructions.Entry::title)
                .distinct()
                .count();

        assertEquals(
                entries.size(),
                uniqueTitles
        );
    }
}