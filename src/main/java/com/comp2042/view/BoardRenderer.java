package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.model.powerup.Coin;

import com.comp2042.util.ResourceLoader;
import com.comp2042.util.ScaleCalculator;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.List;
import java.util.Objects;

// R12 - Separate gameplay board rendering from HUD presentation.

/**
 * Renders the Snake gameplay board using a JavaFX canvas.
 *
 * <p>Responsible for drawing the board background, coin,
 * snake and obstacles independently of score presentation
 * and other HUD components.</p>
 *
 * <p>Grid coordinates are converted into graphical
 * coordinates using the configured cell multiplier
 * and current display scale.</p>
 *
 * <p>Rotated snake sprites are reused through
 * {@link SpriteCache}. Graphical corner orientations
 * are maintained through {@link TurnTracker}.</p>
 *
 * <p>Fullscreen rendering preserves the board's
 * proportions while reserving space for the HUD.
 * The underlying gameplay coordinates and dimensions
 * remain unchanged.</p>
 *
 * <p>F11 - Supports rebuilding graphical body turns
 * from restored snake geometry.</p>
 *
 * <p>Rendering operations require an initialised canvas
 * and are intended to execute on the JavaFX Application
 * Thread.</p>
 *
 * @see GameView
 * @see SpriteCache
 * @see TurnTracker
 * @see HudLayoutCalculator
 */
public final class BoardRenderer {

    /** Game model supplying board configuration and appearance. */
    private final Game game;

    /** Canvas displaying the gameplay board. */
    private Canvas gridCanvas;

    /** Graphics context used for canvas rendering. */
    private GraphicsContext gc;

    /** Unscaled board width in pixels. */
    private final double initX;

    /** Unscaled board height in pixels. */
    private final double initY;

    /** Current graphical scaling factor. */
    private double fullScale = 1.0;

    /** Original head artwork used to generate rotated sprites. */
    private final ImageView imageHead =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snakehead.png"
                    )
            );

    /** Original straight body artwork. */
    private final ImageView imageBody =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snakebody.png"
                    )
            );

    /** Original corner body artwork. */
    private final ImageView imageTurn =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snaketurnleft.png"
                    )
            );

    /** Original tail artwork. */
    private final ImageView imageTail =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snaketail.png"
                    )
            );

    /** Stores graphical turns at individual board positions. */
    private final TurnTracker turnTracker;

    /** Shared settings for transparent sprite snapshots. */
    private final SnapshotParameters snapshotParameters =
            new SnapshotParameters();

    /** Cache of generated and rotated snake sprites. */
    private final SpriteCache<Image> spriteCache =
            new SpriteCache<>(this::generateSprite);

    /**
     * Creates a renderer for the supplied gameplay model.
     *
     * <p>Calculates the unscaled graphical board dimensions
     * and creates a turn tracker matching the game grid.
     * Sprite snapshots are configured with a transparent
     * background.</p>
     *
     * <p>The canvas itself is created separately through
     * {@link #initialiseCanvas()}.</p>
     *
     * @param game the game supplying board dimensions and settings
     * @throws NullPointerException if the game is null
     */
    public BoardRenderer(Game game) {

        this.game = Objects.requireNonNull(game);

        initX =
                game.getWidth()
                        * game.getMultiplier();

        initY =
                game.getHeight()
                        * game.getMultiplier();

        turnTracker = TurnTracker.forBoard(
                game.getWidth(),
                game.getHeight()
        );

        snapshotParameters.setFill(
                Color.TRANSPARENT
        );
    }

    // =====================================================
    // Canvas initialisation
    // =====================================================

    /**
     * Creates a new canvas using the unscaled board dimensions.
     *
     * <p>Resets the graphical scale to one and obtains
     * the graphics context for subsequent rendering.</p>
     */
    public void initialiseCanvas() {

        fullScale = 1.0;

        gridCanvas = new Canvas(
                initX,
                initY
        );

        gc = gridCanvas.getGraphicsContext2D();
    }

    /**
     * Returns the current gameplay canvas.
     *
     * @return the canvas, or null before initialisation
     */
    public Canvas getCanvas() {

        return gridCanvas;
    }

    /**
     * Returns the unscaled graphical board width.
     *
     * @return the base width in pixels
     */
    public double getBaseWidth() {

        return initX;
    }

    /**
     * Returns the unscaled graphical board height.
     *
     * @return the base height in pixels
     */
    public double getBaseHeight() {

        return initY;
    }

    // =====================================================
    // Fullscreen layout
    // =====================================================

    /**
     * Updates the board size for the requested display mode.
     *
     * <p>Fullscreen mode calculates a uniform scale using
     * the primary screen's visual bounds and available
     * space after reserving both HUD sections and padding.</p>
     *
     * <p>Windowed mode restores the original scale of one.
     * The canvas is resized and the current gameplay
     * state is rendered again.</p>
     *
     * @param fullscreen whether fullscreen layout is requested
     * @param obstacle the current obstacle model
     * @param snake the current snake
     * @param coin the current collectible coin
     * @throws IllegalArgumentException if the fullscreen
     *         dimensions cannot produce a valid board scale
     */
    public void applyFullscreenLayout(
            boolean fullscreen,
            Obstacle obstacle,
            Snake snake,
            Coin coin) {

        if (fullscreen) {

            double windowWidth =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getWidth();

            double windowHeight =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getHeight();

            // F06 - Reserve space for both HUD sections.

            fullScale =
                    HudLayoutCalculator.calculateScale(
                            windowWidth,
                            windowHeight,
                            initX,
                            initY,
                            HudLayoutCalculator.HUD_HEIGHT
                                    + PowerUpHud.HEIGHT,
                            HudLayoutCalculator.PADDING
                    );

        } else {

            fullScale = 1.0;
        }

        gridCanvas.setWidth(
                initX * fullScale
        );

        gridCanvas.setHeight(
                initY * fullScale
        );

        render(
                coin,
                snake,
                obstacle
        );
    }

    // =====================================================
    // Board rendering
    // =====================================================

    /**
     * Renders the background, coin and snake.
     *
     * <p>The background is drawn first to replace
     * the previous frame. Obstacles are not rendered
     * by this overload.</p>
     *
     * @param coin the current collectible coin
     * @param snake the current snake
     */
    public void render(
            Coin coin,
            Snake snake) {

        drawBackground();

        drawCoin(coin);

        drawSnake(snake);
    }

    /**
     * Renders the complete gameplay board, including obstacles.
     *
     * <p>Reuses the basic rendering operation before
     * drawing the current obstacle positions.</p>
     *
     * @param coin the current collectible coin
     * @param snake the current snake
     * @param obstacle the current obstacle model
     */
    public void render(
            Coin coin,
            Snake snake,
            Obstacle obstacle) {

        render(
                coin,
                snake
        );

        drawObstacles(obstacle);
    }

    /**
     * Fills the entire canvas with the configured board colour.
     */
    private void drawBackground() {

        gc.setFill(
                game.getColor()
        );

        gc.fillRect(
                0,
                0,
                gridCanvas.getWidth(),
                gridCanvas.getHeight()
        );
    }

    /**
     * Calculates the displayed size of an individual grid cell.
     *
     * @return the configured multiplier multiplied by
     *         the current graphical scale
     */
    private double getCellSize() {

        return game.getMultiplier()
                * fullScale;
    }

    // =====================================================
    // Coin rendering
    // =====================================================

    /**
     * Draws the current coin at its scaled grid position.
     *
     * <p>The coin image is slightly smaller than the
     * corresponding grid cell. The size reduction is
     * scaled consistently with the board.</p>
     *
     * @param coin the collectible coin to render
     */
    private void drawCoin(Coin coin) {

        double cellSize =
                getCellSize();

        double coinSize =
                cellSize - 3 * fullScale;

        double x =
                coin.getPos().x() * cellSize;

        double y =
                coin.getPos().y() * cellSize;

        gc.drawImage(
                coin.getImage(),
                x,
                y,
                coinSize,
                coinSize
        );
    }

    // =====================================================
    // Obstacle rendering
    // =====================================================

    /**
     * Draws each occupied obstacle cell using the obstacle colour.
     *
     * <p>Obstacle rectangles are positioned and sized
     * according to the current graphical cell size.</p>
     *
     * @param obstacle the obstacle model supplying occupied positions
     */
    private void drawObstacles(
            Obstacle obstacle) {

        gc.setFill(
                obstacle.getColor()
        );

        double cellSize =
                getCellSize();

        for (GridPoint point
                : obstacle.getObstacles()) {

            gc.fillRect(
                    point.x() * cellSize,
                    point.y() * cellSize,
                    cellSize,
                    cellSize
            );
        }
    }

    // =====================================================
    // Snake rendering
    // =====================================================

    /**
     * Renders the snake's body and head.
     *
     * <p>The defensive copy of the snake body is
     * obtained once and reused while drawing all segments.</p>
     *
     * <p>After rendering the body, the turn marker
     * at the current tail position is cleared.
     * The head is drawn last.</p>
     *
     * @param snake the snake to render
     */
    private void drawSnake(Snake snake) {

        // Retrieve the defensive body copy once.

        List<GridPoint> body =
                snake.getBody();

        for (int index = 0;
             index < body.size();
             index++) {

            drawBody(
                    snake,
                    body,
                    body.get(index),
                    index
            );
        }

        // Remove the turn marker from the tail.

        if (!body.isEmpty()) {

            turnTracker.clearTurn(
                    body.get(0)
            );
        }

        drawHead(snake);
    }

    /**
     * Draws the snake's head using its current orientation.
     *
     * <p>The rotated head sprite is retrieved from the
     * cache. Head size is calculated separately from
     * ordinary body segment size.</p>
     *
     * @param snake the snake supplying its head position
     *              and direction
     */
    private void drawHead(Snake snake) {

        Image rotatedImage =
                spriteCache.getSprite(
                        SpriteType.HEAD,
                        snake.getSnakeDir()
                );

        double headSize =
                ScaleCalculator.calculateHeadSize(
                        game.getMultiplier(),
                        fullScale
                );

        double cellSize =
                getCellSize();

        gc.drawImage(
                rotatedImage,
                snake.getHead().x() * cellSize,
                snake.getHead().y() * cellSize,
                headSize,
                headSize
        );
    }

    /**
     * Draws an individual snake body segment.
     *
     * <p>Sprite selection is delegated to
     * {@link #selectBodySprite(Snake, List, GridPoint, int)}.</p>
     *
     * @param snake the snake supplying segment orientations
     * @param body the body positions in tail-to-head order,
     *             excluding the head
     * @param point the grid position of the segment
     * @param index the index of the segment in the body list
     */
    private void drawBody(
            Snake snake,
            List<GridPoint> body,
            GridPoint point,
            int index) {

        Image rotatedImage =
                selectBodySprite(
                        snake,
                        body,
                        point,
                        index
                );

        double cellSize =
                getCellSize();

        gc.drawImage(
                rotatedImage,
                point.x() * cellSize,
                point.y() * cellSize,
                cellSize,
                cellSize
        );
    }

    /**
     * Selects the appropriate sprite for a body segment.
     *
     * <p>A single body segment uses the tail sprite
     * with the current snake orientation.</p>
     *
     * <p>For longer bodies, the first segment uses
     * a tail sprite oriented towards its next segment.
     * Remaining segments use corner sprites when
     * recorded turns exist, or straight body sprites
     * otherwise.</p>
     *
     * @param snake the snake supplying orientation information
     * @param body the body positions in tail-to-head order
     * @param point the position of the requested segment
     * @param index the segment index
     * @return the cached sprite with the required orientation
     */
    private Image selectBodySprite(
            Snake snake,
            List<GridPoint> body,
            GridPoint point,
            int index) {

        if (body.size() <= 1) {

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    snake.getSnakeDir()
            );
        }

        if (index == 0) {

            GridPoint tail =
                    body.get(0);

            GridPoint next =
                    body.get(1);

            int rotation =
                    calculateTailRotation(
                            tail,
                            next
                    );

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    rotation
            );
        }

        int turn =
                turnTracker.getTurn(point);

        if (turn != 0) {

            return spriteCache.getSprite(
                    SpriteType.TURN,
                    90 * turn
            );
        }

        return spriteCache.getSprite(
                SpriteType.BODY,
                snake.getBodyDir(index)
        );
    }

    /**
     * Calculates the tail sprite rotation using the
     * position of the next body segment.
     *
     * <p>Ordinary upward, downward and leftward adjacency
     * produce their corresponding rotations.
     * Other coordinate relationships use 90 degrees
     * as the default rotation.</p>
     *
     * @param tail the tail position
     * @param next the following body segment
     * @return the selected rotation in degrees
     */
    private int calculateTailRotation(
            GridPoint tail,
            GridPoint next) {

        if (next.x() == tail.x()
                && next.y() == tail.y() - 1) {

            return 0;
        }

        if (next.x() == tail.x()
                && next.y() == tail.y() + 1) {

            return 180;
        }

        if (next.x() == tail.x() - 1
                && next.y() == tail.y()) {

            return 270;
        }

        return 90;
    }

    // =====================================================
    // Sprite caching
    // =====================================================

    /**
     * Generates a rotated image from the original sprite artwork.
     *
     * <p>The requested sprite's image view is rotated
     * before taking a transparent snapshot.</p>
     *
     * <p>This operation is supplied to the sprite cache
     * and is invoked only when the requested sprite
     * combination has not already been cached.</p>
     *
     * @param spriteType the requested graphical sprite category
     * @param rotation the normalised rotation in degrees
     * @return the generated rotated image
     */
    private Image generateSprite(
            SpriteType spriteType,
            int rotation) {

        ImageView imageView =
                switch (spriteType) {

                    case HEAD -> imageHead;

                    case BODY -> imageBody;

                    case TURN -> imageTurn;

                    case TAIL -> imageTail;
                };

        imageView.setRotate(rotation);

        return imageView.snapshot(
                snapshotParameters,
                null
        );
    }

    // =====================================================
    // Turn tracking
    // =====================================================

    /**
     * Records a graphical direction change at the snake's head.
     *
     * <p>The stored turn information allows later body
     * segments occupying that position to use a correctly
     * oriented corner sprite.</p>
     *
     * @param snake the snake supplying its current head position
     * @param previousDirection the direction before the turn
     * @param currentDirection the direction after the turn
     */
    public void recordTurn(
            Snake snake,
            Direction previousDirection,
            Direction currentDirection) {

        turnTracker.recordTurn(
                snake.getHead(),
                previousDirection,
                currentDirection
        );
    }

    /**
     * Rebuilds body corner sprites from the saved geometry.
     *
     * <p>Existing turn information is cleared before
     * examining consecutive positions in the snake's
     * head-to-tail body snapshot.</p>
     *
     * <p>For each intermediate body segment, the incoming
     * and outgoing directions are reconstructed using
     * {@link Snake#directionBetween(GridPoint, GridPoint, int, int)}.
     * This also supports positions across wrapped boundaries.</p>
     *
     * <p>The reconstructed directions are recorded in
     * the turn tracker without modifying the snake model.</p>
     *
     * @param snake the restored snake whose body geometry
     *              is used to reconstruct graphical turns
     */
    public void restoreTurns(Snake snake) {
        turnTracker.reset();
        var positions = snake.snapshotBody();
        for (int i = 1; i < positions.size() - 1; i++) {
            var point = positions.get(i);
            Direction incoming = Snake.directionBetween(positions.get(i + 1), point,
                    game.getWidth(), game.getHeight());
            Direction outgoing = Snake.directionBetween(point, positions.get(i - 1),
                    game.getWidth(), game.getHeight());
            turnTracker.recordTurn(point, incoming, outgoing);
        }
    }

    /**
     * Clears all recorded graphical turns.
     *
     * <p>The board dimensions and cached sprites are retained.</p>
     */
    public void resetTurns() {

        turnTracker.reset();
    }
}