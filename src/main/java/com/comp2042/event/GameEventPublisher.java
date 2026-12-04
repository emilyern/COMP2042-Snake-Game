
package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public final class GameEventPublisher {

    private final GameEventDispatcher dispatcher;

    private final IntSupplier score;

    private final Supplier<GameState> state;

    private final BooleanSupplier won;

    private final BooleanSupplier dead;

    public GameEventPublisher(
            GameEventDispatcher dispatcher,
            IntSupplier score,
            Supplier<GameState> state,
            BooleanSupplier won,
            BooleanSupplier dead) {

        this.dispatcher = Objects.requireNonNull(dispatcher);

        this.score = Objects.requireNonNull(score);

        this.state = Objects.requireNonNull(state);

        this.won = Objects.requireNonNull(won);

        this.dead = Objects.requireNonNull(dead);
    }

    // R13 - Publish a snapshot of current gameplay data.
    public void publish(GameEventType type) {

        publishEvent(type, null);
    }

    // R13 - Include metadata for the collected coin.
    public void coinCollected(CoinType coinType) {

        publishEvent(
                GameEventType.COIN_COLLECTED,
                coinType
        );
    }

    private void publishEvent(
            GameEventType type,
            CoinType coinType) {

        dispatcher.publish(
                new GameEvent(
                        type,
                        score.getAsInt(),
                        coinType,
                        state.get(),
                        won.getAsBoolean(),
                        dead.getAsBoolean()
                )
        );
    }

    // R13 - Publish notifications only after an
    // actual lifecycle transition has occurred.
    public void publishTransition(GameState previous) {

        Objects.requireNonNull(previous);

        GameState current = state.get();

        if (previous == current) {

            return;
        }

        switch (current) {

            case RUNNING -> {

                if (previous == GameState.READY) {

                    publish(GameEventType.GAME_STARTED);

                } else if (previous == GameState.PAUSED) {

                    publish(GameEventType.GAME_RESUMED);
                }
            }

            case PAUSED -> {

                publish(GameEventType.GAME_PAUSED);
            }

            case FINISHED -> {

                if (won.getAsBoolean()) {

                    publish(GameEventType.GAME_WON);

                } else if (dead.getAsBoolean()) {

                    publish(GameEventType.GAME_OVER);
                }
            }

            case READY, DISPOSED -> {

                // Reset and disposal events are published
                // explicitly by GameController.
            }
        }
    }
}
