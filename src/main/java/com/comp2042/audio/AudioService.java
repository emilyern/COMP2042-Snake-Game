package com.comp2042.audio;

// F10 - Audio playback abstraction.
// Gameplay logic must not depend directly on JavaFX media.

/**
 * Defines the operations required for application audio playback.
 *
 * <p>Separates audio management from the underlying playback
 * technology, preventing gameplay logic from depending directly
 * on JavaFX media components.</p>
 *
 * <p>Implementations support sound effects, looping background
 * music, playback lifecycle management and resource cleanup.</p>
 *
 * <p>This abstraction allows alternative playback implementations
 * to be injected for independent testing.</p>
 *
 * @see JavaFxAudioService
 * @see AudioManager
 * @see AudioSettings
 */
public interface AudioService extends AutoCloseable {

    /**
     * Plays a single sound effect at the supplied volume.
     *
     * @param effect the sound effect to play
     * @param volume the normalised playback volume from zero to one
     */
    void playEffect(
            SoundEffect effect,
            double volume
    );

    /**
     * Starts continuously looping background music.
     *
     * @param track the background music track to play
     * @param volume the normalised playback volume from zero to one
     */
    void playMusic(
            MusicTrack track,
            double volume
    );

    /**
     * Pauses the current background music.
     */
    void pauseMusic();

    /**
     * Resumes the previously paused background music.
     */
    void resumeMusic();

    /**
     * Stops the current background music.
     */
    void stopMusic();

    /**
     * Adjusts the current background music volume.
     *
     * @param volume the normalised playback volume from zero to one
     */
    void setMusicVolume(double volume);

    /**
     * Stops all active sound effects.
     */
    void stopEffects();

    /**
     * Releases audio playback resources.
     */
    @Override
    void close();
}