
package com.comp2042.audio;

import com.comp2042.event.GameEventType;
import com.comp2042.persistence.AudioSettingsRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationAudioTest {

    private FakeAudioService service;

    private MemoryRepository repository;

    private ApplicationAudio audio;

    private static final class MemoryRepository
            implements AudioSettingsRepository {

        private AudioSettings settings =
                AudioSettings.defaults();

        private int loadCount;

        private int saveCount;

        private boolean failLoad;

        private boolean failSave;

        private boolean denyAccess;

        @Override
        public AudioSettings load() throws IOException {

            loadCount++;

            if (denyAccess) {

                throw new SecurityException(
                        "Simulated access failure"
                );
            }

            if (failLoad) {

                throw new IOException(
                        "Simulated loading failure"
                );
            }

            return settings;
        }

        @Override
        public void save(AudioSettings settings)
                throws IOException {

            if (failSave) {

                throw new IOException(
                        "Simulated saving failure"
                );
            }

            this.settings = settings;

            saveCount++;
        }
    }

    @BeforeEach
    void setUp() {

        service = new FakeAudioService();

        repository = new MemoryRepository();

        audio = new ApplicationAudio(
                service,
                repository
        );
    }

    // =====================================================
    // Startup and persistence
    // =====================================================

    // Test 1

    @Test
    void shouldLoadSavedAudioPreferencesAtStartup() {

        AudioSettings saved =
                new AudioSettings(
                        false,
                        true,
                        0.25,
                        0.85
                );

        repository.settings = saved;

        ApplicationAudio reopened =
                new ApplicationAudio(
                        new FakeAudioService(),
                        repository
                );

        assertEquals(
                saved,
                reopened.getSettings()
        );

        assertEquals(
                2,
                repository.loadCount
        );

        assertEquals(
                0,
                repository.saveCount
        );
    }

    // Test 2

    @Test
    void startupShouldNotAutomaticallyWriteSettings() {

        assertEquals(
                AudioSettings.defaults(),
                audio.getSettings()
        );

        assertEquals(
                1,
                repository.loadCount
        );

        assertEquals(
                0,
                repository.saveCount
        );

        assertTrue(
                service.getOperationHistory().isEmpty()
        );
    }

    // Test 3

    @Test
    void loadingFailureShouldUseDefaultsWithoutOverwritingFile() {

        repository.failLoad = true;

        ApplicationAudio fallback =
                new ApplicationAudio(
                        new FakeAudioService(),
                        repository
                );

        assertEquals(
                AudioSettings.defaults(),
                fallback.getSettings()
        );

        assertEquals(
                0,
                repository.saveCount
        );
    }

    // Test 4

    @Test
    void deniedFileAccessShouldUseDefaultSettings() {

        repository.denyAccess = true;

        ApplicationAudio fallback =
                new ApplicationAudio(
                        new FakeAudioService(),
                        repository
                );

        assertEquals(
                AudioSettings.defaults(),
                fallback.getSettings()
        );

        assertEquals(
                0,
                repository.saveCount
        );
    }

    // Test 5

    @Test
    void savingSettingsShouldPersistAndApplyThem()
            throws IOException {

        audio.showMenu();

        AudioSettings updated =
                new AudioSettings(
                        true,
                        false,
                        0.25,
                        0.8
                );

        audio.saveSettings(updated);

        assertEquals(
                updated,
                repository.settings
        );

        assertEquals(
                updated,
                audio.getSettings()
        );

        assertEquals(
                1,
                repository.saveCount
        );

        assertEquals(
                0.25,
                service.getCurrentVolume()
        );

        assertEquals(
                1,
                service.getStopEffectsCount()
        );
    }

    // Test 6

    @Test
    void failedSaveShouldPreservePreviousPreferences() {

        AudioSettings previous =
                audio.getSettings();

        repository.failSave = true;

        audio.showMenu();

        assertThrows(
                IOException.class,
                () -> audio.saveSettings(
                        previous.withMusicEnabled(false)
                )
        );

        assertEquals(
                previous,
                audio.getSettings()
        );

        assertEquals(
                previous,
                repository.settings
        );

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );
    }

    // =====================================================
    // Menu music and button sounds
    // =====================================================

    // Test 7

    @Test
    void menuNavigationShouldNotRestartMusic() {

        audio.showMenu();

        audio.showMenu();

        audio.showMenu();

        assertEquals(
                List.of("music:MAIN_MENU"),
                service.getOperationHistory()
        );
    }

    // Test 8

    @Test
    void menuButtonShouldPlayClickSound() {

        audio.showMenu();

        audio.playMenuClick();

        assertEquals(
                List.of(
                        new FakeAudioService.EffectPlayback(
                                SoundEffect.MENU_CLICK,
                                0.7
                        )
                ),
                service.getEffectHistory()
        );

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );
    }

    // Test 9

    @Test
    void disabledEffectsShouldSuppressMenuClicks() {

        audio.getManager()
                .setSoundEffectsEnabled(false);

        audio.playMenuClick();

        assertTrue(
                service.getEffectHistory().isEmpty()
        );
    }

    // =====================================================
    // Music switching
    // =====================================================

    // Test 10

    @Test
    void gameplayShouldReplaceMenuMusicWithoutOverlap() {

        audio.showMenu();

        audio.showGameplay();

        assertEquals(
                List.of(
                        "music:MAIN_MENU",
                        "stopMusic",
                        "music:GAMEPLAY"
                ),
                service.getOperationHistory()
        );

        assertEquals(
                MusicTrack.GAMEPLAY,
                service.getCurrentTrack()
        );

        audio.showMenu();

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );

        assertEquals(
                2,
                service.getStopMusicCount()
        );
    }

    // =====================================================
    // Gameplay lifecycle events
    // =====================================================

    // Test 11

    @Test
    void gamePauseAndResumeShouldControlMusic() {

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.GAME_PAUSED
        );

        assertTrue(service.isPaused());

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        assertFalse(service.isPaused());

        assertEquals(
                1,
                service.getPauseCount()
        );

        assertEquals(
                1,
                service.getResumeCount()
        );

        assertEquals(
                1,
                service.getMusicHistory().size()
        );
    }

    // Test 12

    @Test
    void repeatedStartAndPauseEventsShouldNotDuplicatePlayback() {

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.GAME_STARTED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_STARTED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_PAUSED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_PAUSED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        assertEquals(
                1,
                service.getMusicHistory().size()
        );

        assertEquals(
                1,
                service.getPauseCount()
        );

        assertEquals(
                1,
                service.getResumeCount()
        );
    }

    // Test 13

    @Test
    void restartingGameShouldRestartGameplayMusic() {

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.GAME_PAUSED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_RESET
        );

        assertEquals(
                List.of(
                        "music:GAMEPLAY",
                        "pause",
                        "stopMusic",
                        "music:GAMEPLAY"
                ),
                service.getOperationHistory()
        );

        assertFalse(
                audio.getManager().isMusicPaused()
        );
    }

    // Test 14

    @Test
    void gameOverAndVictoryShouldStopGameplayMusic() {

        for (GameEventType outcome : List.of(
                GameEventType.GAME_OVER,
                GameEventType.GAME_WON)) {

            audio.showGameplay();

            audio.onGameplayEvent(outcome);

            assertTrue(
                    audio.getManager()
                            .getCurrentTrack()
                            .isEmpty()
            );

            assertNull(
                    service.getCurrentTrack()
            );

            assertFalse(
                    audio.getManager().isMusicStarted()
            );
        }

        assertEquals(
                2,
                service.getStopMusicCount()
        );
    }

    // Test 15

    @Test
    void obsoleteGameplayDisposalShouldNotStopMenuMusic() {

        audio.showGameplay();

        audio.showMenu();

        audio.onGameplayEvent(
                GameEventType.GAME_DISPOSED
        );

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );

        assertEquals(
                1,
                service.getStopMusicCount()
        );
    }

    // Test 16

    @Test
    void gameplayDisposalShouldStopGameplayMusic() {

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.GAME_DISPOSED
        );

        assertNull(
                service.getCurrentTrack()
        );

        assertEquals(
                1,
                service.getStopMusicCount()
        );

        assertFalse(
                audio.getManager().isClosed()
        );

        audio.showMenu();

        assertEquals(
                MusicTrack.MAIN_MENU,
                service.getCurrentTrack()
        );
    }

    // Test 17

    @Test
    void scoringAndPresentationEventsShouldNotChangeMusic() {

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.COIN_COLLECTED
        );

        audio.onGameplayEvent(
                GameEventType.SCORE_CHANGED
        );

        audio.onGameplayEvent(
                GameEventType.PRESENTATION_UPDATED
        );

        assertEquals(
                List.of("music:GAMEPLAY"),
                service.getOperationHistory()
        );
    }

    // Test 18

    @Test
    void savedDisabledMusicSettingShouldBeRespected()
            throws IOException {

        audio.saveSettings(
                AudioSettings.defaults()
                        .withMusicEnabled(false)
        );

        audio.showMenu();

        audio.showGameplay();

        audio.onGameplayEvent(
                GameEventType.GAME_PAUSED
        );

        audio.onGameplayEvent(
                GameEventType.GAME_RESUMED
        );

        assertTrue(
                service.getMusicHistory().isEmpty()
        );

        audio.saveSettings(
                audio.getSettings()
                        .withMusicEnabled(true)
        );

        assertEquals(
                MusicTrack.GAMEPLAY,
                service.getCurrentTrack()
        );
    }

    // =====================================================
    // Application shutdown and validation
    // =====================================================

    // Test 19

    @Test
    void closingApplicationShouldReleaseAudioOnlyOnce() {

        audio.showGameplay();

        audio.close();

        audio.close();

        audio.showMenu();

        audio.showGameplay();

        audio.playMenuClick();

        audio.onGameplayEvent(
                GameEventType.GAME_STARTED
        );

        assertEquals(
                1,
                service.getCloseCount()
        );

        assertTrue(
                service.isClosed()
        );

        assertTrue(
                audio.getManager().isClosed()
        );

        assertEquals(
                1,
                service.getMusicHistory().size()
        );

        assertTrue(
                service.getEffectHistory().isEmpty()
        );

        assertThrows(
                IllegalStateException.class,
                () -> audio.saveSettings(
                        AudioSettings.defaults()
                )
        );
    }

    // Test 20

    @Test
    void shouldRejectNullDependenciesAndEvents() {

        assertThrows(
                NullPointerException.class,
                () -> new ApplicationAudio(
                        null,
                        repository
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new ApplicationAudio(
                        service,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> audio.onGameplayEvent(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> audio.saveSettings(null)
        );
    }
}
