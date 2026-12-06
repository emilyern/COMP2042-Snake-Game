package com.comp2042.audio;

// F10 - Immutable audio configuration.

/**
 * Represents immutable application audio preferences.
 *
 * <p>Background music and sound effects have independent
 * enablement flags and volume settings.</p>
 *
 * <p>Volumes must be finite values between zero and one,
 * inclusive. Disabling an audio category does not discard
 * its configured volume.</p>
 *
 * <p>Configuration update methods return new settings
 * instances rather than modifying the existing instance.</p>
 *
 * @param musicEnabled whether background music is enabled
 * @param soundEffectsEnabled whether sound effects are enabled
 * @param musicVolume the configured background music volume
 * @param soundEffectsVolume the configured sound effect volume
 *
 * @see AudioManager
 * @see ApplicationAudio
 */
public record AudioSettings(

        boolean musicEnabled,

        boolean soundEffectsEnabled,

        double musicVolume,

        double soundEffectsVolume) {

    /** Minimum supported audio volume. */
    public static final double MIN_VOLUME = 0.0;

    /** Maximum supported audio volume. */
    public static final double MAX_VOLUME = 1.0;

    /** Default background music volume. */
    public static final double DEFAULT_MUSIC_VOLUME = 0.5;

    /** Default sound effects volume. */
    public static final double DEFAULT_SOUND_EFFECTS_VOLUME = 0.7;

    /**
     * Creates immutable audio preferences and validates both volumes.
     *
     * @throws IllegalArgumentException if either volume is
     *         non-finite or outside the supported range
     */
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

    /**
     * Creates the default application audio preferences.
     *
     * <p>Both background music and sound effects are enabled,
     * using their respective default volume values.</p>
     *
     * @return the default immutable audio settings
     */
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

    /**
     * Validates a normalised audio volume.
     *
     * @param volume the volume to validate
     * @param description the descriptive audio category name
     * @throws IllegalArgumentException if the volume is
     *         non-finite or outside the range from zero to one
     */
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

    /**
     * Creates settings with updated background music enablement.
     *
     * <p>All other preference values remain unchanged.</p>
     *
     * @param enabled whether background music should be enabled
     * @return a new audio settings instance
     */
    public AudioSettings withMusicEnabled(
            boolean enabled) {

        return new AudioSettings(

                enabled,

                soundEffectsEnabled,

                musicVolume,

                soundEffectsVolume
        );
    }

    /**
     * Creates settings with updated sound effect enablement.
     *
     * <p>All other preference values remain unchanged.</p>
     *
     * @param enabled whether sound effects should be enabled
     * @return a new audio settings instance
     */
    public AudioSettings withSoundEffectsEnabled(
            boolean enabled) {

        return new AudioSettings(

                musicEnabled,

                enabled,

                musicVolume,

                soundEffectsVolume
        );
    }

    /**
     * Creates settings with an updated background music volume.
     *
     * @param volume the new normalised music volume
     * @return a new audio settings instance
     * @throws IllegalArgumentException if the volume is invalid
     */
    public AudioSettings withMusicVolume(
            double volume) {

        return new AudioSettings(

                musicEnabled,

                soundEffectsEnabled,

                volume,

                soundEffectsVolume
        );
    }

    /**
     * Creates settings with an updated sound effects volume.
     *
     * @param volume the new normalised sound effects volume
     * @return a new audio settings instance
     * @throws IllegalArgumentException if the volume is invalid
     */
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

    /**
     * Returns the effective background music playback volume.
     *
     * <p>Disabled background music produces zero volume
     * without modifying the configured volume preference.</p>
     *
     * @return the configured music volume when enabled;
     *         otherwise zero
     */
    public double effectiveMusicVolume() {

        return musicEnabled
                ? musicVolume
                : MIN_VOLUME;
    }

    /**
     * Returns the effective sound effects playback volume.
     *
     * <p>Disabled sound effects produce zero volume
     * without modifying the configured volume preference.</p>
     *
     * @return the configured sound effects volume when enabled;
     *         otherwise zero
     */
    public double effectiveSoundEffectsVolume() {

        return soundEffectsEnabled
                ? soundEffectsVolume
                : MIN_VOLUME;
    }
}