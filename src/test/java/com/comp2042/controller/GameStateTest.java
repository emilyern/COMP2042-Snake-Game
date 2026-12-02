
package com.comp2042.controller;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    @Test
    void shouldUpdateDisplayWhenGameIsWon() {

        AtomicBoolean displayUpdated = new AtomicBoolean(false);

        GameController.finishMovementTick(
                true,
                () -> {},
                () -> true,
                () -> {},
                () -> displayUpdated.set(true)
        );

        assertTrue(displayUpdated.get(),
                "Winning message and final score must be updated");
    }

    @Test
    void shouldDrawFinalBoardWhenGameIsWon() {

        AtomicBoolean boardDrawn = new AtomicBoolean(false);

        GameController.finishMovementTick(
                true,
                () -> {},
                () -> false,
                () -> boardDrawn.set(true),
                () -> {}
        );

        assertTrue(boardDrawn.get(),
                "The final game board must be drawn after winning");
    }

    @Test
    void shouldCompleteNormalMovementTick() {

        List<String> actions = new ArrayList<>();

        GameController.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> true,
                () -> actions.add("drawBoard"),
                () -> actions.add("updateDisplay")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "drawBoard",
                        "updateDisplay"
                ),
                actions
        );
    }

    @Test
    void shouldUpdateDisplayWhenBoardDrawingIsSkipped() {

        List<String> actions = new ArrayList<>();

        GameController.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> false,
                () -> actions.add("drawBoard"),
                () -> actions.add("updateDisplay")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "updateDisplay"
                ),
                actions
        );
    }

// B13 - Pause and resume behaviour

    private static class PlaybackRecorder {

        int playCalls;
        int pauseCalls;
        int stopCalls;

        final PlaybackControl control =
                new PlaybackControl(
                        () -> playCalls++,
                        () -> pauseCalls++,
                        () -> stopCalls++
                );
    }

    @Test
    void shouldStartGameplayWithFirstArrowKey() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        assertTrue(recorder.control.onArrow(false));

        assertEquals(1, recorder.playCalls);
        assertEquals(0, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldNotStartOrStopGameWhenPressingPBeforeStart() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onPauseKey(false);

        assertEquals(0, recorder.playCalls);
        assertEquals(0, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldPauseRunningGameWithoutStoppingAnimation() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        assertEquals(1, recorder.playCalls);
        assertEquals(1, recorder.pauseCalls);

        assertEquals(
                0,
                recorder.stopCalls,
                "Pausing must preserve animation progress"
        );
    }

    @Test
    void shouldResumeGameWhenPressingPAgain() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);
        recorder.control.onPauseKey(false);

        assertEquals(2, recorder.playCalls);
        assertEquals(1, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldIgnoreArrowInputWhilePaused() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        boolean accepted =
                recorder.control.onArrow(false);

        assertFalse(
                accepted,
                "Arrow input must be ignored while paused"
        );

        assertEquals(
                1,
                recorder.playCalls,
                "Arrow input must not resume gameplay"
        );
    }

    @Test
    void shouldResetPausedGameToReadyState() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        recorder.control.reset();

        assertEquals(1, recorder.stopCalls);

        // Pressing P after reset must not start gameplay.
        recorder.control.onPauseKey(false);

        assertEquals(1, recorder.playCalls);
        assertEquals(1, recorder.pauseCalls);
        assertEquals(1, recorder.stopCalls);

        // First arrow after reset starts the new game.
        assertTrue(recorder.control.onArrow(false));

        assertEquals(2, recorder.playCalls);
    }

    @Test
    void shouldIgnoreArrowInputWhenGameIsFinished() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        assertFalse(recorder.control.onArrow(true));

        assertEquals(0, recorder.playCalls);
        assertEquals(0, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldIgnorePauseKeyWhenGameIsFinished() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(true);

        assertEquals(1, recorder.playCalls);
        assertEquals(0, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldNotResumePausedGameAfterGameFinishes() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        recorder.control.onPauseKey(true);

        assertEquals(1, recorder.playCalls);
        assertEquals(1, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldSupportRepeatedPauseAndResumeOperations() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        for (int i = 0; i < 3; i++) {

            recorder.control.onPauseKey(false);
            recorder.control.onPauseKey(false);
        }

        assertEquals(4, recorder.playCalls);
        assertEquals(3, recorder.pauseCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldAcceptDirectionInputWithoutRestartingRunningGame() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        assertTrue(recorder.control.onArrow(false));
        assertTrue(recorder.control.onArrow(false));
        assertTrue(recorder.control.onArrow(false));

        assertEquals(
                1,
                recorder.playCalls,
                "Direction input must not repeatedly start animation"
        );
    }

    @Test
    void shouldStopAnimationWhenResettingGame() {

        PlaybackRecorder recorder =
                new PlaybackRecorder();

        recorder.control.onArrow(false);

        recorder.control.reset();

        assertEquals(1, recorder.stopCalls);
        assertEquals(1, recorder.playCalls);
    }

}
