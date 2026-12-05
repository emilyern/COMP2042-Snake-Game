
package com.comp2042.audio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AudioManagerTest {

    private FakeAudioService audioService;

    private AudioManager manager;

    @BeforeEach
    void setUp() {

        audioService = new FakeAudioService();

        manager = new AudioManager(audioService);
    }

    // =====================================================
    // Constructor and initial state
    // =====================================================

    // Test 1

    @Test
    void shouldUseDefaultAudioSettings() {

        assertEquals(
                AudioSettings.defaults(),
                manager.getSettings()
        );
    }

    // Test 2

    @Test
    void shouldAcceptCustomAudioSettings() {

        AudioSettings customSettings =
                new AudioSettings(
                        false,
                        true,
                        0.3,
                        0.8
                );

        AudioManager customManager =
                new AudioManager(
                        audioService,
                        customSettings
                );

        assertEquals(
                customSettings,
                customManager.getSettings()
        );
    }

    // Test 3

    @Test
    void shouldRejectNullAudioService() {

        assertThrows(
                NullPointerException.class,
                () -> new AudioManager(null)
        );
    }

    // Test 4

    @Test
    void shouldRejectNullAudioSettings() {

        assertThrows(
                NullPointerException.class,
                () -> new AudioManager(
                        audioService,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> manager.applySettings(null)
        );
    }

    // Test 5

    @Test
    void shouldInitiallyHaveNoMusicOrPlaybackOperations() {

        assertTrue(
                manager.getCurrentTrack().isEmpty()
        );

        assertFalse(manager.isMusicStarted());

        assertFalse(manager.isMusicPaused());

        assertFalse(manager.isClosed());

        assertTrue(
                audioService
                        .getOperationHistory()
                        .isEmpty()
        );
    }

    // =====================================================
    // Sound effects
    // =====================================================

    // Test 6

    @Test
    void shouldPlaySoundEffectAtConfiguredVolume() {

        manager.playEffect(
                SoundEffect.NORMAL_COIN
        );

        assertEquals(
                List.of(
                        new FakeAudioService.EffectPlayback(
                                SoundEffect.NORMAL_COIN,
                                0.7
                        )
                ),
                audioService.getEffectHistory()
        );
    }

    // Test 7

    @Test
    void shouldSupportAllSoundEffects() {

        for (SoundEffect effect : SoundEffect.values()) {

            manager.playEffect(effect);
        }

        assertEquals(
                SoundEffect.values().length,
                audioService.getEffectHistory().size()
        );

        for (int index = 0;
             index < SoundEffect.values().length;
             index++) {

            assertEquals(
                    SoundEffect.values()[index],
                    audioService
                            .getEffectHistory()
                            .get(index)
                            .effect()
            );
        }
    }

    // Test 8

    @Test
    void shouldNotPlayDisabledSoundEffects() {

        manager.setSoundEffectsEnabled(false);

        manager.playEffect(
                SoundEffect.GOLD_COIN
        );

        assertTrue(
                audioService.getEffectHistory().isEmpty()
        );
    }

    // Test 9

    @Test
    void shouldNotPlayZeroVolumeSoundEffects() {

        manager.setSoundEffectsVolume(0.0);

        manager.playEffect(
                SoundEffect.POWER_UP
        );

        assertTrue(
                audioService.getEffectHistory().isEmpty()
        );
    }

    // Test 10

    @Test
    void shouldUseUpdatedSoundEffectsVolume() {

        manager.setSoundEffectsVolume(0.4);

        manager.playEffect(
                SoundEffect.SHIELD_HIT
        );

        assertEquals(
                0.4,
                audioService
                        .getEffectHistory()
                        .getFirst()
                        .volume()
        );
    }

    // Test 11

    @Test
    void disablingEffectsShouldStopActiveEffects() {

        manager.playEffect(
                SoundEffect.NORMAL_COIN
        );

        manager.setSoundEffectsEnabled(false);

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );

        manager.setSoundEffectsEnabled(false);

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // Test 12

    @Test
    void zeroEffectVolumeShouldStopActiveEffects() {

        manager.playEffect(
                SoundEffect.GOLD_COIN
        );

        manager.setSoundEffectsVolume(0.0);

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // Test 13

    @Test
    void reEnablingEffectsShouldPreserveSelectedVolume() {

        manager.setSoundEffectsVolume(0.9);

        manager.setSoundEffectsEnabled(false);

        manager.playEffect(
                SoundEffect.MENU_CLICK
        );

        assertTrue(
                audioService.getEffectHistory().isEmpty()
        );

        manager.setSoundEffectsEnabled(true);

        manager.playEffect(
                SoundEffect.MENU_CLICK
        );

        assertEquals(
                0.9,
                audioService
                        .getEffectHistory()
                        .getFirst()
                        .volume()
        );
    }

    // Test 14

    @Test
    void shouldRejectNullSoundEffect() {

        assertThrows(
                NullPointerException.class,
                () -> manager.playEffect(null)
        );
    }

    // Test 15

    @Test
    void shouldSupportExplicitEffectStop() {

        manager.stopEffects();

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // =====================================================
    // Background music selection
    // =====================================================

    // Test 16

    @Test
    void shouldStartMainMenuMusic() {

        manager.playMenuMusic();

        assertEquals(
                List.of(
                        new FakeAudioService.MusicPlayback(
                                MusicTrack.MAIN_MENU,
                                0.5
                        )
                ),
                audioService.getMusicHistory()
        );

        assertEquals(
                MusicTrack.MAIN_MENU,
                manager.getCurrentTrack().orElseThrow()
        );

        assertTrue(manager.isMusicStarted());

        assertFalse(manager.isMusicPaused());
    }

    // Test 17

    @Test
    void shouldStartGameplayMusic() {

        manager.playGameplayMusic();

        assertEquals(
                MusicTrack.GAMEPLAY,
                audioService.getCurrentTrack()
        );

        assertTrue(manager.isMusicStarted());
    }

    // Test 18

    @Test
    void shouldNotRestartSameMusicTrack() {

        manager.playMenuMusic();

        manager.playMenuMusic();

        manager.playMenuMusic();

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );

        assertEquals(
                0,
                audioService.getStopMusicCount()
        );
    }

    // Test 19

    @Test
    void shouldStopPreviousMusicBeforeSwitchingTracks() {

        manager.playMenuMusic();

        manager.playGameplayMusic();

        assertEquals(
                List.of(
                        "music:MAIN_MENU",
                        "stopMusic",
                        "music:GAMEPLAY"
                ),
                audioService.getOperationHistory()
        );

        assertEquals(
                MusicTrack.GAMEPLAY,
                audioService.getCurrentTrack()
        );
    }

    // Test 20

    @Test
    void shouldReturnToMenuMusicFromGameplay() {

        manager.playGameplayMusic();

        manager.playMenuMusic();

        assertEquals(
                MusicTrack.MAIN_MENU,
                manager.getCurrentTrack().orElseThrow()
        );

        assertEquals(
                2,
                audioService.getMusicHistory().size()
        );

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );
    }

    // Test 21

    @Test
    void shouldRejectNullMusicTrack() {

        assertThrows(
                NullPointerException.class,
                () -> manager.playMusic(null)
        );
    }

    // =====================================================
    // Music settings
    // =====================================================

    // Test 22

    @Test
    void disabledMusicShouldRememberSelectedTrack() {

        manager.setMusicEnabled(false);

        manager.playGameplayMusic();

        assertEquals(
                MusicTrack.GAMEPLAY,
                manager.getCurrentTrack().orElseThrow()
        );

        assertFalse(manager.isMusicStarted());

        assertTrue(
                audioService.getMusicHistory().isEmpty()
        );
    }

    // Test 23

    @Test
    void enablingMusicShouldStartRememberedTrack() {

        manager.setMusicEnabled(false);

        manager.playGameplayMusic();

        manager.setMusicEnabled(true);

        assertEquals(
                MusicTrack.GAMEPLAY,
                audioService.getCurrentTrack()
        );

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );

        assertTrue(manager.isMusicStarted());
    }

    // Test 24

    @Test
    void disablingMusicShouldStopPlayback() {

        manager.playMenuMusic();

        manager.setMusicEnabled(false);

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );

        assertFalse(manager.isMusicStarted());

        assertEquals(
                MusicTrack.MAIN_MENU,
                manager.getCurrentTrack().orElseThrow()
        );
    }

    // Test 25

    @Test
    void zeroMusicVolumeShouldPreventPlayback() {

        manager.setMusicVolume(0.0);

        manager.playMenuMusic();

        assertFalse(manager.isMusicStarted());

        assertTrue(
                audioService.getMusicHistory().isEmpty()
        );
    }

    // Test 26

    @Test
    void zeroMusicVolumeShouldStopExistingMusic() {

        manager.playGameplayMusic();

        manager.setMusicVolume(0.0);

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );

        assertFalse(manager.isMusicStarted());
    }

    // Test 27

    @Test
    void increasingMutedMusicVolumeShouldRestartTrack() {

        manager.playMenuMusic();

        manager.setMusicVolume(0.0);

        manager.setMusicVolume(0.6);

        assertTrue(manager.isMusicStarted());

        assertEquals(
                2,
                audioService.getMusicHistory().size()
        );

        assertEquals(
                0.6,
                audioService.getCurrentVolume()
        );
    }

    // Test 28

    @Test
    void volumeChangesShouldNotRestartCurrentMusic() {

        manager.playGameplayMusic();

        manager.setMusicVolume(0.8);

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );

        assertEquals(
                0,
                audioService.getStopMusicCount()
        );

        assertEquals(
                List.of(0.8),
                audioService.getVolumeHistory()
        );

        assertEquals(
                0.8,
                audioService.getCurrentVolume()
        );
    }

    // Test 29

    @Test
    void shouldRememberLatestTrackWhileMusicIsDisabled() {

        manager.setMusicEnabled(false);

        manager.playMenuMusic();

        manager.playGameplayMusic();

        manager.setMusicEnabled(true);

        assertEquals(
                List.of(
                        new FakeAudioService.MusicPlayback(
                                MusicTrack.GAMEPLAY,
                                0.5
                        )
                ),
                audioService.getMusicHistory()
        );
    }

    // Test 30

    @Test
    void identicalSettingsShouldNotRepeatAudioOperations() {

        manager.playMenuMusic();

        manager.applySettings(
                AudioSettings.defaults()
        );

        assertEquals(
                List.of("music:MAIN_MENU"),
                audioService.getOperationHistory()
        );
    }

    // =====================================================
    // Pause and resume
    // =====================================================

    // Test 31

    @Test
    void shouldPauseAndResumeExistingMusic() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        assertTrue(manager.isMusicPaused());

        assertTrue(audioService.isPaused());

        assertEquals(
                1,
                audioService.getPauseCount()
        );

        manager.resumeMusic();

        assertFalse(manager.isMusicPaused());

        assertFalse(audioService.isPaused());

        assertEquals(
                1,
                audioService.getResumeCount()
        );

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );
    }

    // Test 32

    @Test
    void repeatedPauseAndResumeShouldBeIdempotent() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.pauseMusic();

        manager.resumeMusic();

        manager.resumeMusic();

        assertEquals(
                1,
                audioService.getPauseCount()
        );

        assertEquals(
                1,
                audioService.getResumeCount()
        );
    }

    // Test 33

    @Test
    void pauseAndResumeWithoutSelectedTrackShouldBeSafe() {

        manager.pauseMusic();

        manager.resumeMusic();

        assertFalse(manager.isMusicPaused());

        assertTrue(
                audioService.getOperationHistory().isEmpty()
        );
    }

    // Test 34

    @Test
    void enablingMusicWhilePausedShouldNotStartPlayback() {

        manager.setMusicEnabled(false);

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.setMusicEnabled(true);

        assertTrue(manager.isMusicPaused());

        assertFalse(manager.isMusicStarted());

        assertTrue(
                audioService.getMusicHistory().isEmpty()
        );

        manager.resumeMusic();

        assertTrue(manager.isMusicStarted());

        assertEquals(
                MusicTrack.GAMEPLAY,
                audioService.getCurrentTrack()
        );
    }

    // Test 35

    @Test
    void disablingPausedMusicShouldPreservePauseState() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.setMusicEnabled(false);

        assertTrue(manager.isMusicPaused());

        assertFalse(manager.isMusicStarted());

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );

        manager.setMusicEnabled(true);

        assertFalse(manager.isMusicStarted());

        manager.resumeMusic();

        assertTrue(manager.isMusicStarted());

        assertFalse(manager.isMusicPaused());

        assertEquals(
                2,
                audioService.getMusicHistory().size()
        );
    }

    // Test 36

    @Test
    void resumingMutedMusicShouldNotStartPlayback() {

        manager.setMusicEnabled(false);

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.resumeMusic();

        assertFalse(manager.isMusicPaused());

        assertFalse(manager.isMusicStarted());

        assertTrue(
                audioService.getMusicHistory().isEmpty()
        );
    }

    // Test 37

    @Test
    void changingPausedMusicVolumeShouldNotResumePlayback() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.setMusicVolume(0.3);

        assertTrue(manager.isMusicPaused());

        assertTrue(audioService.isPaused());

        assertEquals(
                List.of(0.3),
                audioService.getVolumeHistory()
        );

        assertEquals(
                0,
                audioService.getResumeCount()
        );

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );
    }

    // Test 38

    @Test
    void switchingFromPausedGameplayToMenuShouldStartMenuMusic() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.playMenuMusic();

        assertFalse(manager.isMusicPaused());

        assertTrue(manager.isMusicStarted());

        assertEquals(
                MusicTrack.MAIN_MENU,
                audioService.getCurrentTrack()
        );

        assertEquals(
                List.of(
                        "music:GAMEPLAY",
                        "pause",
                        "stopMusic",
                        "music:MAIN_MENU"
                ),
                audioService.getOperationHistory()
        );
    }

    // Test 39

    @Test
    void repeatedTrackSelectionShouldNotResumePausedMusic() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.playGameplayMusic();

        assertTrue(manager.isMusicPaused());

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );

        assertEquals(
                0,
                audioService.getResumeCount()
        );
    }

    // =====================================================
    // Stop and reset
    // =====================================================

    // Test 40

    @Test
    void stoppingMusicShouldClearSelectedTrack() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.stopMusic();

        assertTrue(
                manager.getCurrentTrack().isEmpty()
        );

        assertFalse(manager.isMusicStarted());

        assertFalse(manager.isMusicPaused());

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );
    }

    // Test 41

    @Test
    void repeatedMusicStopsShouldBeIdempotent() {

        manager.playMenuMusic();

        manager.stopMusic();

        manager.stopMusic();

        manager.stopMusic();

        assertEquals(
                1,
                audioService.getStopMusicCount()
        );
    }

    // Test 42

    @Test
    void stoppedMusicShouldNotRestartAfterSettingsChange() {

        manager.playMenuMusic();

        manager.stopMusic();

        manager.setMusicEnabled(false);

        manager.setMusicEnabled(true);

        manager.setMusicVolume(0.8);

        assertTrue(
                manager.getCurrentTrack().isEmpty()
        );

        assertFalse(manager.isMusicStarted());

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );
    }

    // Test 43

    @Test
    void shouldAllowMusicRestartAfterExplicitStop() {

        manager.playGameplayMusic();

        manager.stopMusic();

        manager.playGameplayMusic();

        assertEquals(
                2,
                audioService.getMusicHistory().size()
        );

        assertTrue(manager.isMusicStarted());
    }

    // =====================================================
    // Independent audio controls
    // =====================================================

    // Test 44

    @Test
    void disablingMusicShouldNotDisableSoundEffects() {

        manager.playMenuMusic();

        manager.setMusicEnabled(false);

        manager.playEffect(
                SoundEffect.MENU_CLICK
        );

        assertEquals(
                1,
                audioService.getEffectHistory().size()
        );

        assertFalse(manager.isMusicStarted());

        assertTrue(
                manager.getSettings().soundEffectsEnabled()
        );
    }

    // Test 45

    @Test
    void disablingEffectsShouldNotStopMusic() {

        manager.playGameplayMusic();

        manager.setSoundEffectsEnabled(false);

        assertTrue(manager.isMusicStarted());

        assertEquals(
                0,
                audioService.getStopMusicCount()
        );

        assertEquals(
                MusicTrack.GAMEPLAY,
                audioService.getCurrentTrack()
        );
    }

    // Test 46

    @Test
    void pausedMusicShouldStillAllowMenuSoundEffects() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.playEffect(
                SoundEffect.MENU_CLICK
        );

        assertTrue(manager.isMusicPaused());

        assertEquals(
                1,
                audioService.getEffectHistory().size()
        );
    }

    // Test 47

    @Test
    void shouldRestoreDefaultSettings() {

        manager.setMusicEnabled(false);

        manager.setSoundEffectsEnabled(false);

        manager.setMusicVolume(0.2);

        manager.setSoundEffectsVolume(0.3);

        manager.playMenuMusic();

        manager.restoreDefaults();

        assertEquals(
                AudioSettings.defaults(),
                manager.getSettings()
        );

        assertTrue(manager.isMusicStarted());

        assertEquals(
                0.5,
                audioService.getCurrentVolume()
        );

        manager.playEffect(
                SoundEffect.NORMAL_COIN
        );

        assertEquals(
                0.7,
                audioService
                        .getEffectHistory()
                        .getFirst()
                        .volume()
        );
    }

    // Test 48

    @Test
    void invalidVolumesShouldNotModifyAudioSettings() {

        AudioSettings original =
                manager.getSettings();

        double[] invalidVolumes = {

                -0.1,

                1.1,

                Double.NaN,

                Double.POSITIVE_INFINITY,

                Double.NEGATIVE_INFINITY
        };

        for (double volume : invalidVolumes) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.setMusicVolume(volume)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.setSoundEffectsVolume(volume)
            );
        }

        assertEquals(
                original,
                manager.getSettings()
        );

        assertTrue(
                audioService.getOperationHistory().isEmpty()
        );
    }

    // =====================================================
    // Resource disposal
    // =====================================================

    // Test 49

    @Test
    void closingShouldReleaseAudioServiceAndClearState() {

        manager.playGameplayMusic();

        manager.pauseMusic();

        manager.close();

        assertTrue(manager.isClosed());

        assertTrue(audioService.isClosed());

        assertTrue(
                manager.getCurrentTrack().isEmpty()
        );

        assertFalse(manager.isMusicStarted());

        assertFalse(manager.isMusicPaused());

        assertNull(audioService.getCurrentTrack());

        assertEquals(
                1,
                audioService.getCloseCount()
        );
    }

    // Test 50

    @Test
    void closingManagerRepeatedlyShouldBeIdempotent() {

        manager.close();

        manager.close();

        manager.close();

        assertEquals(
                1,
                audioService.getCloseCount()
        );
    }

    // Test 51

    @Test
    void closedManagerShouldIgnorePlaybackRequests() {

        manager.close();

        manager.playMenuMusic();

        manager.playGameplayMusic();

        manager.playEffect(
                SoundEffect.NORMAL_COIN
        );

        manager.pauseMusic();

        manager.resumeMusic();

        manager.stopMusic();

        manager.stopEffects();

        assertEquals(
                List.of("close"),
                audioService.getOperationHistory()
        );
    }

    // Test 52

    @Test
    void closedManagerShouldIgnoreSettingsChanges() {

        AudioSettings original =
                manager.getSettings();

        manager.close();

        manager.setMusicEnabled(false);

        manager.setSoundEffectsEnabled(false);

        manager.setMusicVolume(0.2);

        manager.setSoundEffectsVolume(0.3);

        manager.restoreDefaults();

        assertEquals(
                original,
                manager.getSettings()
        );

        assertEquals(
                List.of("close"),
                audioService.getOperationHistory()
        );
    }

    // Test 53

    @Test
    void stoppingDisabledMusicShouldForgetRememberedTrack() {

        manager.setMusicEnabled(false);

        manager.playGameplayMusic();

        manager.stopMusic();

        manager.setMusicEnabled(true);

        assertTrue(
                manager.getCurrentTrack().isEmpty()
        );

        assertFalse(manager.isMusicStarted());

        assertTrue(
                audioService.getMusicHistory().isEmpty()
        );
    }

    // Test 54

    @Test
    void applyingCompleteSettingsShouldUpdateBothAudioChannels() {

        manager.playGameplayMusic();

        AudioSettings updated =
                new AudioSettings(
                        true,
                        false,
                        0.25,
                        0.9
                );

        manager.applySettings(updated);

        manager.playEffect(
                SoundEffect.GOLD_COIN
        );

        assertEquals(
                updated,
                manager.getSettings()
        );

        assertEquals(
                0.25,
                audioService.getCurrentVolume()
        );

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );

        assertTrue(
                audioService.getEffectHistory().isEmpty()
        );

        assertTrue(manager.isMusicStarted());

        assertEquals(
                1,
                audioService.getMusicHistory().size()
        );
    }

    // Test 55

    @Test
    void disablingMusicShouldPreserveItsConfiguredVolume() {

        manager.setMusicVolume(0.85);

        manager.playMenuMusic();

        manager.setMusicEnabled(false);

        assertEquals(
                0.85,
                manager.getSettings().musicVolume()
        );

        manager.setMusicEnabled(true);

        assertEquals(
                0.85,
                audioService.getCurrentVolume()
        );

        assertEquals(
                2,
                audioService.getMusicHistory().size()
        );
    }
}
