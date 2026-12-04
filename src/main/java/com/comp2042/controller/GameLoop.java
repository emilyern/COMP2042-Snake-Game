
package com.comp2042.controller;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class GameLoop {

    private final BooleanSupplier checkTermination;

    private final BooleanSupplier moveSnake;

    private final Runnable applyPowerUp;

    private final Runnable incrementScore;

    private final BooleanSupplier gameWon;

    private final Runnable spawnCoin;

    private final Consumer<Boolean> completeTick;

    // R11 - Inject gameplay operations independently
    // of JavaFX animation and graphical components.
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
