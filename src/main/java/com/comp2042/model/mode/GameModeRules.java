package com.comp2042.model.mode;

public interface GameModeRules {

    boolean isCompleted(
            int collectedCoins,
            int boardCapacity
    );
}