package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;

import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;
import com.comp2042.util.ScaleCalculator;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.util.List;

public final class BoardRenderer {

    private final Game game;

    private Canvas canvas;

    // R17 - Descriptive field naming.
    private GraphicsContext graphicsContext;

    private double renderScale = 1.0;

    private final ImageView headImageView =
            new ImageView(
                    ResourceLoader.loadImage(
                            GameResources.SNAKE_HEAD
                    )
            );

    private final ImageView bodyImageView =
            new ImageView(
                    ResourceLoader.loadImage(
                            GameResources.SNAKE_BODY
                    )
            );

    private final ImageView turnImageView =
            new ImageView(
                    ResourceLoader.loadImage(
                            GameResources.SNAKE_TURN
                    )
            );

    private final ImageView tailImageView =
            new ImageView(
                    ResourceLoader.loadImage(
                            GameResources.SNAKE_TAIL
                    )
            );

    private final TurnTracker turnTracker;

    private final SnapshotParameters snapshotParameters =
            new SnapshotParameters();

    private final SpriteCache<Image> spriteCache =
            new SpriteCache<>(this::generateSprite);

    public BoardRenderer(Game game) {

        this.game = game;

        this.turnTracker = TurnTracker.forBoard(
                game.getWidth(),
                game.getHeight()
        );

        snapshotParameters.setFill(
                Color.TRANSPARENT
        );
    }

    public void initialiseCanvas() {

        canvas = new Canvas(
                getBaseWidth(),
                getBaseHeight()
        );

        graphicsContext =
                canvas.getGraphicsContext2D();
    }

    public Canvas getCanvas() {

        return canvas;
    }

    public double getBaseWidth() {

        return game.getWidth()
                * game.getMultiplier();
    }

    public double getBaseHeight() {

        return game.getHeight()
                * game.getMultiplier();
    }

    public void resize(double scale) {

        renderScale = scale;

        canvas.setWidth(
                getBaseWidth() * renderScale
        );

        canvas.setHeight(
                getBaseHeight() * renderScale
        );
    }

    private double getCellSize() {

        return game.getMultiplier()
                * renderScale;
    }

    // Render the board with obstacles.
    public void render(
            Coin coin,
            Snake snake,
            Obstacle obstacle) {

        render(coin, snake);

        drawObstacles(obstacle);
    }

    // Render the board without obstacles.
    public void render(
            Coin coin,
            Snake snake) {

        drawBackground();

        drawCoin(coin);

        drawSnake(snake);
    }

    private void drawBackground() {

        graphicsContext.setFill(
                game.getColor()
        );

        graphicsContext.fillRect(
                0,
                0,
                canvas.getWidth(),
                canvas.getHeight()
        );
    }

    private void drawCoin(Coin coin) {

        double cellSize = getCellSize();

        double coinSize =
                cellSize - 3 * renderScale;

        GridPoint coinPosition =
                coin.getPos();

        graphicsContext.drawImage(
                coin.getImage(),
                coinPosition.x() * cellSize,
                coinPosition.y() * cellSize,
                coinSize,
                coinSize
        );
    }

    private void drawObstacles(Obstacle obstacle) {

        graphicsContext.setFill(
                obstacle.getColor()
        );

        double cellSize = getCellSize();

        for (GridPoint position
                : obstacle.getObstacles()) {

            graphicsContext.fillRect(
                    position.x() * cellSize,
                    position.y() * cellSize,
                    cellSize,
                    cellSize
            );
        }
    }

    private void drawSnake(Snake snake) {

        List<GridPoint> body =
                snake.getBody();

        for (int segmentIndex = 0;
             segmentIndex < body.size();
             segmentIndex++) {

            drawBody(
                    snake,
                    body,
                    body.get(segmentIndex),
                    segmentIndex
            );
        }

        if (!body.isEmpty()) {

            turnTracker.clearTurn(
                    body.get(0)
            );
        }

        drawHead(snake);
    }

    private Image generateSprite(
            SpriteType spriteType,
            int rotation) {

        ImageView imageView = switch (spriteType) {

            case HEAD -> headImageView;

            case BODY -> bodyImageView;

            case TURN -> turnImageView;

            case TAIL -> tailImageView;
        };

        imageView.setRotate(rotation);

        return imageView.snapshot(
                snapshotParameters,
                null
        );
    }

    private void drawHead(Snake snake) {

        Image headSprite =
                spriteCache.getSprite(
                        SpriteType.HEAD,
                        snake.getSnakeDir()
                );

        double headSize =
                ScaleCalculator.calculateHeadSize(
                        game.getMultiplier(),
                        renderScale
                );

        double cellSize = getCellSize();

        GridPoint headPosition =
                snake.getHead();

        graphicsContext.drawImage(
                headSprite,
                headPosition.x() * cellSize,
                headPosition.y() * cellSize,
                headSize,
                headSize
        );
    }

    private void drawBody(
            Snake snake,
            List<GridPoint> body,
            GridPoint segmentPosition,
            int segmentIndex) {

        Image bodySprite =
                selectBodySprite(
                        snake,
                        body,
                        segmentPosition,
                        segmentIndex
                );

        double cellSize = getCellSize();

        graphicsContext.drawImage(
                bodySprite,
                segmentPosition.x() * cellSize,
                segmentPosition.y() * cellSize,
                cellSize * renderScale,
                cellSize * renderScale
        );
    }

    private Image selectBodySprite(
            Snake snake,
            List<GridPoint> body,
            GridPoint segmentPosition,
            int segmentIndex) {

        if (body.size() <= 1) {

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    snake.getSnakeDir()
            );
        }

        if (segmentIndex == 0) {

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    calculateTailRotation(body)
            );
        }

        int turn =
                turnTracker.getTurn(
                        segmentPosition
                );

        if (turn != 0) {

            return spriteCache.getSprite(
                    SpriteType.TURN,
                    90 * turn
            );
        }

        return spriteCache.getSprite(
                SpriteType.BODY,
                snake.getBodyDir(segmentIndex)
        );
    }

    private int calculateTailRotation(
            List<GridPoint> body) {

        GridPoint tailPosition =
                body.get(0);

        GridPoint nextSegment =
                body.get(1);

        if (nextSegment.x() == tailPosition.x()
                && nextSegment.y()
                == tailPosition.y() - 1) {

            return 0;
        }

        if (nextSegment.x() == tailPosition.x()
                && nextSegment.y()
                == tailPosition.y() + 1) {

            return 180;
        }

        if (nextSegment.x() == tailPosition.x() - 1
                && nextSegment.y()
                == tailPosition.y()) {

            return 270;
        }

        return 90;
    }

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

    public void resetTurns() {

        turnTracker.reset();
    }
}