package com.comp2042.model.mode;

public final class AdventureModeRules
        implements GameModeRules {

    private final int targetCoins;

    public AdventureModeRules(int targetCoins) {

        if (targetCoins <= 0) {

            throw new IllegalArgumentException(
                    "Adventure coin target must be positive"
            );
        }

        this.targetCoins = targetCoins;
    }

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