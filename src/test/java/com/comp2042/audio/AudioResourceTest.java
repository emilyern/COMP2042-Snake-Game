
package com.comp2042.audio;

import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.net.URL;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class AudioResourceTest {

    // =====================================================
    // Resource helpers
    // =====================================================

    private URL requireResource(String path) {

        URL resource =
                getClass().getResource(path);

        assertNotNull(
                resource,
                "Missing audio resource: " + path
        );

        return resource;
    }

    private List<String> allResourcePaths() {

        List<String> paths =
                new ArrayList<>();

        for (SoundEffect effect : SoundEffect.values()) {

            paths.add(
                    effect.getResourcePath()
            );
        }

        for (MusicTrack track : MusicTrack.values()) {

            paths.add(
                    track.getResourcePath()
            );
        }

        return paths;
    }

    private double durationSeconds(
            String path) throws Exception {

        try (AudioInputStream audio =
                     AudioSystem.getAudioInputStream(
                             requireResource(path)
                     )) {

            return audio.getFrameLength()
                    / (double) audio.getFormat().getFrameRate();
        }
    }

    private byte[] readAudioSamples(
            String path) throws Exception {

        try (AudioInputStream audio =
                     AudioSystem.getAudioInputStream(
                             requireResource(path)
                     )) {

            return audio.readAllBytes();
        }
    }

    private int readSample(
            byte[] data,
            int offset) {

        int low =
                data[offset] & 0xff;

        int high =
                data[offset + 1] & 0xff;

        return (short) (
                low | (high << 8)
        );
    }

    // =====================================================
    // Resource availability
    // =====================================================

    // Test 1

    @Test
    void allSoundEffectResourcesShouldExist() {

        for (SoundEffect effect : SoundEffect.values()) {

            assertNotNull(
                    getClass().getResource(
                            effect.getResourcePath()
                    ),
                    "Missing sound effect: " + effect
            );
        }
    }

    // Test 2

    @Test
    void allMusicResourcesShouldExist() {

        for (MusicTrack track : MusicTrack.values()) {

            assertNotNull(
                    getClass().getResource(
                            track.getResourcePath()
                    ),
                    "Missing music track: " + track
            );
        }
    }

    // =====================================================
    // Audio duration
    // =====================================================

    // Test 3

    @Test
    void soundEffectsShouldHaveShortValidDurations()
            throws Exception {

        for (SoundEffect effect : SoundEffect.values()) {

            double duration =
                    durationSeconds(
                            effect.getResourcePath()
                    );

            assertTrue(
                    duration > 0.0,
                    effect + " must not be empty"
            );

            assertTrue(
                    duration <= 2.0,
                    effect + " must be a short sound effect"
            );
        }
    }

    // Test 4

    @Test
    void backgroundMusicShouldHaveValidLoopDurations()
            throws Exception {

        for (MusicTrack track : MusicTrack.values()) {

            double duration =
                    durationSeconds(
                            track.getResourcePath()
                    );

            assertTrue(
                    duration >= 5.0,
                    track + " must have a suitable loop duration"
            );

            assertTrue(
                    duration <= 30.0,
                    track + " should remain a lightweight resource"
            );
        }
    }

    // =====================================================
    // Audio format
    // =====================================================

    // Test 5

    @Test
    void allAudioResourcesShouldUseSupportedPcmFormat()
            throws Exception {

        for (String path : allResourcePaths()) {

            try (AudioInputStream audio =
                         AudioSystem.getAudioInputStream(
                                 requireResource(path)
                         )) {

                AudioFormat format =
                        audio.getFormat();

                assertEquals(
                        AudioFormat.Encoding.PCM_SIGNED,
                        format.getEncoding(),
                        path
                );

                assertEquals(
                        44100.0f,
                        format.getSampleRate(),
                        0.01f,
                        path
                );

                assertEquals(
                        16,
                        format.getSampleSizeInBits(),
                        path
                );

                assertEquals(
                        1,
                        format.getChannels(),
                        path
                );

                assertEquals(
                        2,
                        format.getFrameSize(),
                        path
                );

                assertFalse(
                        format.isBigEndian(),
                        path
                );

                assertTrue(
                        audio.getFrameLength() > 0,
                        path
                );
            }
        }
    }

    // Test 6

    @Test
    void audioResourcesShouldContainValidWaveHeaders()
            throws Exception {

        for (String path : allResourcePaths()) {

            try (InputStream input =
                         new BufferedInputStream(
                                 requireResource(path)
                                         .openStream()
                         )) {

                byte[] header =
                        input.readNBytes(12);

                assertEquals(
                        12,
                        header.length,
                        path
                );

                assertEquals('R', header[0], path);
                assertEquals('I', header[1], path);
                assertEquals('F', header[2], path);
                assertEquals('F', header[3], path);

                assertEquals('W', header[8], path);
                assertEquals('A', header[9], path);
                assertEquals('V', header[10], path);
                assertEquals('E', header[11], path);
            }
        }
    }

    // =====================================================
    // Audio content
    // =====================================================

    // Test 7

    @Test
    void audioResourcesShouldNotBeSilentOrClipped()
            throws Exception {

        for (String path : allResourcePaths()) {

            byte[] samples =
                    readAudioSamples(path);

            assertTrue(samples.length > 0);

            assertEquals(
                    0,
                    samples.length % 2
            );

            int peak = 0;

            for (int offset = 0;
                 offset < samples.length;
                 offset += 2) {

                int sample =
                        readSample(
                                samples,
                                offset
                        );

                peak = Math.max(
                        peak,
                        Math.abs(sample)
                );
            }

            assertTrue(
                    peak > 100,
                    path + " must contain audible samples"
            );

            assertTrue(
                    peak < Short.MAX_VALUE,
                    path + " must not contain clipped samples"
            );
        }
    }

    // Test 8

    @Test
    void audioResourcesShouldHaveDistinctContent()
            throws Exception {

        Set<String> hashes =
                new HashSet<>();

        for (String path : allResourcePaths()) {

            byte[] samples =
                    readAudioSamples(path);

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            String hash =
                    HexFormat.of().formatHex(
                            digest.digest(samples)
                    );

            assertTrue(
                    hashes.add(hash),
                    "Duplicate audio content: " + path
            );
        }

        assertEquals(
                SoundEffect.values().length
                        + MusicTrack.values().length,
                hashes.size()
        );
    }

    // Test 9

    @Test
    void backgroundMusicShouldHaveQuietLoopBoundaries()
            throws Exception {

        for (MusicTrack track : MusicTrack.values()) {

            byte[] samples =
                    readAudioSamples(
                            track.getResourcePath()
                    );

            assertTrue(samples.length >= 4);

            int firstSample =
                    readSample(samples, 0);

            int lastSample =
                    readSample(
                            samples,
                            samples.length - 2
                    );

            assertEquals(
                    0,
                    firstSample,
                    track + " should start at zero amplitude"
            );

            assertEquals(
                    0,
                    lastSample,
                    track + " should end at zero amplitude"
            );
        }
    }

    // Test 10

    @Test
    void menuAndGameplayMusicShouldBeDifferent()
            throws Exception {

        double menuDuration =
                durationSeconds(
                        MusicTrack.MAIN_MENU
                                .getResourcePath()
                );

        double gameplayDuration =
                durationSeconds(
                        MusicTrack.GAMEPLAY
                                .getResourcePath()
                );

        assertEquals(
                10.0,
                menuDuration,
                0.01
        );

        assertEquals(
                8.0,
                gameplayDuration,
                0.01
        );
    }
}
