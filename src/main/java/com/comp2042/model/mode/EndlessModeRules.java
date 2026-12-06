package com.comp2042.model.mode;

/**
 * Implements the completion strategy for Endless Mode.
 *
 * <p>Unlike Adventure Mode, Endless gameplay does not
 * use a predefined level-specific coin objective.
 * Players attempt to survive and continue collecting
 * coins while increasing their score.</p>
 *
 * <p>The successful completion condition is reached
 * when the collected coin count reaches the available
 * board capacity.</p>
 *
 * <p>Fatal collisions and placement exhaustion are
 * handled separately from this completion strategy.</p>
 *
 * @see GameModeRules
 * @see AdventureModeRules
 * @see GameModeRulesFactory
 */
public final class EndlessModeRules
        implements GameModeRules {

    /**
     * Determines whether the Endless completion
     * condition has been satisfied.
     *
     * <p>Completion occurs when the number of collected
     * coins reaches or exceeds the available board
     * capacity.</p>
     *
     * <p>No fixed level objective is required.
     * Score points and difficulty do not directly
     * influence the completion calculation.</p>
     *
     * @param collectedCoins the number of collected coins
     * @param boardCapacity the maximum collectible coin count
     * @return {@code true} if the board-capacity completion
     *         condition has been satisfied; otherwise
     *         {@code false}
     */
    @Override
    public boolean isCompleted(
            int collectedCoins,
            int boardCapacity) {

        return collectedCoins >= boardCapacity;
    }
}