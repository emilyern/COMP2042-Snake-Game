
package com.comp2042.view;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class SpriteCacheTest {

    private final AtomicInteger generationCount =
            new AtomicInteger(0);

    private final SpriteCache<Object> cache =
            new SpriteCache<>(
                    (spriteType, rotation) -> {

                        generationCount.incrementAndGet();

                        return new Object();
                    }
            );

    // B20 - Initial cache state

    @Test
    void shouldStartWithEmptyCache() {

        assertEquals(0, cache.size());

        assertEquals(0, generationCount.get());
    }

    @Test
    void shouldGenerateSpriteOnFirstRequest() {

        Object sprite = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        assertNotNull(sprite);

        assertEquals(1, generationCount.get());

        assertEquals(1, cache.size());
    }

    // B20 - Repeated sprite requests

    @Test
    void shouldReusePreviouslyGeneratedSprite() {

        Object first = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        Object second = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        assertSame(first, second);

        assertEquals(1, generationCount.get());

        assertEquals(1, cache.size());
    }

    // B20 - Distinguish sprite types

    @Test
    void shouldDistinguishDifferentSpriteTypes() {

        Object head = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        Object body = cache.getSprite(
                SpriteType.BODY,
                90
        );

        assertNotSame(head, body);

        assertEquals(2, generationCount.get());
    }

    // B20 - Distinguish sprite rotations

    @Test
    void shouldDistinguishDifferentRotations() {

        Object first = cache.getSprite(
                SpriteType.HEAD,
                0
        );

        Object second = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        assertNotSame(first, second);

        assertEquals(2, generationCount.get());
    }

    // B20 - Rotation normalisation

    @Test
    void shouldNormalisePositiveRotations() {

        Object first = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        Object second = cache.getSprite(
                SpriteType.HEAD,
                450
        );

        assertSame(first, second);

        assertEquals(1, generationCount.get());

        assertEquals(1, cache.size());
    }

    @Test
    void shouldNormaliseNegativeRotations() {

        Object first = cache.getSprite(
                SpriteType.TAIL,
                270
        );

        Object second = cache.getSprite(
                SpriteType.TAIL,
                -90
        );

        assertSame(first, second);

        assertEquals(1, generationCount.get());
    }

    @Test
    void shouldTreatFullRotationAsZeroDegrees() {

        Object first = cache.getSprite(
                SpriteType.TURN,
                0
        );

        Object second = cache.getSprite(
                SpriteType.TURN,
                360
        );

        assertSame(first, second);

        assertEquals(1, generationCount.get());
    }

    // B20 - All supported sprite combinations

    @Test
    void shouldStoreAllSupportedSpriteCombinations() {

        Set<Object> sprites = new HashSet<>();

        int[] rotations = {
                0, 90, 180, 270
        };

        for (SpriteType spriteType
                : SpriteType.values()) {

            for (int rotation : rotations) {

                sprites.add(
                        cache.getSprite(
                                spriteType,
                                rotation
                        )
                );
            }
        }

        assertEquals(16, sprites.size());

        assertEquals(16, generationCount.get());

        assertEquals(16, cache.size());
    }

    // B20 - Bounded cache size

    @Test
    void shouldKeepCacheSizeBounded() {

        for (int round = 0; round < 100; round++) {

            for (SpriteType spriteType
                    : SpriteType.values()) {

                for (int rotation = 0;
                     rotation < 360;
                     rotation += 90) {

                    cache.getSprite(
                            spriteType,
                            rotation + round * 360
                    );
                }
            }
        }

        assertEquals(16, generationCount.get());

        assertEquals(16, cache.size());
    }

    // B20 - Cache instance isolation

    @Test
    void shouldKeepCacheInstancesIndependent() {

        SpriteCache<Object> secondCache =
                new SpriteCache<>(
                        (spriteType, rotation) ->
                                new Object()
                );

        Object first = cache.getSprite(
                SpriteType.HEAD,
                90
        );

        Object second = secondCache.getSprite(
                SpriteType.HEAD,
                90
        );

        assertNotSame(first, second);

        assertEquals(1, generationCount.get());
    }

    // B20 - Invalid request validation

    @Test
    void shouldRejectNullSpriteType() {

        assertThrows(
                NullPointerException.class,
                () -> cache.getSprite(null, 90)
        );

        assertEquals(0, generationCount.get());

        assertEquals(0, cache.size());
    }

    @Test
    void shouldRejectUnsupportedRotation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cache.getSprite(
                        SpriteType.HEAD,
                        45
                )
        );

        assertEquals(0, generationCount.get());

        assertEquals(0, cache.size());
    }

    @Test
    void shouldRejectNullSpriteGenerator() {

        assertThrows(
                NullPointerException.class,
                () -> new SpriteCache<Object>(null)
        );
    }

    @Test
    void shouldRejectNullGeneratedSprite() {

        SpriteCache<Object> invalidCache =
                new SpriteCache<>(
                        (spriteType, rotation) -> null
                );

        assertThrows(
                IllegalStateException.class,
                () -> invalidCache.getSprite(
                        SpriteType.HEAD,
                        90
                )
        );

        assertEquals(0, invalidCache.size());
    }

    // B20 - Failed sprite generation

    @Test
    void shouldAllowRetryAfterFailedGeneration() {

        AtomicInteger attempts =
                new AtomicInteger(0);

        SpriteCache<Object> retryCache =
                new SpriteCache<>(
                        (spriteType, rotation) -> {

                            if (attempts.incrementAndGet()
                                    == 1) {

                                throw new IllegalStateException(
                                        "Sprite generation failed"
                                );
                            }

                            return new Object();
                        }
                );

        assertThrows(
                IllegalStateException.class,
                () -> retryCache.getSprite(
                        SpriteType.HEAD,
                        90
                )
        );

        assertEquals(0, retryCache.size());

        Object recoveredSprite =
                retryCache.getSprite(
                        SpriteType.HEAD,
                        90
                );

        assertNotNull(recoveredSprite);

        assertEquals(2, attempts.get());
    }

    // B20 - Rendering workload regression

    @Test
    void shouldAvoidRepeatedSpriteGenerationDuringRendering() {

        for (int frame = 0; frame < 1000; frame++) {

            cache.getSprite(
                    SpriteType.HEAD,
                    90
            );

            cache.getSprite(
                    SpriteType.BODY,
                    0
            );

            cache.getSprite(
                    SpriteType.TURN,
                    180
            );

            cache.getSprite(
                    SpriteType.TAIL,
                    270
            );
        }

        assertEquals(4, generationCount.get());

        assertEquals(4, cache.size());
    }
}
