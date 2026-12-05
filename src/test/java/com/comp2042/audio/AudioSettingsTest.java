
package com.comp2042.audio;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AudioSettingsTest {

    // Test 1

    @Test
    void shouldEnableAudioByDefault() {

        AudioSettings settings =
                AudioSettings.defaults();

        assertTrue(settings.musicEnabled());

        assertTrue(settings.soundEffectsEnabled());
    }

    // Test 2

    @Test
    void shouldUseDefaultVolumes() {

        AudioSettings settings =
                AudioSettings.defaults();

        assertEquals(
                0.5,
                settings.musicVolume()
        );

        assertEquals(
                0.7,
                settings.soundEffectsVolume()
        );
    }

    // Test 3

    @Test
    void shouldAcceptMinimumVolumes() {

        AudioSettings settings =
                new AudioSettings(
                        true,
                        true,
                        0.0,
                        0.0
                );

        assertEquals(
                0.0,
                settings.musicVolume()
        );

        assertEquals(
                0.0,
                settings.soundEffectsVolume()
        );
    }

    // Test 4

    @Test
    void shouldAcceptMaximumVolumes() {

        AudioSettings settings =
                new AudioSettings(
                        true,
                        true,
                        1.0,
                        1.0
                );

        assertEquals(
                1.0,
                settings.musicVolume()
        );

        assertEquals(
                1.0,
                settings.soundEffectsVolume()
        );
    }

    // Test 5

    @Test
    void shouldRejectNegativeMusicVolume() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        -0.1,
                        0.5
                )
        );
    }

    // Test 6

    @Test
    void shouldRejectExcessiveMusicVolume() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        1.1,
                        0.5
                )
        );
    }

    // Test 7

    @Test
    void shouldRejectNegativeSoundEffectsVolume() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        0.5,
                        -0.1
                )
        );
    }

    // Test 8

    @Test
    void shouldRejectExcessiveSoundEffectsVolume() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        0.5,
                        1.1
                )
        );
    }

    // Test 9

    @Test
    void shouldRejectNaNVolumes() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        Double.NaN,
                        0.5
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioSettings(
                        true,
                        true,
                        0.5,
                        Double.NaN
                )
        );
    }

    // Test 10

    @Test
    void shouldRejectInfiniteVolumes() {

        double[] invalidVolumes = {

                Double.POSITIVE_INFINITY,

                Double.NEGATIVE_INFINITY
        };

        for (double volume : invalidVolumes) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new AudioSettings(
                            true,
                            true,
                            volume,
                            0.5
                    )
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new AudioSettings(
                            true,
                            true,
                            0.5,
                            volume
                    )
            );
        }
    }

    // Test 11

    @Test
    void shouldDisableMusicIndependently() {

        AudioSettings original =
                AudioSettings.defaults();

        AudioSettings updated =
                original.withMusicEnabled(false);

        assertFalse(updated.musicEnabled());

        assertTrue(updated.soundEffectsEnabled());

        assertEquals(
                original.musicVolume(),
                updated.musicVolume()
        );

        assertEquals(
                original.soundEffectsVolume(),
                updated.soundEffectsVolume()
        );

        assertTrue(original.musicEnabled());
    }

    // Test 12

    @Test
    void shouldDisableSoundEffectsIndependently() {

        AudioSettings original =
                AudioSettings.defaults();

        AudioSettings updated =
                original.withSoundEffectsEnabled(false);

        assertTrue(updated.musicEnabled());

        assertFalse(updated.soundEffectsEnabled());

        assertEquals(
                original.musicVolume(),
                updated.musicVolume()
        );

        assertEquals(
                original.soundEffectsVolume(),
                updated.soundEffectsVolume()
        );

        assertTrue(original.soundEffectsEnabled());
    }

    // Test 13

    @Test
    void shouldUpdateMusicVolumeIndependently() {

        AudioSettings original =
                AudioSettings.defaults();

        AudioSettings updated =
                original.withMusicVolume(0.8);

        assertEquals(
                0.8,
                updated.musicVolume()
        );

        assertEquals(
                0.7,
                updated.soundEffectsVolume()
        );

        assertEquals(
                0.5,
                original.musicVolume()
        );

        assertEquals(
                original.musicEnabled(),
                updated.musicEnabled()
        );

        assertEquals(
                original.soundEffectsEnabled(),
                updated.soundEffectsEnabled()
        );
    }

    // Test 14

    @Test
    void shouldUpdateSoundEffectsVolumeIndependently() {

        AudioSettings original =
                AudioSettings.defaults();

        AudioSettings updated =
                original.withSoundEffectsVolume(0.3);

        assertEquals(
                0.3,
                updated.soundEffectsVolume()
        );

        assertEquals(
                0.5,
                updated.musicVolume()
        );

        assertEquals(
                0.7,
                original.soundEffectsVolume()
        );

        assertEquals(
                original.musicEnabled(),
                updated.musicEnabled()
        );

        assertEquals(
                original.soundEffectsEnabled(),
                updated.soundEffectsEnabled()
        );
    }

    // Test 15

    @Test
    void shouldRejectInvalidVolumeUpdates() {

        AudioSettings settings =
                AudioSettings.defaults();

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
                    () -> settings.withMusicVolume(volume)
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> settings.withSoundEffectsVolume(volume)
            );
        }
    }

    // Test 16

    @Test
    void disabledMusicShouldHaveZeroEffectiveVolume() {

        AudioSettings settings =
                AudioSettings.defaults()
                        .withMusicVolume(0.8)
                        .withMusicEnabled(false);

        assertEquals(
                0.0,
                settings.effectiveMusicVolume()
        );

        assertEquals(
                0.8,
                settings.musicVolume()
        );

        assertEquals(
                0.7,
                settings.effectiveSoundEffectsVolume()
        );
    }

    // Test 17

    @Test
    void disabledSoundEffectsShouldHaveZeroEffectiveVolume() {

        AudioSettings settings =
                AudioSettings.defaults()
                        .withSoundEffectsVolume(0.9)
                        .withSoundEffectsEnabled(false);

        assertEquals(
                0.0,
                settings.effectiveSoundEffectsVolume()
        );

        assertEquals(
                0.9,
                settings.soundEffectsVolume()
        );

        assertEquals(
                0.5,
                settings.effectiveMusicVolume()
        );
    }

    // Test 18

    @Test
    void reEnablingAudioShouldRestorePreviousVolumes() {

        AudioSettings muted =
                new AudioSettings(
                        false,
                        false,
                        0.4,
                        0.8
                );

        assertEquals(
                0.0,
                muted.effectiveMusicVolume()
        );

        assertEquals(
                0.0,
                muted.effectiveSoundEffectsVolume()
        );

        AudioSettings restored =
                muted.withMusicEnabled(true)
                        .withSoundEffectsEnabled(true);

        assertEquals(
                0.4,
                restored.effectiveMusicVolume()
        );

        assertEquals(
                0.8,
                restored.effectiveSoundEffectsVolume()
        );

        assertFalse(muted.musicEnabled());

        assertFalse(muted.soundEffectsEnabled());
    }

    // Test 19

    @Test
    void shouldSupportChainedConfigurationUpdates() {

        AudioSettings settings =
                AudioSettings.defaults()

                        .withMusicEnabled(false)

                        .withSoundEffectsEnabled(true)

                        .withMusicVolume(0.2)

                        .withSoundEffectsVolume(0.9);

        assertFalse(settings.musicEnabled());

        assertTrue(settings.soundEffectsEnabled());

        assertEquals(
                0.2,
                settings.musicVolume()
        );

        assertEquals(
                0.9,
                settings.soundEffectsVolume()
        );
    }

    // Test 20

    @Test
    void identicalSettingsShouldHaveValueEquality() {

        AudioSettings first =
                AudioSettings.defaults();

        AudioSettings second =
                new AudioSettings(
                        true,
                        true,
                        0.5,
                        0.7
                );

        assertEquals(first, second);

        assertEquals(
                first.hashCode(),
                second.hashCode()
        );

        assertNotEquals(
                first,
                second.withMusicEnabled(false)
        );
    }
}
