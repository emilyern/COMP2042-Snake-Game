package com.comp2042.model.mode;

import com.comp2042.model.GameConfig;

import java.util.Objects;

public final class GameModeRulesFactory {

    private GameModeRulesFactory() {
    }

    public static GameModeRules create(
            GameConfig config) {

        Objects.requireNonNull(
                config,
                "Game configuration must not be null"
        );

        return switch (config.getGameMode()) {

            case ADVENTURE ->
                    new AdventureModeRules(
                            config.getAdventureCoinTarget()
                    );

            case ENDLESS ->
                    new EndlessModeRules();
        };
    }
}