package com.comp2042.audio;

// F10 - Centralised sound effect definitions.

/**
 * Defines the sound effects available within the application.
 *
 * <p>Each enum constant identifies a particular audio event
 * and its associated classpath resource.</p>
 *
 * <p>Centralising resource definitions allows gameplay and
 * menu components to request sound effects without directly
 * referencing audio filenames.</p>
 *
 * @see AudioService
 * @see AudioManager
 * @see AudioEventListener
 */
public enum SoundEffect {

    /** Sound played when a Normal Coin is collected. */
    NORMAL_COIN("/audio/effects/normal-coin.wav"),

    /** Sound played when a Gold Coin is collected. */
    GOLD_COIN("/audio/effects/gold-coin.wav"),

    /** Sound associated with special power-up coin collection. */
    POWER_UP("/audio/effects/power-up.wav"),

    /** Sound played when Shield protection absorbs a collision. */
    SHIELD_HIT("/audio/effects/shield-hit.wav"),

    /** Sound associated with an unsuccessful gameplay outcome. */
    GAME_OVER("/audio/effects/game-over.wav"),

    /** Sound associated with a successful gameplay outcome. */
    VICTORY("/audio/effects/victory.wav"),

    /** Sound associated with supported menu interactions. */
    MENU_CLICK("/audio/effects/menu-click.wav"),

    /** Sound indicating that a previous high score has been exceeded. */
    NEW_HIGH_SCORE("/audio/effects/new-high-score.wav");

    /** Classpath location of the sound effect resource. */
    private final String resourcePath;

    /**
     * Associates a sound effect with its audio resource.
     *
     * @param resourcePath the classpath location of the audio file
     */
    SoundEffect(String resourcePath) {

        this.resourcePath = resourcePath;
    }

    /**
     * Returns the classpath location of this sound effect.
     *
     * @return the associated audio resource path
     */
    public String getResourcePath() {

        return resourcePath;
    }
}