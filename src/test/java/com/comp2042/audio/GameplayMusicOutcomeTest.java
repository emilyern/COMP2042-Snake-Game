
package com.comp2042.audio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class GameplayMusicOutcomeTest {

    private FakeAudioService service;

    private AudioManager manager;

    private AudioEventListener listener;

    @BeforeEach
    void setUp() {

        service = new FakeAudioService();

        manager = new AudioManager(service);

        listener = new AudioEventListener(
                manager,
                OptionalInt.of(100)
        );
    }

    // Test 1

    @Test
    void gameOverShouldStopMusicBeforePlayingOutcomeSound() {

        manager.playGameplayMusic();

        listener.onGameFinished(false);

        assertEquals(
                List.of(
                        "music:GAMEPLAY",
                        "stopMusic",
                        "effect:GAME_OVER"
                ),
                service.getOperationHistory()
        );
    }

    // Test 2

    @Test
    void victoryShouldStopMusicBeforePlayingVictorySound() {

        manager.playGameplayMusic();

        listener.onGameFinished(true);

        assertEquals(
                List.of(
                        "music:GAMEPLAY",
                        "stopMusic",
                        "effect:VICTORY"
                ),
                service.getOperationHistory()
        );
    }

    // Test 3

    @Test
    void repeatedCompletionShouldNotRepeatAudioOperations() {

        manager.playGameplayMusic();

        listener.onGameFinished(true);

        listener.onGameFinished(true);

        listener.onGameFinished(false);

        assertEquals(
                1,
                service.getStopMusicCount()
        );

        assertEquals(
                1,
                service.getEffectHistory().size()
        );
    }

    // Test 4

    @Test
    void gameplayDisposalShouldStopMusicAndEffects() {

        manager.playGameplayMusic();

        listener.onGameDisposed();

        listener.onGameDisposed();

        assertEquals(
                List.of(
                        "music:GAMEPLAY",
                        "stopMusic",
                        "stopEffects"
                ),
                service.getOperationHistory()
        );

        assertFalse(manager.isClosed());
    }

    // Test 5

    @Test
    void obsoleteSessionDisposalShouldPreserveMenuMusic() {

        manager.playGameplayMusic();

        manager.playMenuMusic();

        listener.onGameDisposed();

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );

        assertEquals(
                1,
                service.getStopMusicCount()
        );

        assertFalse(manager.isClosed());
    }
}
