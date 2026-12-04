
package com.comp2042.controller;

import com.comp2042.model.Direction;

import javafx.scene.input.KeyCode;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

public final class InputHandler {

    private final InputState inputState;

    private final PlaybackControl playbackControl;

    private final FullscreenControl fullscreenControl;

    private final BooleanSupplier gameFinished;

    private final BooleanSupplier fullscreen;

    private final Runnable exitFullscreen;

    private final Runnable resetGame;

    private final BiConsumer<Direction, Direction> recordTurn;

    private final Runnable navigateToMenu;

    // R10 - Inject gameplay operations and supporting controls.
    public InputHandler(
            InputState inputState,
            PlaybackControl playbackControl,
            FullscreenControl fullscreenControl,
            BooleanSupplier gameFinished,
            BooleanSupplier fullscreen,
            Runnable exitFullscreen,
            Runnable resetGame,
            BiConsumer<Direction, Direction> recordTurn,
            Runnable navigateToMenu) {

        this.inputState = inputState;

        this.playbackControl = playbackControl;

        this.fullscreenControl = fullscreenControl;

        this.gameFinished = gameFinished;

        this.fullscreen = fullscreen;

        this.exitFullscreen = exitFullscreen;

        this.resetGame = resetGame;

        this.recordTurn = recordTurn;

        this.navigateToMenu = navigateToMenu;
    }

    // R10 - Return true when the original keyboard
    // event should be consumed.
    public boolean handle(
            KeyCode keyCode,
            boolean shiftDown) {

        // B14 - Ignore input after session disposal.
        if (playbackControl.isDisposed()) {

            return false;
        }

        // B13 - Pause and resume.
        if (keyCode == KeyCode.P) {

            playbackControl.onPauseKey(
                    gameFinished.getAsBoolean()
            );

            return false;
        }

        // R10 - Route directional movement.
        if (keyCode.isArrowKey()) {

            handleMovement(keyCode);

            return false;
        }

        // R10 - Route reset command.
        if (keyCode == KeyCode.TAB) {

            resetGame.run();

            return false;
        }

        // B19 - Delegate fullscreen keyboard controls.
        if (fullscreenControl.handleKey(
                keyCode,
                shiftDown
        )) {

            return true;
        }

        // B14/B19 - Handle fullscreen exit or menu navigation.
        if (keyCode == KeyCode.ESCAPE) {

            if (fullscreen.getAsBoolean()) {

                exitFullscreen.run();

                return true;
            }

            playbackControl.onExit(
                    navigateToMenu
            );
        }

        return false;
    }

    // R10 - Separate movement input from command routing.
    private void handleMovement(KeyCode keyCode) {

        if (!playbackControl.onArrow(
                gameFinished.getAsBoolean()
        )) {

            return;
        }

        Direction direction = toDirection(keyCode);

        // B02/B12 - Preserve direction validation
        // and one accepted input per movement tick.
        if (inputState.tryChangeDirection(direction)) {

            recordTurn.accept(
                    inputState.getLastDirection(),
                    inputState.getDirection()
            );
        }
    }

    // R10 - Centralise keyboard-to-direction mapping.
    private Direction toDirection(KeyCode keyCode) {

        return switch (keyCode) {

            case UP -> Direction.UP;

            case DOWN -> Direction.DOWN;

            case LEFT -> Direction.LEFT;

            case RIGHT -> Direction.RIGHT;

            default -> null;
        };
    }
}
