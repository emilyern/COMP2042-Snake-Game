package com.comp2042.audio;

import com.comp2042.event.GameEventType;
import com.comp2042.persistence.AudioSettingsRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class LoadedGameAudioTest {

    private FakeAudioService service;

    private ApplicationAudio audio;

    private AudioEventListener listener;

    private static final class MemoryRepository
            implements AudioSettingsRepository {

        private AudioSettings settings =
                AudioSettings.defaults();

        @Override
        public AudioSettings load() {

            return settings;
        }

        @Override
        public void save(AudioSettings settings) {

            this.settings = settings;
        }
    }

    @BeforeEach
    void setUp() {

        service = new FakeAudioService();

        audio = new ApplicationAudio(
                service,
                new MemoryRepository()
        );

        listener = new AudioEventListener(
                audio.getManager(),
                OptionalInt.of(100)
        );
    }

    @AfterEach
    void tearDown() {

        audio.close();
    }

    private long highScoreSoundCount() {

        return service.getEffectHistory()
                .stream()
                .filter(playback ->
                        playback.effect()
                                == SoundEffect.NEW_HIGH_SCORE
                )
                .count();
    }

    // Test 1

    @Test
    void loadingGameShouldStopMenuMusicWithoutStartingGameplay() {

        audio.showMenu();

        audio.playMenuClick();

        audio.showLoadedGameplayPaused();

        assertNull(
                service.getCurrentTrack()
        );

        assertFalse(
                audio.getManager().isMusicStarted()
        );

        assertEquals(
                1,
                service.getMusicHistory().size()
        );

        assertEquals(
                1,
                service.getStopMusicCount()
        );

        assertEquals(
                1,
                service.getStopEffectsCount()
        );
    }

    // Test 2

    @Test
    void resumingLoadedGameShouldStartGameplayMusicOnlyOnce() {

        audio.showMenu();

        audio.showLoadedGameplayPaused();

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        assertEquals(
                MusicTrack.GAMEPLAY,
                service.getCurrentTrack()
        );

        assertEquals(
                2,
                service.getMusicHistory().size()
        );

        assertTrue(
                audio.getManager().isMusicStarted()
        );

        assertFalse(
                audio.getManager().isMusicPaused()
        );
    }

    // Test 3

    @Test
    void loadedGameShouldRespectMutedAudioPreferences()
            throws IOException {

        AudioSettings muted =
                new AudioSettings(
                        false,
                        false,
                        0.25,
                        0.75
                );

        audio.saveSettings(muted);

        audio.showMenu();

        audio.showLoadedGameplayPaused();

        listener.restoreScoreBaseline(80);

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        listener.onScoreChanged(120);

        listener.onCoinCollected(
                com.comp2042.model.powerup.CoinType.NORMAL
        );

        assertTrue(
                service.getMusicHistory().isEmpty()
        );

        assertTrue(
                service.getEffectHistory().isEmpty()
        );

        assertEquals(
                muted,
                audio.getSettings()
        );
    }

    // Test 4

    @Test
    void returningFromPausedLoadedGameShouldRestoreMenuMusic() {

        audio.showMenu();

        audio.showLoadedGameplayPaused();

        listener.onGameDisposed();

        audio.onGameplayEvent(
                GameEventType.GAME_DISPOSED
        );

        audio.showMenu();

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );

        assertEquals(
                2,
                service.getMusicHistory().size()
        );
    }

    // Test 5

    @Test
    void restoringExistingHighScoreShouldNotReplayAchievement() {

        listener.restoreScoreBaseline(150);

        assertEquals(
                0L,
                highScoreSoundCount()
        );

        listener.onScoreChanged(150);

        listener.onScoreChanged(155);

        listener.onScoreChanged(170);

        assertEquals(
                0L,
                highScoreSoundCount()
        );
    }

    // Test 6

    @Test
    void loadedGameBelowHighScoreShouldStillEarnAchievement() {

        listener.restoreScoreBaseline(80);

        listener.onScoreChanged(90);

        assertEquals(
                0L,
                highScoreSoundCount()
        );

        listener.onScoreChanged(110);

        listener.onScoreChanged(120);

        assertEquals(
                1L,
                highScoreSoundCount()
        );
    }

    // Test 7

    @Test
    void restoredScoreEqualToHighScoreShouldAllowNewAchievement() {

        listener.restoreScoreBaseline(100);

        listener.onScoreChanged(100);

        assertEquals(
                0L,
                highScoreSoundCount()
        );

        listener.onScoreChanged(105);

        assertEquals(
                1L,
                highScoreSoundCount()
        );
    }

    // Test 8

    @Test
    void restartingShouldResetHighScoreSoundProtection() {

        listener.restoreScoreBaseline(150);

        listener.onScoreChanged(155);

        assertEquals(
                0L,
                highScoreSoundCount()
        );

        listener.onGameReset(
                OptionalInt.of(100)
        );

        listener.onScoreChanged(105);

        listener.onScoreChanged(110);

        assertEquals(
                1L,
                highScoreSoundCount()
        );
    }

    // Test 9

    @Test
    void shouldRejectInvalidOrInactiveRestoration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> listener.restoreScoreBaseline(-1)
        );

        listener.onGameFinished(true);

        assertThrows(
                IllegalStateException.class,
                () -> listener.restoreScoreBaseline(50)
        );

        listener.onGameDisposed();

        assertThrows(
                IllegalStateException.class,
                () -> listener.restoreScoreBaseline(50)
        );
    }
}