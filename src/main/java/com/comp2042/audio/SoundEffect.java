
package com.comp2042.audio;

// F10 - Centralised sound effect definitions.
public enum SoundEffect {

    NORMAL_COIN("/audio/effects/normal-coin.wav"),

    GOLD_COIN("/audio/effects/gold-coin.wav"),

    POWER_UP("/audio/effects/power-up.wav"),

    SHIELD_HIT("/audio/effects/shield-hit.wav"),

    GAME_OVER("/audio/effects/game-over.wav"),

    VICTORY("/audio/effects/victory.wav"),

    MENU_CLICK("/audio/effects/menu-click.wav"),

    NEW_HIGH_SCORE("/audio/effects/new-high-score.wav");

    private final String resourcePath;

    SoundEffect(String resourcePath) {

        this.resourcePath = resourcePath;
    }

    public String getResourcePath() {

        return resourcePath;
    }
}
