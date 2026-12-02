
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;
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
import javafx.stage.Stage;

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

    private boolean fullsize = false;

    private final ImageView imageHead = new ImageView(
            new Image("resources/views/res/snakehead.png")
    );

    private final ImageView imageBody = new ImageView(
            new Image("resources/views/res/snakebody.png")
    );

    private final ImageView imageTurn = new ImageView(
            new Image("resources/views/res/snaketurnleft.png")
    );

    private final ImageView imageTail = new ImageView(
            new Image("resources/views/res/snaketail.png")
    );

    private final TurnTracker turnTracker;

    public GameView(Game game) {

        this.game = game;

        this.turnTracker = TurnTracker.forBoard(
                game.getWidth(),
                game.getHeight()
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

        // Dedicated game-status container.
        StackPane statusPane = new StackPane(
                gameOverLabel,
                gameWonLabel
        );

        statusPane.setAlignment(Pos.CENTER_RIGHT);

        HBox.setHgrow(
                statusPane,
                Priority.ALWAYS
        );

        // Dedicated HUD container.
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

        // Dedicated gameplay container.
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

        // B18 - Use gameplay dimensions independently
        // from the HUD and scene dimensions.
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

        String css = "resources/views/styling.css";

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

    public void scaleToFullscreen(
            boolean fullScreen,
            Stage primaryStage,
            Obstacle obstacle,
            Snake snek,
            Coin coin) {

        if (fullScreen && !fullsize) {

            double windowWidth =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getWidth();

            double windowHeight =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getHeight();

            // B18 - Reserve HUD and padding space.
            fullScale = HudLayoutCalculator.calculateScale(
                    windowWidth,
                    windowHeight,
                    initX,
                    initY,
                    HudLayoutCalculator.HUD_HEIGHT,
                    HudLayoutCalculator.PADDING
            );

            primaryStage.setFullScreen(true);

            gridCanvas.setWidth(
                    initX * fullScale
            );

            gridCanvas.setHeight(
                    initY * fullScale
            );

            fullsize = true;

        } else if (!fullScreen) {

            primaryStage.setFullScreen(false);

            fullScale = 1;

            gridCanvas.setWidth(initX);

            gridCanvas.setHeight(initY);

            fullsize = false;
        }

        applyHudFonts(fullScreen);

        drawGrid(coin, snek, obstacle, gc);
    }

    // B18 - Centralised HUD font-size management.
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

        gc.setFill(game.getColor());

        gc.fillRect(
                0,
                0,
                gridCanvas.getWidth(),
                gridCanvas.getHeight()
        );

        gc.drawImage(
                coin.getImage(),
                (coin.getPos().x()
                        * game.getMultiplier())
                        * fullScale,
                (coin.getPos().y()
                        * game.getMultiplier())
                        * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale
        );

        int bodyIndex = 0;

        for (GridPoint point : snek.getBody()) {

            drawBody(
                    snek,
                    point,
                    bodyIndex
            );

            bodyIndex++;
        }

        drawHead(snek);

        gc.setFill(obstacle.getColor());

        for (GridPoint point : obstacle.getObstacles()) {

            gc.fillRect(
                    point.x()
                            * game.getMultiplier()
                            * fullScale,
                    point.y()
                            * game.getMultiplier()
                            * fullScale,
                    game.getMultiplier()
                            * fullScale,
                    game.getMultiplier()
                            * fullScale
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

        gc.drawImage(
                coin.getImage(),
                (coin.getPos().x()
                        * game.getMultiplier())
                        * fullScale,
                (coin.getPos().y()
                        * game.getMultiplier())
                        * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale
        );

        int bodyIndex = 0;

        for (GridPoint point : snek.getBody()) {

            drawBody(
                    snek,
                    point,
                    bodyIndex
            );

            bodyIndex++;
        }

        drawHead(snek);
    }

    private void drawHead(Snake snek) {

        imageHead.setRotate(
                snek.getSnakeDir()
        );

        SnapshotParameters params =
                new SnapshotParameters();

        params.setFill(Color.TRANSPARENT);

        Image rotatedImage =
                imageHead.snapshot(params, null);

        // B16 - Correct fullscreen head scaling.
        double headSize =
                ScaleCalculator.calculateHeadSize(
                        game.getMultiplier(),
                        fullScale
                );

        gc.drawImage(
                rotatedImage,
                (snek.getHead().x()
                        * game.getMultiplier())
                        * fullScale,
                (snek.getHead().y()
                        * game.getMultiplier())
                        * fullScale,
                headSize,
                headSize
        );
    }

    private void drawBody(
            Snake snek,
            GridPoint point,
            int index) {

        Image rotatedImage;

        if (snek.getBody().size() <= 1) {

            imageTail.setRotate(
                    snek.getSnakeDir()
            );

            SnapshotParameters params =
                    new SnapshotParameters();

            params.setFill(Color.TRANSPARENT);

            rotatedImage =
                    imageTail.snapshot(params, null);

        } else if (index == 0) {

            int rotateTail;

            if (snek.getBody().get(1).x()
                    == snek.getBody().get(0).x()
                    && snek.getBody().get(1).y()
                    == snek.getBody().get(0).y() - 1) {

                rotateTail = 0;

            } else if (snek.getBody().get(1).x()
                    == snek.getBody().get(0).x()
                    && snek.getBody().get(1).y()
                    == snek.getBody().get(0).y() + 1) {

                rotateTail = 180;

            } else if (snek.getBody().get(1).x()
                    == snek.getBody().get(0).x() - 1
                    && snek.getBody().get(1).y()
                    == snek.getBody().get(0).y()) {

                rotateTail = 270;

            } else {

                rotateTail = 90;
            }

            imageTail.setRotate(rotateTail);

            SnapshotParameters params =
                    new SnapshotParameters();

            params.setFill(Color.TRANSPARENT);

            rotatedImage =
                    imageTail.snapshot(params, null);

        } else if (index > 0
                && turnTracker.getTurn(point) != 0) {

            // B17 - Retrieve recorded turn information.
            imageTurn.setRotate(
                    90 * turnTracker.getTurn(point)
            );

            SnapshotParameters params =
                    new SnapshotParameters();

            params.setFill(Color.TRANSPARENT);

            rotatedImage =
                    imageTurn.snapshot(params, null);

        } else {

            imageBody.setRotate(
                    snek.getBodyDir(index)
            );

            SnapshotParameters params =
                    new SnapshotParameters();

            params.setFill(Color.TRANSPARENT);

            rotatedImage =
                    imageBody.snapshot(params, null);
        }

        // B17 - Clear obsolete tail turn information.
        turnTracker.clearTurn(
                snek.getBody().get(0)
        );

        gc.drawImage(
                rotatedImage,
                (point.x() * game.getMultiplier())
                        * fullScale,
                (point.y() * game.getMultiplier())
                        * fullScale,
                game.getMultiplier()
                        * fullScale * fullScale,
                game.getMultiplier()
                        * fullScale * fullScale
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

    // B17 - Clear all stored turn information.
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

            gameWonVis = false;

            gameWonLabel.setVisible(false);
        }
    }

    public void updateScoreLabel() {

        scoreLabel.setText(
                "Score: " + game.getScorePoints()
        );
    }
}
