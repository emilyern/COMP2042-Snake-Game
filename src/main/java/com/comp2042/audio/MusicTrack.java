
package com.comp2042.audio;

// F10 - Background music definitions.
public enum MusicTrack {

    MAIN_MENU("/audio/music/main-menu.wav"),

    GAMEPLAY("/audio/music/gameplay.wav");

    private final String resourcePath;

    MusicTrack(String resourcePath) {

        this.resourcePath = resourcePath;
    }

    public String getResourcePath() {

        return resourcePath;
    }
}
