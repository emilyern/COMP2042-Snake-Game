
package com.comp2042.controller;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameLoopTest {

    // B14 - Exit-to-menu animation leak

    private static class LoopRecorder {

        int playCalls;
        int pauseCalls;
        int stopCalls;
        int navigationCalls;

        final List<String> events = new ArrayList<>();

        final PlaybackControl control =
                new PlaybackControl(
                        () -> {
                            playCalls++;
                            events.add("play");
                        },
                        () -> {
                            pauseCalls++;
                            events.add("pause");
                        },
                        () -> {
                            stopCalls++;
                            events.add("stop");
                        }
                );

        void navigateToMenu() {

            navigationCalls++;

            events.add("navigate");
        }

        void exit() {

            control.onExit(this::navigateToMenu);
        }
    }

    @Test
    void shouldStopAnimationWhenExitingRunningGame() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();

        assertEquals(
                1,
                recorder.stopCalls,
                "Running animation must stop before exiting"
        );

        assertEquals(1, recorder.navigationCalls);
    }

    @Test
    void shouldStopAnimationWhenExitingPausedGame() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        recorder.exit();

        assertEquals(1, recorder.pauseCalls);

        assertEquals(
                1,
                recorder.stopCalls,
                "Paused animation must be terminated on exit"
        );

        assertEquals(1, recorder.navigationCalls);
    }

    @Test
    void shouldDisposeGameBeforeGameplayStarts() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.exit();

        assertEquals(0, recorder.playCalls);
        assertEquals(1, recorder.stopCalls);
        assertEquals(1, recorder.navigationCalls);
    }

    @Test
    void shouldPreventDuplicateExitOperations() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();
        recorder.exit();
        recorder.exit();

        assertEquals(
                1,
                recorder.stopCalls,
                "Disposal must occur only once"
        );

        assertEquals(
                1,
                recorder.navigationCalls,
                "Menu navigation must occur only once"
        );
    }

    @Test
    void shouldIgnoreArrowInputAfterDisposal() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();

        assertFalse(
                recorder.control.onArrow(false),
                "Disposed sessions must reject direction input"
        );

        assertEquals(1, recorder.playCalls);
    }

    @Test
    void shouldPreventResumingDisposedPausedGame() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        recorder.exit();

        recorder.control.onPauseKey(false);

        assertEquals(
                1,
                recorder.playCalls,
                "Disposed sessions must not resume"
        );

        assertEquals(1, recorder.pauseCalls);
    }

    @Test
    void shouldNotReactivateDisposedSessionThroughReset() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();

        recorder.control.reset();

        assertFalse(
                recorder.control.onArrow(false),
                "Reset must not reactivate a disposed session"
        );

        assertEquals(1, recorder.playCalls);
        assertEquals(1, recorder.stopCalls);
    }

    @Test
    void shouldAllowIndependentNewGameSession() {

        LoopRecorder oldSession = new LoopRecorder();

        oldSession.control.onArrow(false);

        oldSession.exit();

        LoopRecorder newSession = new LoopRecorder();

        assertTrue(newSession.control.onArrow(false));

        assertEquals(1, newSession.playCalls);
        assertEquals(0, newSession.pauseCalls);
        assertEquals(0, newSession.stopCalls);

        assertEquals(1, oldSession.playCalls);
    }

    @Test
    void shouldStopAnimationBeforeNavigatingToMenu() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();

        assertEquals(
                List.of("play", "stop", "navigate"),
                recorder.events,
                "Animation must stop before menu navigation"
        );
    }

// B15 - Game Over animation loop

    @Test
    void shouldStopAnimationWhenGameFinishes() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        assertTrue(recorder.control.checkFinished(true));

        assertEquals(
                1,
                recorder.stopCalls,
                "Animation must stop when gameplay finishes"
        );
    }

    @Test
    void shouldCompleteWinningDisplayBeforeStoppingAnimation() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.completeTick(
                () -> recorder.events.add("winDisplay"),
                () -> true
        );

        assertEquals(
                List.of("play", "winDisplay", "stop"),
                recorder.events,
                "Winning display must update before termination"
        );
    }

    @Test
    void shouldPreventDuplicateFinishOperations() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.checkFinished(true);
        recorder.control.checkFinished(true);
        recorder.control.checkFinished(true);

        assertEquals(
                1,
                recorder.stopCalls,
                "Animation termination must occur only once"
        );
    }

    @Test
    void shouldIgnoreArrowInputAfterFinishing() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.checkFinished(true);

        assertFalse(
                recorder.control.onArrow(false),
                "Finished state must reject gameplay input"
        );

        assertEquals(1, recorder.playCalls);
    }

    @Test
    void shouldIgnorePauseKeyAfterFinishing() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.checkFinished(true);

        recorder.control.onPauseKey(false);

        assertEquals(1, recorder.playCalls);
        assertEquals(0, recorder.pauseCalls);
    }

    @Test
    void shouldAllowRestartAfterResettingFinishedGame() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.checkFinished(true);

        recorder.control.reset();

        // Pressing P before starting must have no effect.
        recorder.control.onPauseKey(false);

        assertEquals(1, recorder.playCalls);

        // Starting a new game must still be possible.
        assertTrue(recorder.control.onArrow(false));

        assertEquals(2, recorder.playCalls);
    }

    @Test
    void shouldAllowDisposalOfFinishedGame() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.checkFinished(true);

        recorder.exit();

        assertEquals(1, recorder.navigationCalls);

        assertTrue(recorder.control.isDisposed());

        assertFalse(recorder.control.onArrow(false));

        assertEquals(
                List.of("play", "stop", "stop", "navigate"),
                recorder.events
        );
    }

    @Test
    void shouldNotReactivateDisposedGameThroughFinishOperation() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.exit();

        recorder.control.checkFinished(true);

        assertTrue(recorder.control.isDisposed());

        assertEquals(1, recorder.stopCalls);

        assertFalse(recorder.control.onArrow(false));
    }

    @Test
    void shouldNotStopAnimationWhileGameIsUnfinished() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        assertFalse(recorder.control.checkFinished(false));

        assertEquals(1, recorder.playCalls);
        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldCompleteNormalMovementTickWithoutStoppingAnimation() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.completeTick(
                () -> recorder.events.add("display"),
                () -> false
        );

        assertEquals(
                List.of("play", "display"),
                recorder.events
        );

        assertEquals(0, recorder.stopCalls);
    }

    @Test
    void shouldPreventResumingPausedGameAfterFinishing() {

        LoopRecorder recorder = new LoopRecorder();

        recorder.control.onArrow(false);

        recorder.control.onPauseKey(false);

        recorder.control.checkFinished(true);

        recorder.control.onPauseKey(false);

        assertEquals(
                1,
                recorder.playCalls,
                "Finished games must not resume"
        );

        assertEquals(1, recorder.pauseCalls);
        assertEquals(1, recorder.stopCalls);
    }

}
