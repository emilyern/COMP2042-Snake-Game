
package com.comp2042.audio;

// F10 - Immutable audio configuration.
public record AudioSettings(

        boolean musicEnabled,

        boolean soundEffectsEnabled,

        double musicVolume,

        double soundEffectsVolume) {

    public static final double MIN_VOLUME = 0.0;

    public static final double MAX_VOLUME = 1.0;

    public static final double DEFAULT_MUSIC_VOLUME = 0.5;

    public static final double DEFAULT_SOUND_EFFECTS_VOLUME = 0.7;

    public AudioSettings {

        validateVolume(
                musicVolume,
                "Music volume"
        );

        validateVolume(
                soundEffectsVolume,
                "Sound effects volume"
        );
    }

    // =====================================================
    // Default configuration
    // =====================================================

    public static AudioSettings defaults() {

        return new AudioSettings(

                true,

                true,

                DEFAULT_MUSIC_VOLUME,

                DEFAULT_SOUND_EFFECTS_VOLUME
        );
    }

    // =====================================================
    // Volume validation
    // =====================================================

    private static void validateVolume(
            double volume,
            String description) {

        if (!Double.isFinite(volume)
                || volume < MIN_VOLUME
                || volume > MAX_VOLUME) {

            throw new IllegalArgumentException(
                    description
                            + " must be between "
                            + MIN_VOLUME
                            + " and "
                            + MAX_VOLUME
            );
        }
    }

    // =====================================================
    // Immutable configuration updates
    // =====================================================

    public AudioSettings withMusicEnabled(
            boolean enabled) {

        return new AudioSettings(

                enabled,

                soundEffectsEnabled,

                musicVolume,

                soundEffectsVolume
        );
    }

    public AudioSettings withSoundEffectsEnabled(
            boolean enabled) {

        return new AudioSettings(

                musicEnabled,

                enabled,

                musicVolume,

                soundEffectsVolume
        );
    }

    public AudioSettings withMusicVolume(
            double volume) {

        return new AudioSettings(

                musicEnabled,

                soundEffectsEnabled,

                volume,

                soundEffectsVolume
        );
    }

    public AudioSettings withSoundEffectsVolume(
            double volume) {

        return new AudioSettings(

                musicEnabled,

                soundEffectsEnabled,

                musicVolume,

                volume
        );
    }

    // =====================================================
    // Effective playback volumes
    // =====================================================

    public double effectiveMusicVolume() {

        return musicEnabled
                ? musicVolume
                : MIN_VOLUME;
    }

    public double effectiveSoundEffectsVolume() {

        return soundEffectsEnabled
                ? soundEffectsVolume
                : MIN_VOLUME;
    }
}
