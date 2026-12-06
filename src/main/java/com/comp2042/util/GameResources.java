package com.comp2042.util;

/**
 * R15 - Centralised definitions of application resource paths.
 *
 * <p>Provides shared classpath locations for FXML layouts,
 * CSS stylesheets, application icons and gameplay sprites.</p>
 *
 * <p>Centralising resource paths avoids duplicated string
 * literals throughout controllers and presentation classes.
 * Resource locations can therefore be maintained consistently
 * without changing every dependent component.</p>
 *
 * <p>This class defines resource locations only.
 * Resource resolution, loading and error handling are
 * delegated to {@link ResourceLoader}.</p>
 *
 * @see ResourceLoader
 */
public final class GameResources {

    /** Root classpath directory containing application views. */
    private static final String VIEW_ROOT =
            "/resources/views/";

    /** Root classpath directory containing graphical resources. */
    private static final String IMAGE_ROOT =
            VIEW_ROOT + "res/";

    // F14 - Shared beige colour stylesheet.

    /** Shared stylesheet defining the application's beige theme. */
    public static final String BEIGE_THEME_STYLESHEET =
            VIEW_ROOT + "beige-theme.css";

    /** FXML layout for the main-menu screen. */
    public static final String MAIN_MENU_FXML =
            VIEW_ROOT + "MainMenu.fxml";

    /** Dedicated stylesheet for the main-menu screen. */
    public static final String MAIN_MENU_STYLESHEET =
            VIEW_ROOT + "main-menu.css";

    /** FXML layout for gameplay mode selection. */
    public static final String GAME_MODE_FXML =
            VIEW_ROOT + "GameModeSelection.fxml";

    /** Stylesheet for gameplay mode selection. */
    public static final String GAME_MODE_STYLESHEET =
            VIEW_ROOT + "game-mode.css";

    /** FXML layout for Endless difficulty selection. */
    public static final String DIFFICULTY_SELECTION_FXML =
            VIEW_ROOT + "DifficultySelection.fxml";

    /** Stylesheet for Endless difficulty selection. */
    public static final String DIFFICULTY_SELECTION_STYLESHEET =
            VIEW_ROOT + "difficulty-selection.css";

    // F03 - Instructions resources.

    /** FXML layout for the gameplay instructions screen. */
    public static final String INSTRUCTIONS_FXML =
            VIEW_ROOT + "Instructions.fxml";

    /** Stylesheet for the gameplay instructions screen. */
    public static final String INSTRUCTIONS_STYLESHEET =
            VIEW_ROOT + "instructions.css";

    /** General gameplay stylesheet. */
    public static final String STYLESHEET =
            VIEW_ROOT + "styling.css";

    /** Stylesheet for the gameplay heads-up display. */
    public static final String HUD_STYLESHEET =
            VIEW_ROOT + "hud.css";

    /** Stylesheet for the gameplay pause overlay. */
    public static final String PAUSE_STYLESHEET =
            VIEW_ROOT + "pause.css";

    /** Application window icon and Snake logo. */
    public static final String APPLICATION_ICON =
            IMAGE_ROOT + "SnakeLogoWhite.png";

    /** Sprite representing the snake's head. */
    public static final String SNAKE_HEAD =
            IMAGE_ROOT + "snakehead.png";

    /** Sprite representing a straight snake body segment. */
    public static final String SNAKE_BODY =
            IMAGE_ROOT + "snakebody.png";

    /** Base sprite representing a turning snake body segment. */
    public static final String SNAKE_TURN =
            IMAGE_ROOT + "snaketurnleft.png";

    /** Sprite representing the snake's tail. */
    public static final String SNAKE_TAIL =
            IMAGE_ROOT + "snaketail.png";

    /** Sprite representing a Normal Coin. */
    public static final String NORMAL_COIN =
            IMAGE_ROOT + "redcoin.png";

    /** Sprite representing a Gold Coin. */
    public static final String GOLD_COIN =
            IMAGE_ROOT + "goldcoin.png";

    /** Sprite representing a Rainbow Coin. */
    public static final String RAINBOW_COIN =
            IMAGE_ROOT + "rainbowcoin.png";

    /** Sprite representing a Blue Coin. */
    public static final String BLUE_COIN =
            IMAGE_ROOT + "bluecoin.png";

    /** Sprite representing a Silver Coin. */
    public static final String SILVER_COIN =
            IMAGE_ROOT + "silvercoin.png";

    // F07 - Adventure level selection resources.

    /** FXML layout for Adventure level selection. */
    public static final String LEVEL_SELECTION_FXML =
            VIEW_ROOT + "LevelSelection.fxml";

    /** Stylesheet for Adventure level selection. */
    public static final String LEVEL_SELECTION_STYLESHEET =
            VIEW_ROOT + "level-selection.css";

    /** Stylesheet for the Adventure objective display. */
    public static final String ADVENTURE_HUD_STYLESHEET =
            VIEW_ROOT + "adventure-hud.css";

    // F06 - Timed power-up HUD stylesheet.

    /** Stylesheet for the active timed power-up display. */
    public static final String POWER_UP_HUD_STYLESHEET =
            "/css/power-up-hud.css";

    /** Sprite representing a Shield Coin. */
    public static final String SHIELD_COIN =
            IMAGE_ROOT + "shieldcoin.png";

    /** Sprite representing a Slow Motion Coin. */
    public static final String SLOW_MOTION_COIN =
            IMAGE_ROOT + "slowmotioncoin.png";

    /** Stylesheet for the leaderboard screen. */
    public static final String LEADERBOARD_STYLESHEET =
            "/css/leaderboard.css";

    /**
     * Prevents instantiation of this resource constants class.
     */
    private GameResources() {
    }
}