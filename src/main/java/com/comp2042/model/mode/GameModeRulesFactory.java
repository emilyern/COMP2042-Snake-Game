package com.comp2042.model.mode;

import com.comp2042.model.GameConfig;

import java.util.Objects;

/**
 * Creates the appropriate completion strategy for
 * a configured gameplay mode.
 *
 * <p>This utility class centralises the selection
 * and construction of {@link GameModeRules}
 * implementations.</p>
 *
 * <p>Adventure Mode receives a strategy containing
 * its configured coin objective, while Endless Mode
 * receives a strategy based on available board capacity.</p>
 *
 * <p>The factory allows the game model to obtain the
 * appropriate strategy without directly constructing
 * individual mode-specific implementations.</p>
 *
 * @see GameConfig
 * @see GameModeRules
 * @see AdventureModeRules
 * @see EndlessModeRules
 */
public final class GameModeRulesFactory {

    /**
     * Prevents instantiation of this utility class.
     */
    private GameModeRulesFactory() {
    }

    /**
     * Creates the completion strategy associated with
     * the supplied game configuration.
     *
     * <p>The configured game mode determines which
     * strategy implementation is created. Adventure
     * configurations supply their coin objective
     * to the Adventure strategy.</p>
     *
     * @param config the configuration containing the
     *               selected gameplay mode and objective
     * @return the completion strategy appropriate for
     *         the selected gameplay mode
     * @throws NullPointerException if the configuration is null
     */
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