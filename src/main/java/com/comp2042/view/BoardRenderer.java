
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
public final class BoardRenderer {

    private final Game game;

    private Canvas gridCanvas;

    private GraphicsContext gc;

    private final double initX;

    private final double initY;

    private double fullScale = 1.0;

    private final ImageView imageHead =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snakehead.png"
                    )
            );

    private final ImageView imageBody =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snakebody.png"
                    )
            );

    private final ImageView imageTurn =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snaketurnleft.png"
                    )
            );

    private final ImageView imageTail =
            new ImageView(
                    ResourceLoader.loadImage(
                            "resources/views/res/snaketail.png"
                    )
            );

    private final TurnTracker turnTracker;

    private final SnapshotParameters snapshotParameters =
            new SnapshotParameters();

    private final SpriteCache<Image> spriteCache =
            new SpriteCache<>(this::generateSprite);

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

    public void initialiseCanvas() {

        fullScale = 1.0;

        gridCanvas = new Canvas(
                initX,
                initY
        );

        gc = gridCanvas.getGraphicsContext2D();
    }

    public Canvas getCanvas() {

        return gridCanvas;
    }

    public double getBaseWidth() {

        return initX;
    }

    public double getBaseHeight() {

        return initY;
    }

    // =====================================================
    // Fullscreen layout
    // =====================================================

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

    public void render(
            Coin coin,
            Snake snake) {

        drawBackground();

        drawCoin(coin);

        drawSnake(snake);
    }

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

    private double getCellSize() {

        return game.getMultiplier()
                * fullScale;
    }

    // =====================================================
    // Coin rendering
    // =====================================================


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

    /** Rebuilds body corner sprites from the saved geometry. */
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

    public void resetTurns() {

        turnTracker.reset();
    }
}
