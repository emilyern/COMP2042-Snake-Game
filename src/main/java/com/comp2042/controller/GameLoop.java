package com.comp2042.controller;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Coordinates the operations performed during a gameplay tick.
 *
 * <p>This class separates gameplay update sequencing from
 * JavaFX animation and graphical presentation. The required
 * gameplay operations are provided through injected callbacks,
 * allowing the update sequence to be tested independently
 * of the animation system.</p>
 *
 * <p>Each tick checks termination, attempts snake movement,
 * processes coin collection, evaluates the completion condition
 * and coordinates the final presentation update.</p>
 *
 * <p>Coin effects are applied before evaluating victory so
 * that changes to board capacity, such as additional obstacle
 * generation, are considered by the completion rules.</p>
 *
 * @see GameController
 * @see InputState
 */
public final class GameLoop {

    /** Checks whether gameplay should terminate before movement. */
    private final BooleanSupplier checkTermination;

    /** Attempts movement and reports whether a coin was collected. */
    private final BooleanSupplier moveSnake;

    /** Applies the collected coin's gameplay effect. */
    private final Runnable applyPowerUp;

    /** Updates the score and collection state after collecting a coin. */
    private final Runnable incrementScore;

    /** Evaluates whether the game completion condition is satisfied. */
    private final BooleanSupplier gameWon;

    /** Generates a replacement coin when gameplay continues. */
    private final Runnable spawnCoin;

    /** Completes the movement tick using the victory result. */
    private final Consumer<Boolean> completeTick;

    // R11 - Inject gameplay operations independently
    // of JavaFX animation and graphical components.

    /**
     * Creates a gameplay loop with the required update operations.
     *
     * <p>The caller supplies the concrete implementations
     * of movement, scoring, power-up application, victory
     * detection, coin placement and presentation updates.</p>
     *
     * <p>This constructor-based dependency injection supports
     * deterministic testing of gameplay operation order.</p>
     *
     * @param checkTermination the operation checking whether
     *                         the tick must terminate early
     * @param moveSnake the movement operation returning whether
     *                  a coin was collected
     * @param applyPowerUp the operation applying the collected
     *                     coin's effect
     * @param incrementScore the operation updating collection
     *                       and scoring state
     * @param gameWon the supplier of the completion condition
     * @param spawnCoin the operation generating a replacement coin
     * @param completeTick the operation completing the update,
     *                     receiving whether collection caused victory
     */
    public GameLoop(
            BooleanSupplier checkTermination,
            BooleanSupplier moveSnake,
            Runnable applyPowerUp,
            Runnable incrementScore,
            BooleanSupplier gameWon,
            Runnable spawnCoin,
            Consumer<Boolean> completeTick) {

        this.checkTermination = checkTermination;

        this.moveSnake = moveSnake;

        this.applyPowerUp = applyPowerUp;

        this.incrementScore = incrementScore;

        this.gameWon = gameWon;

        this.spawnCoin = spawnCoin;

        this.completeTick = completeTick;
    }

    // R11 - Execute one complete gameplay update.

    /**
     * Executes one complete gameplay update.
     *
     * <p>The gameplay operations are performed in the
     * following order:</p>
     *
     * <ol>
     *     <li>Check whether gameplay has terminated.</li>
     *     <li>Attempt to move the snake.</li>
     *     <li>Apply the collected coin's effect, if applicable.</li>
     *     <li>Update scoring and collection state.</li>
     *     <li>Evaluate victory after collection.</li>
     *     <li>Generate a replacement coin only if the
     *         collection did not complete the game.</li>
     *     <li>Complete the movement tick.</li>
     * </ol>
     *
     * <p>If the initial termination check succeeds,
     * no further operations are performed.</p>
     *
     * <p>When no coin is collected, power-up application,
     * score updates, the post-collection victory check and
     * replacement coin generation are skipped.</p>
     *
     * <p>A winning collection still completes its final
     * movement tick, ensuring the caller can present
     * the resulting gameplay state.</p>
     */
    public void tick() {

        // B15 - Prevent movement after termination.
        if (checkTermination.getAsBoolean()) {

            return;
        }

        // B09 - Movement and collection remain atomic.
        boolean collected = moveSnake.getAsBoolean();

        boolean wonAfterCollection = false;

        if (collected) {

            // R07 - Apply the collected coin's effect.
            applyPowerUp.run();

            incrementScore.run();

            // B03/B04 - Check victory after applying
            // power-up effects and updating the score.
            wonAfterCollection = gameWon.getAsBoolean();

            // B10 - Do not request another coin
            // after the winning collection.
            if (!wonAfterCollection) {

                spawnCoin.run();
            }
        }

        // B03 - Complete the final winning tick.
        completeTick.accept(wonAfterCollection);
    }

    // R11 - Extract movement-tick presentation coordination.

    /**
     * Coordinates input completion and presentation updates
     * at the end of a movement tick.
     *
     * <p>The input-completion operation is executed first.
     * The board is then drawn when the supplied rendering
     * condition permits drawing or when the current
     * collection has completed the game.</p>
     *
     * <p>The final winning movement is always rendered,
     * regardless of the ordinary drawing condition.</p>
     *
     * <p>The display-update operation is invoked after
     * the optional board rendering operation.</p>
     *
     * @param wonAfterCollection whether the current coin
     *                           collection completed the game
     * @param clearInput the operation completing the movement input
     * @param shouldDraw the supplier determining whether
     *                   ordinary board rendering is required
     * @param drawBoard the operation rendering the game board
     * @param updateDisplay the operation updating score
     *                      and gameplay outcome presentation
     */
    static void finishMovementTick(
            boolean wonAfterCollection,
            Runnable clearInput,
            BooleanSupplier shouldDraw,
            Runnable drawBoard,
            Runnable updateDisplay) {

        // B12 - Unlock input for the next movement tick.
        clearInput.run();

        // B03 - Always draw the final winning movement.
        if (wonAfterCollection
                || shouldDraw.getAsBoolean()) {

            drawBoard.run();
        }

        // Update score and game-end presentation.
        updateDisplay.run();
    }
}