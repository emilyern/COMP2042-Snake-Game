package com.comp2042.audio;

// F10 - Background music definitions.

/**
 * Defines the background music tracks available within the game.
 *
 * <p>Each track is associated with a classpath audio resource,
 * centralising resource locations and avoiding repeated
 * hardcoded paths throughout the application.</p>
 *
 * @see AudioService
 * @see AudioManager
 */
public enum MusicTrack {

    /** Background music used by the main menu and menu screens. */
    MAIN_MENU("/audio/music/main-menu.wav"),

    /** Background music used during gameplay. */
    GAMEPLAY("/audio/music/gameplay.wav");

    /** Classpath location of the music resource. */
    private final String resourcePath;

    /**
     * Associates a music track with its audio resource.
     *
     * @param resourcePath the classpath location of the audio file
     */
    MusicTrack(String resourcePath) {

        this.resourcePath = resourcePath;
    }

    /**
     * Returns the classpath location of this music track.
     *
     * @return the associated audio resource path
     */
    public String getResourcePath() {

        return resourcePath;
    }
}