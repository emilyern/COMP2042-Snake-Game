package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * R13 - Constructs and publishes immutable gameplay events.
 *
 * <p>Obtains current gameplay information through injected
 * suppliers rather than directly depending on a particular
 * gameplay controller.</p>
 *
 * <p>Centralises event construction so that notifications
 * consistently include the current score, lifecycle state
 * and gameplay outcome flags.</p>
 *
 * <p>Also translates supported lifecycle transitions into
 * their corresponding gameplay event types.</p>
 *
 * @see GameEvent
 * @see GameEventDispatcher
 * @see GameState
 */
public final class GameEventPublisher {

    /** Dispatcher responsible for notifying registered observers. */
    private final GameEventDispatcher dispatcher;

    /** Supplier of the current gameplay score. */
    private final IntSupplier score;

    /** Supplier of the current gameplay lifecycle state. */
    private final Supplier<GameState> state;

    /** Supplier indicating whether gameplay has been won. */
    private final BooleanSupplier won;

    /** Supplier indicating whether the snake is dead. */
    private final BooleanSupplier dead;

    /**
     * Creates a publisher using injected gameplay data suppliers.
     *
     * <p>The suppliers are evaluated when events are
     * constructed, rather than capturing their values
     * only during publisher initialisation.</p>
     *
     * @param dispatcher the dispatcher receiving constructed events
     * @param score the supplier of the current gameplay score
     * @param state the supplier of the current gameplay state
     * @param won the supplier of the gameplay victory flag
     * @param dead the supplier of the snake death flag
     * @throws NullPointerException if any argument is null
     */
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

    /**
     * Publishes a gameplay event without coin metadata.
     *
     * <p>Coin collection notifications must instead use
     * {@link #coinCollected(CoinType)}.</p>
     *
     * @param type the type of gameplay event
     * @throws NullPointerException if the event type is null
     *         or requires coin metadata
     */
    public void publish(GameEventType type) {

        publishEvent(type, null);
    }

    // R13 - Include metadata for the collected coin.

    /**
     * Publishes a coin collection event containing
     * the collected coin's type.
     *
     * @param coinType the type of coin collected
     * @throws NullPointerException if the coin type is null
     */
    public void coinCollected(CoinType coinType) {

        publishEvent(
                GameEventType.COIN_COLLECTED,
                coinType
        );
    }

    /**
     * Constructs a gameplay event using current supplied values.
     *
     * <p>The immutable event is passed to the dispatcher
     * for synchronous delivery to registered observers.</p>
     *
     * <p>Event metadata is validated by the
     * {@link GameEvent} constructor.</p>
     *
     * @param type the gameplay event type
     * @param coinType the collected coin type, or null
     *                 for non-collection events
     */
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

    /**
     * Publishes a notification for a supported lifecycle transition.
     *
     * <p>No notification is published when the previous
     * and current gameplay states are identical.</p>
     *
     * <p>Transitions from READY to RUNNING produce a
     * start event, while transitions from PAUSED to
     * RUNNING produce a resume event.</p>
     *
     * <p>A transition to PAUSED produces a pause event.
     * A transition to FINISHED produces a victory event
     * when the victory flag is set, otherwise a game-over
     * event when the death flag is set.</p>
     *
     * <p>Reset and disposal events are published separately
     * by the gameplay controller.</p>
     *
     * @param previous the gameplay state before the transition
     * @throws NullPointerException if the previous state is null
     */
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