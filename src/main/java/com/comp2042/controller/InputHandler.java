package com.comp2042.controller;

import com.comp2042.model.Direction;

import javafx.scene.input.KeyCode;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/**
 * Routes gameplay keyboard commands to their corresponding
 * controller operations.
 *
 * <p>This class translates JavaFX keyboard input into
 * movement, pause, restart, fullscreen and navigation
 * commands. Movement inputs are delegated to
 * {@link InputState}, while lifecycle decisions are
 * delegated to {@link PlaybackControl}.</p>
 *
 * <p>Gameplay operations are injected through callbacks
 * and functional interfaces, reducing direct dependencies
 * on the concrete gameplay controller and window.</p>
 *
 * <p>F13 adds support for WASD controls alongside the
 * existing arrow-key movement controls.</p>
 *
 * @see InputState
 * @see PlaybackControl
 * @see FullscreenControl
 */
public final class InputHandler {

    /** Movement state and pending direction buffer. */
    private final InputState inputState;

    /** Controller responsible for gameplay lifecycle decisions. */
    private final PlaybackControl playbackControl;

    /** Controller responsible for fullscreen keyboard commands. */
    private final FullscreenControl fullscreenControl;

    /** Supplies whether gameplay has finished. */
    private final BooleanSupplier gameFinished;

    /** Supplies the actual fullscreen state. */
    private final BooleanSupplier fullscreen;

    /** Operation that exits fullscreen mode. */
    private final Runnable exitFullscreen;

    /** Operation that resets the current game. */
    private final Runnable resetGame;

    /** Callback receiving the previous and accepted directions. */
    private final BiConsumer<Direction, Direction> recordTurn;

    /** Operation that navigates back to the main menu. */
    private final Runnable navigateToMenu;

    // R10 - Inject gameplay operations and supporting controls.

    /**
     * Creates a keyboard input handler with its supporting
     * controllers and gameplay operations.
     *
     * <p>Dependencies are supplied by the caller rather than
     * constructed internally. This allows input handling
     * to be tested using independent callbacks.</p>
     *
     * @param inputState the movement input state
     * @param playbackControl the gameplay lifecycle controller
     * @param fullscreenControl the fullscreen command controller
     * @param gameFinished the supplier of gameplay completion state
     * @param fullscreen the supplier of actual fullscreen state
     * @param exitFullscreen the operation for leaving fullscreen
     * @param resetGame the operation for restarting gameplay
     * @param recordTurn the callback receiving accepted direction changes
     * @param navigateToMenu the operation for returning to the main menu
     */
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

    /**
     * Processes a gameplay keyboard command.
     *
     * <p>Input is ignored when the gameplay session has
     * already been disposed.</p>
     *
     * <p>Supported commands include pause and resume,
     * movement using arrows or WASD, restarting with TAB,
     * fullscreen controls and ESC navigation.</p>
     *
     * <p>ESC exits fullscreen when fullscreen mode is active.
     * Otherwise, menu navigation is delegated to the
     * playback controller.</p>
     *
     * <p>The Boolean result indicates whether a fullscreen
     * command was handled. Other gameplay commands may be
     * processed successfully while returning false.</p>
     *
     * @param keyCode the JavaFX keyboard code
     * @param shiftDown whether the Shift modifier is pressed
     * @return {@code true} when a fullscreen keyboard
     *         command or fullscreen exit is handled;
     *         otherwise {@code false}
     */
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
     *
     * <p>The playback controller first determines whether
     * movement input is currently permitted. If movement
     * is rejected, the input buffer remains unchanged.</p>
     *
     * <p>Accepted requests are queued through the input
     * state. The turn-recording callback is invoked only
     * when the direction is successfully added to the buffer.</p>
     *
     * <p>The recorded previous direction is either the
     * current direction or the last queued direction,
     * depending on whether pending inputs already exist.</p>
     *
     * @param requestedDirection the requested snake direction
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
     * <p>Both arrow keys and WASD support the same
     * movement directions.</p>
     *
     * <p>Non-movement keyboard commands are not translated
     * into movement directions.</p>
     *
     * @param keyCode the keyboard code to translate
     * @return the corresponding direction, or null if
     *         the key is not a movement command
     * @throws NullPointerException if the key code is null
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