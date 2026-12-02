
package com.comp2042.view;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

public class SpriteCache<T> {

    private final BiFunction<SpriteType, Integer, T>
            spriteGenerator;

    private final Map<SpriteKey, T> sprites =
            new HashMap<>();

    private record SpriteKey(
            SpriteType spriteType,
            int rotation) {
    }

    public SpriteCache(
            BiFunction<SpriteType, Integer, T>
                    spriteGenerator) {

        this.spriteGenerator = Objects.requireNonNull(
                spriteGenerator,
                "Sprite generator must not be null"
        );
    }

    public T getSprite(
            SpriteType spriteType,
            int rotation) {

        Objects.requireNonNull(
                spriteType,
                "Sprite type must not be null"
        );

        int normalisedRotation =
                normaliseRotation(rotation);

        SpriteKey key = new SpriteKey(
                spriteType,
                normalisedRotation
        );

        // B20 - Generate sprites only on cache misses.
        return sprites.computeIfAbsent(
                key,
                this::generateSprite
        );
    }

    private T generateSprite(SpriteKey key) {

        T sprite = spriteGenerator.apply(
                key.spriteType(),
                key.rotation()
        );

        if (sprite == null) {

            throw new IllegalStateException(
                    "Sprite generator returned null"
            );
        }

        return sprite;
    }

    private int normaliseRotation(int rotation) {

        int normalisedRotation =
                Math.floorMod(rotation, 360);

        if (normalisedRotation % 90 != 0) {

            throw new IllegalArgumentException(
                    "Sprite rotation must be a multiple of 90 degrees"
            );
        }

        return normalisedRotation;
    }

    public int size() {

        return sprites.size();
    }
}
