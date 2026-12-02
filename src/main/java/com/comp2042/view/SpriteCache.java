
package com.comp2042.view;

import java.util.function.BiFunction;

public class SpriteCache<T> {

    private final BiFunction<SpriteType, Integer, T>
            spriteGenerator;

    public SpriteCache(
            BiFunction<SpriteType, Integer, T>
                    spriteGenerator) {

        this.spriteGenerator = spriteGenerator;
    }

    public T getSprite(
            SpriteType spriteType,
            int rotation) {

        // B20 - Preserve the original uncached behaviour
        // during preparation for regression testing.
        return spriteGenerator.apply(
                spriteType,
                rotation
        );
    }

    public int size() {

        // No sprites are stored during preparation.
        return 0;
    }
}
