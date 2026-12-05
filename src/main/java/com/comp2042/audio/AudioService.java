
package com.comp2042.audio;

// F10 - Audio playback abstraction.
// Gameplay logic must not depend directly on JavaFX media.
public interface AudioService extends AutoCloseable {

    // Play a single sound effect.

    void playEffect(
            SoundEffect effect,
            double volume
    );

    // Start background music with continuous looping.

    void playMusic(
            MusicTrack track,
            double volume
    );

    // Pause the current background music.

    void pauseMusic();

    // Resume the previously paused background music.

    void resumeMusic();

    // Stop the current background music.

    void stopMusic();

    // Adjust the current background music volume.

    void setMusicVolume(double volume);

    // Stop all active sound effects.

    void stopEffects();

    // Release all audio resources.

    @Override
    void close();
}
