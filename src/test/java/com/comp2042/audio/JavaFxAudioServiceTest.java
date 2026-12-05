
package com.comp2042.audio;

import com.comp2042.util.FxTestSupport;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class JavaFxAudioServiceTest {

    private static final double[] INVALID_VOLUMES = {

            -0.1,

            1.1,

            Double.NaN,

            Double.POSITIVE_INFINITY,

            Double.NEGATIVE_INFINITY
    };

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Constructor validation
    // =====================================================

    // Test 1

    @Test
    void shouldRejectNullResourceResolver() {

        assertThrows(
                NullPointerException.class,
                () -> new JavaFxAudioService(null)
        );
    }

    // =====================================================
    // Playback validation
    // =====================================================

    // Test 2

    @Test
    void shouldRejectNullAudioSelections()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(
                                 path -> null
                         )) {

                assertThrows(
                        NullPointerException.class,
                        () -> service.playEffect(
                                null,
                                0.5
                        )
                );

                assertThrows(
                        NullPointerException.class,
                        () -> service.playMusic(
                                null,
                                0.5
                        )
                );
            }
        });
    }

    // Test 3

    @Test
    void shouldRejectInvalidSoundEffectVolumes()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(
                                 path -> null
                         )) {

                for (double volume : INVALID_VOLUMES) {

                    assertThrows(
                            IllegalArgumentException.class,
                            () -> service.playEffect(
                                    SoundEffect.NORMAL_COIN,
                                    volume
                            )
                    );
                }
            }
        });
    }

    // Test 4

    @Test
    void shouldRejectInvalidMusicPlaybackVolumes()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(
                                 path -> null
                         )) {

                for (double volume : INVALID_VOLUMES) {

                    assertThrows(
                            IllegalArgumentException.class,
                            () -> service.playMusic(
                                    MusicTrack.MAIN_MENU,
                                    volume
                            )
                    );
                }
            }
        });
    }

    // Test 5

    @Test
    void shouldRejectInvalidMusicVolumeUpdates()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(
                                 path -> null
                         )) {

                for (double volume : INVALID_VOLUMES) {

                    assertThrows(
                            IllegalArgumentException.class,
                            () -> service.setMusicVolume(
                                    volume
                            )
                    );
                }
            }
        });
    }

    // =====================================================
    // Muted sound effect behaviour
    // =====================================================

    // Test 6

    @Test
    void zeroVolumeShouldNotLoadSoundEffects()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             return null;
                         })) {

                for (SoundEffect effect
                        : SoundEffect.values()) {

                    service.playEffect(
                            effect,
                            0.0
                    );
                }

                assertEquals(
                        0,
                        resourceRequests.get()
                );
            }
        });
    }

    // =====================================================
    // Missing sound effect handling
    // =====================================================

    // Test 7

    @Test
    void missingSoundEffectShouldNotInterruptGameplay()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             return null;
                         })) {

                assertDoesNotThrow(
                        () -> service.playEffect(
                                SoundEffect.NORMAL_COIN,
                                0.7
                        )
                );

                assertEquals(
                        1,
                        resourceRequests.get()
                );

                // The same unavailable effect should
                // not be loaded repeatedly.

                for (int index = 0;
                     index < 10;
                     index++) {

                    service.playEffect(
                            SoundEffect.NORMAL_COIN,
                            0.7
                    );
                }

                assertEquals(
                        1,
                        resourceRequests.get()
                );
            }
        });
    }

    // Test 8

    @Test
    void missingEffectsShouldBeTrackedIndependently()
            throws Exception {

        List<String> requestedPaths =
                new ArrayList<>();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             requestedPaths.add(path);

                             return null;
                         })) {

                service.playEffect(
                        SoundEffect.NORMAL_COIN,
                        0.7
                );

                service.playEffect(
                        SoundEffect.GOLD_COIN,
                        0.7
                );

                service.playEffect(
                        SoundEffect.NORMAL_COIN,
                        0.7
                );

                assertEquals(
                        List.of(

                                SoundEffect.NORMAL_COIN
                                        .getResourcePath(),

                                SoundEffect.GOLD_COIN
                                        .getResourcePath()
                        ),
                        requestedPaths
                );
            }
        });
    }

    // =====================================================
    // Missing background music handling
    // =====================================================

    // Test 9

    @Test
    void missingMusicShouldNotInterruptGameplay()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             return null;
                         })) {

                assertDoesNotThrow(
                        () -> service.playMusic(
                                MusicTrack.MAIN_MENU,
                                0.5
                        )
                );

                assertEquals(
                        1,
                        resourceRequests.get()
                );

                service.playMusic(
                        MusicTrack.MAIN_MENU,
                        0.5
                );

                assertEquals(
                        1,
                        resourceRequests.get()
                );
            }
        });
    }

    // Test 10

    @Test
    void unavailableMusicTracksShouldBeIndependent()
            throws Exception {

        List<String> requestedPaths =
                new ArrayList<>();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             requestedPaths.add(path);

                             return null;
                         })) {

                service.playMusic(
                        MusicTrack.MAIN_MENU,
                        0.5
                );

                service.playMusic(
                        MusicTrack.GAMEPLAY,
                        0.5
                );

                service.playMusic(
                        MusicTrack.MAIN_MENU,
                        0.5
                );

                assertEquals(
                        List.of(

                                MusicTrack.MAIN_MENU
                                        .getResourcePath(),

                                MusicTrack.GAMEPLAY
                                        .getResourcePath()
                        ),
                        requestedPaths
                );
            }
        });
    }

    // =====================================================
    // Playback lifecycle
    // =====================================================

    // Test 11

    @Test
    void lifecycleOperationsWithoutLoadedAudioShouldBeSafe()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             return null;
                         })) {

                assertDoesNotThrow(
                        service::pauseMusic
                );

                assertDoesNotThrow(
                        service::resumeMusic
                );

                assertDoesNotThrow(
                        service::stopMusic
                );

                assertDoesNotThrow(
                        service::stopEffects
                );

                assertDoesNotThrow(
                        () -> service.setMusicVolume(0.0)
                );

                assertDoesNotThrow(
                        () -> service.setMusicVolume(0.5)
                );

                assertDoesNotThrow(
                        () -> service.setMusicVolume(1.0)
                );

                assertEquals(
                        0,
                        resourceRequests.get()
                );
            }
        });
    }

    // Test 12

    @Test
    void closingAudioServiceShouldBeIdempotent()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            JavaFxAudioService service =
                    new JavaFxAudioService(
                            path -> null
                    );

            assertDoesNotThrow(
                    service::close
            );

            assertDoesNotThrow(
                    service::close
            );

            assertDoesNotThrow(
                    service::close
            );
        });
    }

    // Test 13

    @Test
    void closedAudioServiceShouldIgnorePlaybackRequests()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            JavaFxAudioService service =
                    new JavaFxAudioService(path -> {

                        resourceRequests.incrementAndGet();

                        return null;
                    });

            service.close();

            assertDoesNotThrow(
                    () -> service.playEffect(
                            SoundEffect.NORMAL_COIN,
                            0.7
                    )
            );

            assertDoesNotThrow(
                    () -> service.playMusic(
                            MusicTrack.GAMEPLAY,
                            0.5
                    )
            );

            assertDoesNotThrow(
                    service::pauseMusic
            );

            assertDoesNotThrow(
                    service::resumeMusic
            );

            assertDoesNotThrow(
                    service::stopMusic
            );

            assertDoesNotThrow(
                    service::stopEffects
            );

            assertDoesNotThrow(
                    () -> service.setMusicVolume(0.8)
            );

            assertEquals(
                    0,
                    resourceRequests.get()
            );
        });
    }

    // =====================================================
    // Resource access failures
    // =====================================================

    // Test 14

    @Test
    void resourceAccessFailureShouldNotInterruptPlaybackService()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             throw new SecurityException(
                                     "Simulated resource access failure"
                             );
                         })) {

                assertDoesNotThrow(
                        () -> service.playEffect(
                                SoundEffect.NORMAL_COIN,
                                0.7
                        )
                );

                assertDoesNotThrow(
                        () -> service.playMusic(
                                MusicTrack.MAIN_MENU,
                                0.5
                        )
                );

                assertEquals(
                        2,
                        resourceRequests.get()
                );

                service.playEffect(
                        SoundEffect.NORMAL_COIN,
                        0.7
                );

                service.playMusic(
                        MusicTrack.MAIN_MENU,
                        0.5
                );

                assertEquals(
                        2,
                        resourceRequests.get()
                );
            }
        });
    }

    // Test 15

    @Test
    void nativeAudioFailureShouldNotInterruptGameplay()
            throws Exception {

        AtomicInteger resourceRequests =
                new AtomicInteger();

        FxTestSupport.runAndWait(() -> {

            try (JavaFxAudioService service =
                         new JavaFxAudioService(path -> {

                             resourceRequests
                                     .incrementAndGet();

                             throw new UnsatisfiedLinkError(
                                     "Simulated unavailable media library"
                             );
                         })) {

                assertDoesNotThrow(
                        () -> service.playEffect(
                                SoundEffect.POWER_UP,
                                0.7
                        )
                );

                assertDoesNotThrow(
                        () -> service.playMusic(
                                MusicTrack.GAMEPLAY,
                                0.5
                        )
                );

                assertEquals(
                        2,
                        resourceRequests.get()
                );

                assertDoesNotThrow(
                        service::stopMusic
                );

                assertDoesNotThrow(
                        service::stopEffects
                );
            }
        });
    }
}
