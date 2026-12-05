package com.comp2042.model.mode;

public final class EndlessModeRules
        implements GameModeRules {

    @Override
    public boolean isCompleted(
            int collectedCoins,
            int boardCapacity) {

        return collectedCoins >= boardCapacity;
    }
}