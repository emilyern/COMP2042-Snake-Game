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

    // R10 - Route keyboard commands.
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

        // F13 - Support arrow keys and WASD.
        Direction requestedDirection =
                toDirection(keyCode);

        if (requestedDirection != null) {

            handleMovement(requestedDirection);

            return false;
        }

        // R10 - Route reset command.
        if (keyCode == KeyCode.TAB) {

            resetGame.run();

            return false;
        }

        // B19 - Fullscreen keyboard controls.
        if (fullscreenControl.handleKey(
                keyCode,
                shiftDown
        )) {

            return true;
        }

        // B14/B19 - Fullscreen exit or menu navigation.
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

    /**
     * F13 - Routes both keyboard control schemes
     * through the same direction input buffer.
     */
    private void handleMovement(
            Direction requestedDirection) {

        if (!playbackControl.onArrow(
                gameFinished.getAsBoolean()
        )) {

            return;
        }

        var pending =
                inputState.getPendingDirections();

        Direction previousDirection =
                pending.isEmpty()
                        ? inputState.getDirection()
                        : pending.getLast();

        if (inputState.tryChangeDirection(
                requestedDirection
        )) {

            recordTurn.accept(
                    previousDirection,
                    requestedDirection
            );
        }
    }

    /**
     * F13 - Centralised keyboard-to-direction mapping.
     *
     * Both arrow keys and WASD support the same
     * movement directions.
     */
    private Direction toDirection(KeyCode keyCode) {

        return switch (keyCode) {

            case UP, W -> Direction.UP;

            case DOWN, S -> Direction.DOWN;

            case LEFT, A -> Direction.LEFT;

            case RIGHT, D -> Direction.RIGHT;

            default -> null;
        };
    }
}