package com.comp2042.model.mode;

/**
 * Implements the completion strategy for Adventure Mode.
 *
 * <p>Adventure gameplay is completed when the player
 * collects the required number of coins for the
 * configured level.</p>
 *
 * <p>The effective coin target is limited by the
 * available board capacity. This prevents the completion
 * condition from requiring more coins than the board
 * can accommodate.</p>
 *
 * <p>This strategy does not manage level unlocking,
 * score presentation or gameplay transitions.
 * Those responsibilities belong to other components.</p>
 *
 * @see GameModeRules
 * @see EndlessModeRules
 * @see GameModeRulesFactory
 */
public final class AdventureModeRules
        implements GameModeRules {

    /** Configured coin collection objective. */
    private final int targetCoins;

    /**
     * Creates an Adventure completion strategy using
     * the specified coin objective.
     *
     * @param targetCoins the positive number of coins
     *                    required for completion
     * @throws IllegalArgumentException if the configured
     *         coin target is zero or negative
     */
    public AdventureModeRules(int targetCoins) {

        if (targetCoins <= 0) {

            throw new IllegalArgumentException(
                    "Adventure coin target must be positive"
            );
        }

        this.targetCoins = targetCoins;
    }

    /**
     * Determines whether the Adventure objective
     * has been achieved.
     *
     * <p>The effective objective is the smaller of the
     * configured coin target and the available board
     * capacity.</p>
     *
     * <p>Completion occurs when the collected coin count
     * reaches or exceeds this effective objective.
     * Score points do not influence this decision.</p>
     *
     * @param collectedCoins the number of collected coins
     * @param boardCapacity the maximum collectible coin count
     * @return {@code true} if the effective Adventure
     *         objective has been achieved; otherwise
     *         {@code false}
     */
    @Override
    public boolean isCompleted(
            int collectedCoins,
            int boardCapacity) {

        int effectiveTarget = Math.min(
                targetCoins,
                boardCapacity
        );

        return collectedCoins >= effectiveTarget;
    }
}