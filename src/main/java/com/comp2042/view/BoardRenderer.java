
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

import java.util.List;

public final class BoardRenderer {

    private final Game game;

    private Canvas canvas;

    private GraphicsContext gc;

    private double fullScale = 1.0;

    // B21 - Preserve validated resource loading.
    private final ImageView imageHead = new ImageView(
            ResourceLoader.loadImage(
                    "resources/views/res/snakehead.png"
            )
    );

    private final ImageView imageBody = new ImageView(
            ResourceLoader.loadImage(
                    "resources/views/res/snakebody.png"
            )
    );

    private final ImageView imageTurn = new ImageView(
            ResourceLoader.loadImage(
                    "resources/views/res/snaketurnleft.png"
            )
    );

    private final ImageView imageTail = new ImageView(
            ResourceLoader.loadImage(
                    "resources/views/res/snaketail.png"
            )
    );

    // B17 - Preserve independent turn tracking.
    private final TurnTracker turnTracker;

    // B20 - Reuse snapshot parameters.
    private final SnapshotParameters snapshotParameters =
            new SnapshotParameters();

    // B20 - Preserve rotated sprite caching.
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

    // R12 - Encapsulate canvas initialisation.
    public void initialiseCanvas() {

        canvas = new Canvas(
                getBaseWidth(),
                getBaseHeight()
        );

        gc = canvas.getGraphicsContext2D();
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

    // R12 - Resize the rendering surface.
    public void resize(double scale) {

        fullScale = scale;

        canvas.setWidth(
                getBaseWidth() * fullScale
        );

        canvas.setHeight(
                getBaseHeight() * fullScale
        );
    }

    private double getCellSize() {

        return game.getMultiplier() * fullScale;
    }

    // R12 - Render the complete board.
    public void render(
            Coin coin,
            Snake snek,
            Obstacle obstacle) {

        render(coin, snek);

        drawObstacles(obstacle);
    }

    // Preserve initial rendering without obstacles.
    public void render(
            Coin coin,
            Snake snek) {

        drawBackground();

        drawCoin(coin);

        drawSnake(snek);
    }

    private void drawBackground() {

        gc.setFill(game.getColor());

        gc.fillRect(
                0,
                0,
                canvas.getWidth(),
                canvas.getHeight()
        );
    }

    private void drawCoin(Coin coin) {

        double cellSize = getCellSize();

        double coinSize =
                cellSize - 3 * fullScale;

        gc.drawImage(
                coin.getImage(),
                coin.getPos().x() * cellSize,
                coin.getPos().y() * cellSize,
                coinSize,
                coinSize
        );
    }

    private void drawObstacles(Obstacle obstacle) {

        gc.setFill(obstacle.getColor());

        double cellSize = getCellSize();

        for (GridPoint point : obstacle.getObstacles()) {

            gc.fillRect(
                    point.x() * cellSize,
                    point.y() * cellSize,
                    cellSize,
                    cellSize
            );
        }
    }

    private void drawSnake(Snake snek) {

        // B20 - Retrieve the defensive body copy once.
        List<GridPoint> body = snek.getBody();

        for (int index = 0;
             index < body.size();
             index++) {

            drawBody(
                    snek,
                    body,
                    body.get(index),
                    index
            );
        }

        // B17/B20 - Clear the tail turn once per render.
        if (!body.isEmpty()) {

            turnTracker.clearTurn(
                    body.get(0)
            );
        }

        drawHead(snek);
    }

    // B20 - Generate snapshots only on cache misses.
    private Image generateSprite(
            SpriteType spriteType,
            int rotation) {

        ImageView imageView = switch (spriteType) {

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

    private void drawHead(Snake snek) {

        Image rotatedImage = spriteCache.getSprite(
                SpriteType.HEAD,
                snek.getSnakeDir()
        );

        // B16 - Preserve corrected head scaling.
        double headSize =
                ScaleCalculator.calculateHeadSize(
                        game.getMultiplier(),
                        fullScale
                );

        double cellSize = getCellSize();

        gc.drawImage(
                rotatedImage,
                snek.getHead().x() * cellSize,
                snek.getHead().y() * cellSize,
                headSize,
                headSize
        );
    }

    private void drawBody(
            Snake snek,
            List<GridPoint> body,
            GridPoint point,
            int index) {

        Image rotatedImage =
                selectBodySprite(
                        snek,
                        body,
                        point,
                        index
                );

        double cellSize = getCellSize();

        // Preserve existing body-sprite sizing.
        // Further scaling corrections are outside R12.
        gc.drawImage(
                rotatedImage,
                point.x() * cellSize,
                point.y() * cellSize,
                cellSize * fullScale,
                cellSize * fullScale
        );
    }

    // R12 - Separate sprite selection from drawing.
    private Image selectBodySprite(
            Snake snek,
            List<GridPoint> body,
            GridPoint point,
            int index) {

        if (body.size() <= 1) {

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    snek.getSnakeDir()
            );
        }

        if (index == 0) {

            return spriteCache.getSprite(
                    SpriteType.TAIL,
                    calculateTailRotation(body)
            );
        }

        int turn = turnTracker.getTurn(point);

        if (turn != 0) {

            return spriteCache.getSprite(
                    SpriteType.TURN,
                    90 * turn
            );
        }

        return spriteCache.getSprite(
                SpriteType.BODY,
                snek.getBodyDir(index)
        );
    }

    // R12 - Extract existing tail-rotation logic.
    private int calculateTailRotation(
            List<GridPoint> body) {

        GridPoint tail = body.get(0);

        GridPoint next = body.get(1);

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

    public void recordTurn(
            Snake snek,
            Direction lastDirection,
            Direction direction) {

        turnTracker.recordTurn(
                snek.getHead(),
                lastDirection,
                direction
        );
    }

    public void resetTurns() {

        turnTracker.reset();
    }
}
