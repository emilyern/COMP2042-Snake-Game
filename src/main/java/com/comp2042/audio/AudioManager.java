
package com.comp2042.audio;

import java.util.Objects;
import java.util.Optional;

/**
 * F10 - Coordinates sound effects, background music
 * and audio configuration.
 *
 * The manager is independent of JavaFX media classes.
 * Production playback is performed through AudioService.
 */
public final class AudioManager implements AutoCloseable {

    private final AudioService audioService;

    private AudioSettings settings;

    // The music track requested by the application.

    private MusicTrack currentTrack;

    // Indicates whether the requested track has been
    // started through the audio service.

    private boolean musicStarted;

    private boolean musicPaused;

    private boolean closed;

    // =====================================================
    // Constructors
    // =====================================================

    public AudioManager(AudioService audioService) {

        this(
                audioService,
                AudioSettings.defaults()
        );
    }

    public AudioManager(
            AudioService audioService,
            AudioSettings settings) {

        this.audioService =
                Objects.requireNonNull(
                        audioService,
                        "Audio service must not be null"
                );

        this.settings =
                Objects.requireNonNull(
                        settings,
                        "Audio settings must not be null"
                );
    }

    // =====================================================
    // Audio settings
    // =====================================================

    public AudioSettings getSettings() {

        return settings;
    }

    public void applySettings(
            AudioSettings newSettings) {

        Objects.requireNonNull(
                newSettings,
                "Audio settings must not be null"
        );

        if (closed || settings.equals(newSettings)) {

            return;
        }

        AudioSettings previousSettings =
                settings;

        settings = newSettings;

        // Stop active effects when they are disabled
        // or their effective volume becomes zero.

        if (previousSettings.effectiveSoundEffectsVolume() > 0
                && settings.effectiveSoundEffectsVolume() == 0) {

            audioService.stopEffects();
        }

        // Synchronise the current background music
        // with the new audio settings.

        synchroniseMusic(previousSettings);
    }

    public void setMusicEnabled(boolean enabled) {

        applySettings(
                settings.withMusicEnabled(enabled)
        );
    }

    public void setSoundEffectsEnabled(boolean enabled) {

        applySettings(
                settings.withSoundEffectsEnabled(enabled)
        );
    }

    public void setMusicVolume(double volume) {

        applySettings(
                settings.withMusicVolume(volume)
        );
    }

    public void setSoundEffectsVolume(double volume) {

        applySettings(
                settings.withSoundEffectsVolume(volume)
        );
    }

    public void restoreDefaults() {

        applySettings(
                AudioSettings.defaults()
        );
    }

    // =====================================================
    // Sound effects
    // =====================================================

    public void playEffect(SoundEffect effect) {

        Objects.requireNonNull(
                effect,
                "Sound effect must not be null"
        );

        if (closed) {

            return;
        }

        double volume =
                settings.effectiveSoundEffectsVolume();

        if (volume == 0.0) {

            return;
        }

        audioService.playEffect(
                effect,
                volume
        );
    }

    public void stopEffects() {

        if (closed) {

            return;
        }

        audioService.stopEffects();
    }

    // =====================================================
    // Background music selection
    // =====================================================

    public void playMenuMusic() {

        playMusic(MusicTrack.MAIN_MENU);
    }

    public void playGameplayMusic() {

        playMusic(MusicTrack.GAMEPLAY);
    }

    public void playMusic(MusicTrack track) {

        Objects.requireNonNull(
                track,
                "Music track must not be null"
        );

        if (closed) {

            return;
        }

        // Repeated requests must not restart the
        // currently selected track.

        if (currentTrack == track) {

            return;
        }

        stopStartedMusic();

        currentTrack = track;

        musicPaused = false;

        startMusicIfAllowed();
    }

    // =====================================================
    // Background music lifecycle
    // =====================================================

    public void pauseMusic() {

        if (closed
                || currentTrack == null
                || musicPaused) {

            return;
        }

        musicPaused = true;

        if (musicStarted) {

            audioService.pauseMusic();
        }
    }

    public void resumeMusic() {

        if (closed
                || currentTrack == null
                || !musicPaused) {

            return;
        }

        musicPaused = false;

        if (!isMusicAllowed()) {

            return;
        }

        if (musicStarted) {

            audioService.resumeMusic();

        } else {

            startMusicIfAllowed();
        }
    }

    public void stopMusic() {

        if (closed) {

            return;
        }

        stopStartedMusic();

        currentTrack = null;

        musicPaused = false;
    }

    // =====================================================
    // Internal music management
    // =====================================================

    private boolean isMusicAllowed() {

        return settings.effectiveMusicVolume() > 0.0;
    }

    private void startMusicIfAllowed() {

        if (closed
                || currentTrack == null
                || musicStarted
                || musicPaused
                || !isMusicAllowed()) {

            return;
        }

        audioService.playMusic(

                currentTrack,

                settings.effectiveMusicVolume()
        );

        musicStarted = true;
    }

    private void stopStartedMusic() {

        if (!musicStarted) {

            return;
        }

        audioService.stopMusic();

        musicStarted = false;
    }

    private void synchroniseMusic(
            AudioSettings previousSettings) {

        if (currentTrack == null) {

            return;
        }

        // Disabling music or reducing its volume to zero
        // stops playback but remembers the selected track.

        if (!isMusicAllowed()) {

            stopStartedMusic();

            return;
        }

        // Update volume without restarting an existing
        // music player, including a paused player.

        if (musicStarted) {

            if (Double.compare(
                    previousSettings.effectiveMusicVolume(),
                    settings.effectiveMusicVolume()
            ) != 0) {

                audioService.setMusicVolume(
                        settings.effectiveMusicVolume()
                );
            }

            return;
        }

        // Do not start music while gameplay is paused.

        startMusicIfAllowed();
    }

    // =====================================================
    // Audio state
    // =====================================================

    public Optional<MusicTrack> getCurrentTrack() {

        return Optional.ofNullable(currentTrack);
    }

    public boolean isMusicStarted() {

        return musicStarted;
    }

    public boolean isMusicPaused() {

        return musicPaused;
    }

    public boolean isClosed() {

        return closed;
    }

    // =====================================================
    // Resource disposal
    // =====================================================

    @Override
    public void close() {

        if (closed) {

            return;
        }

        closed = true;

        currentTrack = null;

        musicStarted = false;

        musicPaused = false;

        // AudioService.close() is responsible for stopping
        // playback and releasing all underlying resources.

        audioService.close();
    }
}
