package com.comp2042.view;

import com.comp2042.event.GameEvent;
import com.comp2042.event.GameEventType;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.PowerUpSnapshot;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

import java.util.Objects;

/**
 * Coordinates the graphical presentation of a gameplay session.
 *
 * <p>Acts as the main gameplay view within the application's
 * Model-View-Controller architecture. Board rendering, score
 * presentation, active power-ups and gameplay information
 * are delegated to specialised view components.</p>
 *
 * <p>F14 introduces responsive gameplay guides without
 * changing the original gameplay board dimensions.</p>
 *
 * <p>Presentation events are received through
 * {@link #onGameEvent(GameEvent)}, allowing the displayed
 * score and objectives to remain consistent with gameplay.</p>
 *
 * <p>This class does not determine movement, scoring,
 * collision or game completion rules.</p>
 *
 * <p>Graphical operations are intended to execute on the
 * JavaFX Application Thread.</p>
 *
 * @see BoardRenderer
 * @see HudView
 * @see PowerUpHud
 * @see GameplayBoardPane
 * @see GameEvent
 */
public class GameView {

    /** Game model supplying the current gameplay information. */
    private final Game game;

    /** Renderer responsible for drawing the gameplay board. */
    private final BoardRenderer boardRenderer;

    /** Heads-up display presenting the current score. */
    private HudView hudView;

    // F06 - Active power-up presentation.

    /** Heads-up display presenting active timed power-ups. */
    private PowerUpHud powerUpHud;

    // F14 - Gameplay information layout.

    /** Container positioning the board and optional gameplay guides. */
    private GameplayBoardPane boardPane;

    /**
     * Creates a gameplay view for the supplied game model.
     *
     * <p>The board renderer is initialised using the game's
     * configuration. The graphical scene and HUD components
     * are created separately.</p>
     *
     * @param game the game model supplying gameplay information
     * @throws NullPointerException if the game is null
     */
    public GameView(Game game) {

        this.game = Objects.requireNonNull(game);

        this.boardRenderer =
                new BoardRenderer(game);
    }

    /**
     * Creates the graphical scene for a gameplay session.
     *
     * <p>The initial scene dimensions are calculated from
     * the unscaled board dimensions, HUD heights and padding.</p>
     *
     * <p>The score HUD occupies the top section, the
     * gameplay board and guides occupy the centre section,
     * and the active power-up HUD occupies the bottom section.</p>
     *
     * <p>The information guides use available space around
     * the board rather than increasing the original
     * gameplay scene dimensions.</p>
     *
     * @param snake the snake to render initially
     * @param coin the coin to render initially
     * @return the newly constructed gameplay scene
     */
    public Scene createScene(
            Snake snake,
            Coin coin) {

        BorderPane root = new BorderPane();

        root.setPadding(
                new Insets(HudLayoutCalculator.PADDING)
        );

        double boardWidth =
                boardRenderer.getBaseWidth();

        double boardHeight =
                boardRenderer.getBaseHeight();

        // Preserve the original gameplay scene dimensions.

        Scene scene = new Scene(

                root,

                boardWidth
                        + 2 * HudLayoutCalculator.PADDING,

                boardHeight
                        + HudLayoutCalculator.HUD_HEIGHT
                        + PowerUpHud.HEIGHT
                        + 2 * HudLayoutCalculator.PADDING
        );

        makeScene(
                scene,
                snake,
                coin
        );

        // F14 - Display controls, the game objective
        // and the coin reference guide.

        boardPane = new GameplayBoardPane(

                boardRenderer.getCanvas(),

                game
        );

        root.setTop(
                hudView.getContainer()
        );

        root.setCenter(boardPane);

        root.setBottom(
                powerUpHud.getContainer()
        );

        return scene;
    }

    /**
     * Initialises the gameplay canvas and HUD components.
     *
     * <p>Creates the canvas, renders the initial snake
     * and coin, and initialises the score and active
     * power-up displays.</p>
     *
     * <p>Despite its name, this method does not attach
     * the components to the supplied scene. Scene
     * composition is performed by
     * {@link #createScene(Snake, Coin)}.</p>
     *
     * @param scene the gameplay scene; retained in the
     *              method signature but not directly used
     * @param snake the initial snake
     * @param coin the initial collectible coin
     */
    public void makeScene(
            Scene scene,
            Snake snake,
            Coin coin) {

        boardRenderer.initialiseCanvas();

        boardRenderer.render(
                coin,
                snake
        );

        hudView = new HudView(
                game.getScorePoints()
        );

        powerUpHud = new PowerUpHud();
    }

    /**
     * Updates graphical presentation for the requested display mode.
     *
     * <p>Board scaling and rendering are delegated to the
     * board renderer. The score HUD's font configuration
     * is updated when the HUD exists.</p>
     *
     * <p>The gameplay board container is also requested
     * to recalculate its sidebar layout when available.</p>
     *
     * @param fullscreen whether fullscreen mode is active
     * @param obstacle the current obstacle model
     * @param snake the current snake
     * @param coin the current collectible coin
     */
    public void applyFullscreenLayout(
            boolean fullscreen,
            Obstacle obstacle,
            Snake snake,
            Coin coin) {

        boardRenderer.applyFullscreenLayout(
                fullscreen,
                obstacle,
                snake,
                coin
        );

        if (hudView != null) {

            hudView.applyFonts(fullscreen);
        }

        // F14 - Recalculate available sidebar space.

        if (boardPane != null) {

            boardPane.requestLayout();
        }
    }

    /**
     * Renders the current gameplay board and refreshes objectives.
     *
     * <p>Board drawing is delegated to {@link BoardRenderer}.
     * The objective guide is refreshed afterwards so that
     * its displayed information reflects the current game state.</p>
     *
     * @param coin the current collectible coin
     * @param snake the current snake
     * @param obstacle the current obstacle model
     */
    public void render(
            Coin coin,
            Snake snake,
            Obstacle obstacle) {

        boardRenderer.render(
                coin,
                snake,
                obstacle
        );

        // F14 - Keep objective information consistent
        // with the current gameplay state.

        refreshObjective();
    }

    /**
     * Records a graphical direction change at the snake's head.
     *
     * <p>The recorded information is used to display
     * correctly oriented corner sprites as the snake
     * moves through the corresponding position.</p>
     *
     * @param snake the snake supplying the turn position
     * @param previousDirection the direction before the turn
     * @param currentDirection the direction after the turn
     */
    public void turnDir(
            Snake snake,
            Direction previousDirection,
            Direction currentDirection) {

        boardRenderer.recordTurn(
                snake,
                previousDirection,
                currentDirection
        );
    }

    // F11 - Restore saved snake corner graphics.

    /**
     * Reconstructs graphical turn information for a restored snake.
     *
     * <p>Delegates reconstruction of corner orientations
     * to the board renderer using the restored body geometry.</p>
     *
     * @param snake the restored snake
     */
    public void restoreTurns(Snake snake) {

        boardRenderer.restoreTurns(snake);
    }

    /**
     * Clears recorded graphical turns.
     *
     * <p>Used when gameplay is restarted so that turn
     * information from an earlier attempt is discarded.</p>
     */
    public void resetTurns() {

        boardRenderer.resetTurns();
    }

    /**
     * Refreshes the score label using the current game model.
     *
     * <p>The score label is updated only when the HUD
     * has been initialised. The objective guide is also
     * refreshed when available.</p>
     */
    public void updateScoreLabel() {

        if (hudView != null) {

            hudView.updateScore(
                    game.getScorePoints()
            );
        }

        refreshObjective();
    }

    /**
     * Processes a gameplay event affecting presentation.
     *
     * <p>Presentation-update events supply the score
     * displayed by the main HUD.</p>
     *
     * <p>The objective guide is refreshed for every
     * non-null event received by this method, regardless
     * of whether the event updates the score label.</p>
     *
     * <p>This method supports Observer-style communication
     * between gameplay coordination and presentation.</p>
     *
     * @param event the gameplay event received by the view
     * @throws NullPointerException if the event is null
     */
    public void onGameEvent(GameEvent event) {

        Objects.requireNonNull(event);

        if (event.type()
                == GameEventType.PRESENTATION_UPDATED
                && hudView != null) {

            hudView.updateScore(
                    event.score()
            );
        }

        // F14 - Refresh objectives after existing
        // gameplay presentation updates.

        refreshObjective();
    }

    // F06 - Display immutable power-up snapshots.

    /**
     * Updates the active power-up display.
     *
     * <p>The supplied snapshot represents current active
     * effects and their remaining durations. The operation
     * is ignored when the power-up HUD has not yet been
     * initialised.</p>
     *
     * @param snapshot the immutable active power-up state
     */
    public void updatePowerUps(
            PowerUpSnapshot snapshot) {

        if (powerUpHud != null) {

            powerUpHud.update(snapshot);
        }
    }

    /**
     * F14 - Refreshes the information sidebar
     * without modifying gameplay logic.
     *
     * <p>The update is delegated to the board container
     * only when the container has been initialised.</p>
     */
    private void refreshObjective() {

        if (boardPane != null) {

            boardPane.refreshObjective();
        }
    }
}