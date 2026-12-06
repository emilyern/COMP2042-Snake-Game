package com.comp2042.model.mode;

/**
 * Defines the completion rules for a gameplay mode.
 *
 * <p>This interface represents the Strategy pattern,
 * allowing different gameplay modes to provide their
 * own completion conditions through a common contract.</p>
 *
 * <p>The game model delegates completion decisions to
 * the selected implementation instead of implementing
 * separate mode-specific algorithms internally.</p>
 *
 * @see AdventureModeRules
 * @see EndlessModeRules
 * @see GameModeRulesFactory
 */
public interface GameModeRules {

    /**
     * Determines whether the completion condition of
     * the selected gameplay mode has been satisfied.
     *
     * <p>The supplied board capacity represents the maximum
     * collectible coin count after accounting for the
     * initial snake length and occupied obstacle cells.</p>
     *
     * @param collectedCoins the number of collected coins
     * @param boardCapacity the maximum collectible coin count
     * @return {@code true} if the mode-specific completion
     *         condition has been satisfied; otherwise
     *         {@code false}
     */
    boolean isCompleted(
            int collectedCoins,
            int boardCapacity
    );
}