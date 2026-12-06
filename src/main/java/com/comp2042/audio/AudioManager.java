package com.comp2042.audio;

import java.util.Objects;
import java.util.Optional;

/**
 * F10 - Coordinates sound effects, background music
 * and audio configuration.
 *
 * <p>The manager is independent of JavaFX media classes.
 * Production playback is performed through {@link AudioService}.</p>
 *
 * <p>Maintains the selected background music track independently
 * of its playback state. This allows music to be disabled
 * temporarily without forgetting the selected track.</p>
 *
 * <p>Audio preferences are represented by immutable
 * {@link AudioSettings} instances.</p>
 *
 * @see AudioService
 * @see AudioSettings
 * @see ApplicationAudio
 */
public final class AudioManager implements AutoCloseable {

    /** Injected service responsible for actual audio playback. */
    private final AudioService audioService;

    /** Current immutable audio preferences. */
    private AudioSettings settings;

    // The music track requested by the application.

    /** Selected music track, or null when none is selected. */
    private MusicTrack currentTrack;

    // Indicates whether the requested track has been
    // started through the audio service.

    /** Whether playback has been started through the audio service. */
    private boolean musicStarted;

    /** Whether the selected background music is logically paused. */
    private boolean musicPaused;

    /** Whether the manager has been permanently closed. */
    private boolean closed;

    // =====================================================
    // Constructors
    // =====================================================

    /**
     * Creates an audio manager using default audio preferences.
     *
     * @param audioService the service responsible for playback
     * @throws NullPointerException if the audio service is null
     */
    public AudioManager(AudioService audioService) {

        this(
                audioService,
                AudioSettings.defaults()
        );
    }

    /**
     * Creates an audio manager with injected playback and settings.
     *
     * <p>Dependency injection allows audio coordination
     * to be tested independently of JavaFX media playback.</p>
     *
     * @param audioService the service responsible for playback
     * @param settings the initial audio preferences
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Returns the current immutable audio preferences.
     *
     * @return the current audio settings
     */
    public AudioSettings getSettings() {

        return settings;
    }

    /**
     * Applies new audio preferences and synchronises playback.
     *
     * <p>Identical settings and updates after closure are ignored.
     * Active sound effects are stopped when their effective
     * volume changes from a positive value to zero.</p>
     *
     * <p>Background music is synchronised with the updated
     * enablement and volume preferences without unnecessarily
     * restarting an existing music player.</p>
     *
     * <p>This method does not persist the preferences to disk.</p>
     *
     * @param newSettings the replacement audio preferences
     * @throws NullPointerException if the settings are null
     */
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

    /**
     * Updates background music enablement.
     *
     * <p>The configured music volume is preserved.</p>
     *
     * @param enabled whether background music should be enabled
     */
    public void setMusicEnabled(boolean enabled) {

        applySettings(
                settings.withMusicEnabled(enabled)
        );
    }

    /**
     * Updates sound effect enablement.
     *
     * <p>The configured sound effect volume is preserved.</p>
     *
     * @param enabled whether sound effects should be enabled
     */
    public void setSoundEffectsEnabled(boolean enabled) {

        applySettings(
                settings.withSoundEffectsEnabled(enabled)
        );
    }

    /**
     * Updates the configured background music volume.
     *
     * @param volume the normalised volume from zero to one
     * @throws IllegalArgumentException if the volume is invalid
     */
    public void setMusicVolume(double volume) {

        applySettings(
                settings.withMusicVolume(volume)
        );
    }

    /**
     * Updates the configured sound effect volume.
     *
     * @param volume the normalised volume from zero to one
     * @throws IllegalArgumentException if the volume is invalid
     */
    public void setSoundEffectsVolume(double volume) {

        applySettings(
                settings.withSoundEffectsVolume(volume)
        );
    }

    /**
     * Applies the default audio preferences.
     *
     * <p>This operation updates the manager's settings
     * without writing them to persistent storage.</p>
     */
    public void restoreDefaults() {

        applySettings(
                AudioSettings.defaults()
        );
    }

    // =====================================================
    // Sound effects
    // =====================================================

    /**
     * Requests playback of the supplied sound effect.
     *
     * <p>Playback is ignored when the manager is closed
     * or the effective sound effect volume is zero.</p>
     *
     * <p>Otherwise, the effect and configured effective
     * volume are passed to the injected audio service.</p>
     *
     * @param effect the sound effect to play
     * @throws NullPointerException if the effect is null
     */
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

    /**
     * Stops active sound effects without changing their settings.
     *
     * <p>The operation is ignored after closure.</p>
     */
    public void stopEffects() {

        if (closed) {

            return;
        }

        audioService.stopEffects();
    }

    // =====================================================
    // Background music selection
    // =====================================================

    /**
     * Selects the main-menu background music track.
     */
    public void playMenuMusic() {

        playMusic(MusicTrack.MAIN_MENU);
    }

    /**
     * Selects the gameplay background music track.
     */
    public void playGameplayMusic() {

        playMusic(MusicTrack.GAMEPLAY);
    }

    /**
     * Selects a background music track.
     *
     * <p>Repeated requests for the currently selected track
     * are ignored to prevent unnecessary playback restarts.</p>
     *
     * <p>Selecting a different track stops previously started
     * music, clears the paused state and starts the new
     * track when audio preferences permit playback.</p>
     *
     * <p>The selected track is remembered even when music
     * is currently disabled.</p>
     *
     * @param track the background music track to select
     * @throws NullPointerException if the track is null
     */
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

    /**
     * Pauses the selected background music.
     *
     * <p>The logical paused state is retained even when
     * audio preferences have prevented playback from starting.</p>
     *
     * <p>The underlying service is paused only when
     * playback has previously been started.</p>
     */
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

    /**
     * Resumes the selected background music.
     *
     * <p>Clears the logical paused state and resumes
     * existing playback when available.</p>
     *
     * <p>If playback has not started, the selected track
     * is started only when the audio settings permit it.</p>
     */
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

    /**
     * Stops background music and clears the selected track.
     *
     * <p>The logical paused state is also cleared.
     * The operation is ignored after closure.</p>
     */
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

    /**
     * Determines whether the current preferences allow music playback.
     *
     * @return {@code true} if the effective music volume is positive
     */
    private boolean isMusicAllowed() {

        return settings.effectiveMusicVolume() > 0.0;
    }

    /**
     * Starts the selected track when all playback conditions are met.
     *
     * <p>Playback requires an open manager, a selected track,
     * no previously started playback, an unpaused state
     * and a positive effective music volume.</p>
     */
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

    /**
     * Stops previously started music without clearing track selection.
     *
     * <p>This allows the selected track to be restored when
     * music is enabled again.</p>
     */
    private void stopStartedMusic() {

        if (!musicStarted) {

            return;
        }

        audioService.stopMusic();

        musicStarted = false;
    }

    /**
     * Synchronises background music with changed audio preferences.
     *
     * <p>Disabling music stops playback while retaining
     * the selected track. Changing the effective volume
     * updates an existing player without restarting it.</p>
     *
     * <p>Music is started when permitted, but never while
     * the selected track is logically paused.</p>
     *
     * @param previousSettings the preferences before the update
     */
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

    /**
     * Returns the currently selected background music track.
     *
     * <p>A selected track does not necessarily indicate
     * that audio is currently audible.</p>
     *
     * @return the selected track, or an empty optional
     */
    public Optional<MusicTrack> getCurrentTrack() {

        return Optional.ofNullable(currentTrack);
    }

    /**
     * Reports whether the manager has started music playback.
     *
     * <p>This is the manager's logical state, not a direct
     * query of the underlying media player's status.</p>
     *
     * @return {@code true} if playback has been started
     *         and has not subsequently been stopped
     */
    public boolean isMusicStarted() {

        return musicStarted;
    }

    /**
     * Reports whether the selected background music is paused.
     *
     * @return {@code true} if the manager is logically paused
     */
    public boolean isMusicPaused() {

        return musicPaused;
    }

    /**
     * Reports whether this manager has been closed.
     *
     * @return {@code true} if the manager is closed
     */
    public boolean isClosed() {

        return closed;
    }

    // =====================================================
    // Resource disposal
    // =====================================================

    /**
     * Closes the manager and releases underlying audio resources.
     *
     * <p>Clears the selected track and logical playback state
     * before delegating cleanup to the injected audio service.</p>
     *
     * <p>Repeated closure requests have no additional effect.</p>
     */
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