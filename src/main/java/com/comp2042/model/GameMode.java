package com.comp2042.model;

/**
 * Defines the supported game modes.
 *
 * <p>Game modes distinguish objective-based Adventure gameplay from score-based Endless gameplay.</p>
 *
 * <p>The selected mode is used when configuring game rules, resolving session outcomes and categorising saved games and leaderboard entries.</p>
 *
 * @see GameConfig
 * @see Game
 * @see GameOutcome
 */
public enum GameMode {

    /**
     * Objective-based gameplay in which players complete levels by achieving their configured coin targets.
     */
    ADVENTURE,

    /**
     * Score-based gameplay in which players attempt to survive and achieve the highest possible score under a selected difficulty profile.
     */
    ENDLESS
}