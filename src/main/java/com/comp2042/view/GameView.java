
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;

import com.comp2042.util.ResourceLoader;
import com.comp2042.util.ScaleCalculator;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;

import java.util.List;

public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;

    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;

    private double initX;
    private double initY;
    private double fullScale = 1;

    // B21 - Validated classpath image loading.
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

    private final TurnTracker turnTracker;

    // B20 - Reuse snapshot configuration.
    private final SnapshotParameters snapshotParameters =
            new SnapshotParameters();

    // B20 - Cache rotated snake sprites.
    private final SpriteCache<Image> spriteCache =
            new SpriteCache<>(this::generateSprite);

    public GameView(Game game) {

        this.game = game;

        this.turnTracker = TurnTracker.forBoard(
                game.getWidth(),
                game.getHeight()
        );

        snapshotParameters.setFill(
                Color.TRANSPARENT
        );
    }

    // B18 - Separate HUD and gameplay layout.
    public Scene createScene(Snake snek, Coin coin) {

        BorderPane root = new BorderPane();

        root.setPadding(
                new Insets(HudLayoutCalculator.PADDING)
        );

        double boardWidth =
                game.getWidth() * game.getMultiplier();

        double boardHeight =
                game.getHeight() * game.getMultiplier();

        Scene scene = new Scene(
                root,
                boardWidth
                        + 2 * HudLayoutCalculator.PADDING,
                boardHeight
                        + HudLayoutCalculator.HUD_HEIGHT
                        + 2 * HudLayoutCalculator.PADDING
        );

        makeScene(scene, snek, coin);

        StackPane statusPane = new StackPane(
                gameOverLabel,
                gameWonLabel
        );

        statusPane.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(
                statusPane,
                Priority.ALWAYS
        );

        HBox hud = new HBox(
                15,
                scoreLabel,
                statusPane
        );

        hud.setAlignment(Pos.CENTER_LEFT);

        hud.setMinHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        hud.setPrefHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        hud.setMaxHeight(
                HudLayoutCalculator.HUD_HEIGHT
        );

        StackPane boardPane = new StackPane(
                gridCanvas
        );

        boardPane.setAlignment(Pos.CENTER);

        boardPane.setMinSize(0, 0);

        root.setTop(hud);

        root.setCenter(boardPane);

        return scene;
    }

    public void makeScene(
            Scene scene,
            Snake snek,
            Coin coin) {

        initX = game.getWidth()
                * game.getMultiplier();

        initY = game.getHeight()
                * game.getMultiplier();

        gridCanvas = new Canvas(
                initX,
                initY
        );

        gc = gridCanvas.getGraphicsContext2D();

        drawGrid(coin, snek, gc);

        // B21 - Resolve the CSS resource through
        // the centralised resource loader.
        String css = ResourceLoader.requireUrl(
                "/resources/views/styling.css"
        ).toExternalForm();

        gameOverLabel = new Label("GAME OVER");

        gameOverLabel.setId("gameOverLabel");

        gameOverLabel.getStylesheets().add(css);

        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");

        gameWonLabel.setId("gameWonLabel");

        gameWonLabel.getStylesheets().add(css);

        gameWonLabel.setVisible(false);

        scoreLabel = new Label(
                "Score: " + game.getScorePoints()
        );

        scoreLabel.setId("scoreLabel");

        scoreLabel.getStylesheets().add(css);

        scoreLabel.setVisible(true);

        applyHudFonts(false);
    }

    // B19 - Synchronise layout with actual stage state.
    public void applyFullscreenLayout(
            boolean fullscreen,
            Obstacle obstacle,
            Snake snek,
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

            fullScale = HudLayoutCalculator.calculateScale(
                    windowWidth,
                    windowHeight,
                    initX,
                    initY,
                    HudLayoutCalculator.HUD_HEIGHT,
                    HudLayoutCalculator.PADDING
            );

        } else {

            fullScale = 1;
        }

        gridCanvas.setWidth(
                initX * fullScale
        );

        gridCanvas.setHeight(
                initY * fullScale
        );

        applyHudFonts(fullscreen);

        drawGrid(
                coin,
                snek,
                obstacle,
                gc
        );
    }

    // B18 - Centralised HUD font management.
    private void applyHudFonts(boolean fullscreen) {

        double scoreSize =
                HudLayoutCalculator.scoreFontSize(
                        fullscreen
                );

        double statusSize =
                HudLayoutCalculator.statusFontSize(
                        fullscreen
                );

        scoreLabel.setStyle(
                "-fx-font-family: Arial;"
                        + "-fx-font-size: "
                        + scoreSize
                        + "px;"
        );

        gameOverLabel.setStyle(
                "-fx-font-size: "
                        + statusSize
                        + "px;"
        );

        gameWonLabel.setStyle(
                "-fx-font-size: "
                        + statusSize
                        + "px;"
        );
    }

    public void drawGrid(
            Coin coin,
            Snake snek,
            Obstacle obstacle,
            GraphicsContext gc) {

        // B20 - Reuse common board-rendering logic.
        drawGrid(coin, snek, gc);

        gc.setFill(obstacle.getColor());

        double cellSize =
                game.getMultiplier() * fullScale;

        for (GridPoint point : obstacle.getObstacles()) {

            gc.fillRect(
                    point.x() * cellSize,
                    point.y() * cellSize,
                    cellSize,
                    cellSize
            );
        }
    }

    private void drawGrid(
            Coin coin,
            Snake snek,
            GraphicsContext gc) {

        gc.setFill(game.getColor());

        gc.fillRect(
                0,
                0,
                gridCanvas.getWidth(),
                gridCanvas.getHeight()
        );

        double cellSize =
                game.getMultiplier() * fullScale;

        double coinSize =
                cellSize - 3 * fullScale;

        gc.drawImage(
                coin.getImage(),
                coin.getPos().x() * cellSize,
                coin.getPos().y() * cellSize,
                coinSize,
                coinSize
        );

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

        // B17/B20 - Clear tail turn once per render.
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

        // B20 - Retrieve cached head sprite.
        Image rotatedImage = spriteCache.getSprite(
                SpriteType.HEAD,
                snek.getSnakeDir()
        );

        // B16 - Correct fullscreen head scaling.
        double headSize =
                ScaleCalculator.calculateHeadSize(
                        game.getMultiplier(),
                        fullScale
                );

        double cellSize =
                game.getMultiplier() * fullScale;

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

        Image rotatedImage;

        if (body.size() <= 1) {

            rotatedImage = spriteCache.getSprite(
                    SpriteType.TAIL,
                    snek.getSnakeDir()
            );

        } else if (index == 0) {

            GridPoint tail = body.get(0);

            GridPoint next = body.get(1);

            int rotateTail;

            if (next.x() == tail.x()
                    && next.y() == tail.y() - 1) {

                rotateTail = 0;

            } else if (next.x() == tail.x()
                    && next.y() == tail.y() + 1) {

                rotateTail = 180;

            } else if (next.x() == tail.x() - 1
                    && next.y() == tail.y()) {

                rotateTail = 270;

            } else {

                rotateTail = 90;
            }

            rotatedImage = spriteCache.getSprite(
                    SpriteType.TAIL,
                    rotateTail
            );

        } else {

            int turn = turnTracker.getTurn(point);

            if (turn != 0) {

                rotatedImage = spriteCache.getSprite(
                        SpriteType.TURN,
                        90 * turn
                );

            } else {

                rotatedImage = spriteCache.getSprite(
                        SpriteType.BODY,
                        snek.getBodyDir(index)
                );
            }
        }

        double cellSize =
                game.getMultiplier() * fullScale;

        gc.drawImage(
                rotatedImage,
                point.x() * cellSize,
                point.y() * cellSize,
                cellSize * fullScale,
                cellSize * fullScale
        );
    }

    public void turnDir(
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

    public void gameOver(Snake snek) {

        if (snek.getDead() && !gameOverVis) {

            gameOverVis = true;

            gameOverLabel.setVisible(true);

        } else if (!snek.getDead() && gameOverVis) {

            gameOverLabel.setVisible(false);

            gameOverVis = false;
        }
    }

    public void gameWon() {

        if (game.gameWon() && !gameWonVis) {

            gameWonVis = true;

            gameWonLabel.setVisible(true);

        } else if (!game.gameWon() && gameWonVis) {

            gameWonLabel.setVisible(false);

            gameWonVis = false;
        }
    }

    public void updateScoreLabel() {

        scoreLabel.setText(
                "Score: " + game.getScorePoints()
        );
    }
}
