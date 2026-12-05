package com.comp2042.util;

public final class GameResources {

    private static final String VIEW_ROOT =
            "/resources/views/";

    private static final String IMAGE_ROOT =
            VIEW_ROOT + "res/";

    // F14 - Shared beige colour stylesheet.
    public static final String BEIGE_THEME_STYLESHEET =
            VIEW_ROOT + "beige-theme.css";

    public static final String MAIN_MENU_FXML =
            VIEW_ROOT + "MainMenu.fxml";

    public static final String MAIN_MENU_STYLESHEET =
            VIEW_ROOT + "main-menu.css";

    public static final String GAME_MODE_FXML =
            VIEW_ROOT + "GameModeSelection.fxml";

    public static final String GAME_MODE_STYLESHEET =
            VIEW_ROOT + "game-mode.css";

    public static final String DIFFICULTY_SELECTION_FXML =
            VIEW_ROOT + "DifficultySelection.fxml";

    public static final String DIFFICULTY_SELECTION_STYLESHEET =
            VIEW_ROOT + "difficulty-selection.css";

    // F03 - Instructions resources.

    public static final String INSTRUCTIONS_FXML =
            VIEW_ROOT + "Instructions.fxml";

    public static final String INSTRUCTIONS_STYLESHEET =
            VIEW_ROOT + "instructions.css";

    public static final String STYLESHEET =
            VIEW_ROOT + "styling.css";

    public static final String HUD_STYLESHEET =
            VIEW_ROOT + "hud.css";

    public static final String PAUSE_STYLESHEET =
            VIEW_ROOT + "pause.css";

    public static final String APPLICATION_ICON =
            IMAGE_ROOT + "SnakeLogoWhite.png";

    public static final String SNAKE_HEAD =
            IMAGE_ROOT + "snakehead.png";

    public static final String SNAKE_BODY =
            IMAGE_ROOT + "snakebody.png";

    public static final String SNAKE_TURN =
            IMAGE_ROOT + "snaketurnleft.png";

    public static final String SNAKE_TAIL =
            IMAGE_ROOT + "snaketail.png";

    public static final String NORMAL_COIN =
            IMAGE_ROOT + "redcoin.png";

    public static final String GOLD_COIN =
            IMAGE_ROOT + "goldcoin.png";

    public static final String RAINBOW_COIN =
            IMAGE_ROOT + "rainbowcoin.png";

    public static final String BLUE_COIN =
            IMAGE_ROOT + "bluecoin.png";

    public static final String SILVER_COIN =
            IMAGE_ROOT + "silvercoin.png";

    // F07 - Adventure level selection resources.

    public static final String LEVEL_SELECTION_FXML =
            VIEW_ROOT + "LevelSelection.fxml";

    public static final String LEVEL_SELECTION_STYLESHEET =
            VIEW_ROOT + "level-selection.css";

    public static final String ADVENTURE_HUD_STYLESHEET =
            VIEW_ROOT + "adventure-hud.css";

    // F06 - Timed power-up HUD stylesheet.

    public static final String POWER_UP_HUD_STYLESHEET =
            "/css/power-up-hud.css";

    public static final String SHIELD_COIN =
            IMAGE_ROOT + "shieldcoin.png";

    public static final String SLOW_MOTION_COIN =
            IMAGE_ROOT + "slowmotioncoin.png";

    public static final String LEADERBOARD_STYLESHEET =
            "/css/leaderboard.css";

    private GameResources() {
    }
}