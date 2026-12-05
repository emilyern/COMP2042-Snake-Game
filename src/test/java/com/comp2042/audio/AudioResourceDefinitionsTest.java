
package com.comp2042.audio;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AudioResourceDefinitionsTest {

    // Test 1

    @Test
    void shouldDefineAllRequiredSoundEffects() {

        assertArrayEquals(

                new SoundEffect[]{

                        SoundEffect.NORMAL_COIN,

                        SoundEffect.GOLD_COIN,

                        SoundEffect.POWER_UP,

                        SoundEffect.SHIELD_HIT,

                        SoundEffect.GAME_OVER,

                        SoundEffect.VICTORY,

                        SoundEffect.MENU_CLICK,

                        SoundEffect.NEW_HIGH_SCORE
                },

                SoundEffect.values()
        );
    }

    // Test 2

    @Test
    void shouldDefineBothBackgroundMusicTracks() {

        assertArrayEquals(

                new MusicTrack[]{

                        MusicTrack.MAIN_MENU,

                        MusicTrack.GAMEPLAY
                },

                MusicTrack.values()
        );
    }

    // Test 3

    @Test
    void soundEffectPathsShouldUseCorrectDirectory() {

        for (SoundEffect effect : SoundEffect.values()) {

            String path =
                    effect.getResourcePath();

            assertNotNull(path);

            assertFalse(path.isBlank());

            assertTrue(
                    path.startsWith("/audio/effects/")
            );

            assertTrue(
                    path.endsWith(".wav")
            );
        }
    }

    // Test 4

    @Test
    void musicPathsShouldUseCorrectDirectory() {

        for (MusicTrack track : MusicTrack.values()) {

            String path =
                    track.getResourcePath();

            assertNotNull(path);

            assertFalse(path.isBlank());

            assertTrue(
                    path.startsWith("/audio/music/")
            );

            assertTrue(
                    path.endsWith(".wav")
            );
        }
    }

    // Test 5

    @Test
    void soundEffectPathsShouldBeUnique() {

        long uniquePaths =
                Arrays.stream(SoundEffect.values())

                        .map(SoundEffect::getResourcePath)

                        .distinct()

                        .count();

        assertEquals(
                (long) SoundEffect.values().length,
                uniquePaths
        );
    }

    // Test 6

    @Test
    void musicTrackPathsShouldBeUnique() {

        long uniquePaths =
                Arrays.stream(MusicTrack.values())

                        .map(MusicTrack::getResourcePath)

                        .distinct()

                        .count();

        assertEquals(
                (long) MusicTrack.values().length,
                uniquePaths
        );
    }

    // Test 7

    @Test
    void musicAndSoundEffectsShouldUseSeparateResources() {

        Set<String> paths =
                new HashSet<>();

        for (SoundEffect effect : SoundEffect.values()) {

            assertTrue(
                    paths.add(effect.getResourcePath())
            );
        }

        for (MusicTrack track : MusicTrack.values()) {

            assertTrue(
                    paths.add(track.getResourcePath())
            );
        }

        assertEquals(

                SoundEffect.values().length
                        + MusicTrack.values().length,

                paths.size()
        );
    }

    // Test 8

    @Test
    void shouldMapCoinEffectsToCorrectResources() {

        assertEquals(
                "/audio/effects/normal-coin.wav",
                SoundEffect.NORMAL_COIN.getResourcePath()
        );

        assertEquals(
                "/audio/effects/gold-coin.wav",
                SoundEffect.GOLD_COIN.getResourcePath()
        );

        assertEquals(
                "/audio/effects/power-up.wav",
                SoundEffect.POWER_UP.getResourcePath()
        );
    }

    // Test 9

    @Test
    void shouldMapGameOutcomeEffectsToCorrectResources() {

        assertEquals(
                "/audio/effects/game-over.wav",
                SoundEffect.GAME_OVER.getResourcePath()
        );

        assertEquals(
                "/audio/effects/victory.wav",
                SoundEffect.VICTORY.getResourcePath()
        );

        assertEquals(
                "/audio/effects/new-high-score.wav",
                SoundEffect.NEW_HIGH_SCORE.getResourcePath()
        );
    }

    // Test 10

    @Test
    void shouldMapBackgroundMusicToCorrectResources() {

        assertEquals(
                "/audio/music/main-menu.wav",
                MusicTrack.MAIN_MENU.getResourcePath()
        );

        assertEquals(
                "/audio/music/gameplay.wav",
                MusicTrack.GAMEPLAY.getResourcePath()
        );
    }
}
