package com.comp2042.view;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * Caches generated sprites according to their type and rotation.
 *
 * <p>Equivalent rotations share the same cache entry after
 * normalisation. A sprite is generated only when the
 * requested combination is not already cached.</p>
 *
 * <p>B20 - Avoids repeatedly generating rotated sprites
 * during gameplay rendering, reducing unnecessary
 * graphical processing.</p>
 *
 * <p>The sprite generator is injected through the constructor.
 * The generic sprite type allows caching behaviour to be
 * tested independently of JavaFX image generation.</p>
 *
 * @param <T> the type of generated sprite
 * @see SpriteType
 * @see BoardRenderer
 */
public class SpriteCache<T> {

    /** Operation generating sprites from a type and rotation. */
    private final BiFunction<SpriteType, Integer, T>
            spriteGenerator;

    /** Generated sprites indexed by their normalised keys. */
    private final Map<SpriteKey, T> sprites =
            new HashMap<>();

    /**
     * Identifies a unique sprite and normalised rotation.
     *
     * @param spriteType the graphical sprite category
     * @param rotation the normalised rotation in degrees
     */
    private record SpriteKey(
            SpriteType spriteType,
            int rotation) {
    }

    /**
     * Creates an initially empty sprite cache.
     *
     * @param spriteGenerator the operation used to generate
     *                        sprites on cache misses
     * @throws NullPointerException if the generator is null
     */
    public SpriteCache(
            BiFunction<SpriteType, Integer, T>
                    spriteGenerator) {

        this.spriteGenerator = Objects.requireNonNull(
                spriteGenerator,
                "Sprite generator must not be null"
        );
    }

    /**
     * Returns the sprite for the requested type and rotation.
     *
     * <p>Rotations are normalised to the range from zero
     * to 359 degrees. Only multiples of 90 degrees
     * are supported.</p>
     *
     * <p>Previously generated sprites are reused.
     * Otherwise, the generator creates and caches a new sprite.</p>
     *
     * @param spriteType the requested sprite category
     * @param rotation the requested rotation in degrees
     * @return the cached or newly generated sprite
     * @throws NullPointerException if the sprite type is null
     * @throws IllegalArgumentException if the rotation is not
     *         a multiple of 90 degrees
     * @throws IllegalStateException if the generator returns null
     */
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

    /**
     * Generates a sprite using the injected generator.
     *
     * @param key the sprite type and normalised rotation
     * @return the generated sprite
     * @throws IllegalStateException if the generator returns null
     */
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

    /**
     * Converts a rotation into its equivalent angle
     * between zero and 359 degrees.
     *
     * <p>Negative rotations and rotations exceeding
     * a full revolution are normalised using
     * {@link Math#floorMod(int, int)}.</p>
     *
     * @param rotation the original rotation in degrees
     * @return the equivalent normalised rotation
     * @throws IllegalArgumentException if the rotation
     *         is not a multiple of 90 degrees
     */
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

    /**
     * Returns the number of currently cached sprites.
     *
     * @return the number of distinct cached sprite keys
     */
    public int size() {

        return sprites.size();
    }
}