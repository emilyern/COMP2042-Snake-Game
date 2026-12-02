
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
}
