
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GridPoint;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;
import com.comp2042.util.ScaleCalculator;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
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

    // B17 - Extract turn-tracking responsibility.
    private final TurnTracker turnTracker;

    public GameView(Game game) {

        this.game = game;

        this.turnTracker = TurnTracker.forBoard(
                game.getWidth(),
                game.getHeight()
        );
    }

    public void makeScene(
            Scene scene,
            Snake snek,
            Coin coin) {

        gridCanvas = new Canvas(
                scene.getWidth(),
                scene.getHeight()
        );

        initX = scene.getWidth();
        initY = scene.getHeight();

        gc = gridCanvas.getGraphicsContext2D();

        drawGrid(coin, snek, gc);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");

        String css = "resources/views/styling.css";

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
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
    }


    public void scaleToFullscreen(
            boolean fullScreen,
            Stage primaryStage,
            Obstacle obstacle,
            Snake snek,
            Coin coin) {

        primaryStage.setFullScreen(fullScreen);

        double windowWidth =
                Screen.getPrimary()
                        .getVisualBounds()
                        .getWidth();

        double windowHeight =
                Screen.getPrimary()
                        .getVisualBounds()
                        .getHeight();

        if (fullScreen && !fullsize) {

            fullScale = HudLayoutCalculator.calculateScale(
                    windowWidth,
                    windowHeight,
                    initX,
                    initY,
                    HudLayoutCalculator.HUD_HEIGHT,
                    HudLayoutCalculator.PADDING
            );

            gridCanvas.setWidth(
                    gridCanvas.getWidth() * fullScale
            );

            gridCanvas.setHeight(
                    gridCanvas.getHeight() * fullScale
            );

            fullsize = true;

        } else if (!fullScreen) {

            fullScale = 1;

            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);

            fullsize = false;
        }

        gameOverLabel.setFont(
                new Font("Arial", 25 * fullScale)
        );

        gameWonLabel.setFont(
                new Font("Arial", 25 * fullScale)
        );

        drawGrid(coin, snek, obstacle, gc);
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
                (coin.getPos().x() * game.getMultiplier())
                        * fullScale,
                (coin.getPos().y() * game.getMultiplier())
                        * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale
        );

        int bodyIndex = 0;

        for (GridPoint point : snek.getBody()) {

            drawBody(snek, point, bodyIndex);

            bodyIndex++;
        }

        drawHead(snek);

        gc.setFill(obstacle.getColor());

        for (GridPoint point : obstacle.getObstacles()) {

            gc.fillRect(
                    point.x() * game.getMultiplier()
                            * fullScale,
                    point.y() * game.getMultiplier()
                            * fullScale,
                    game.getMultiplier() * fullScale,
                    game.getMultiplier() * fullScale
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
                (coin.getPos().x() * game.getMultiplier())
                        * fullScale,
                (coin.getPos().y() * game.getMultiplier())
                        * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale,
                game.getMultiplier() * fullScale
                        - 3 * fullScale
        );

        int bodyIndex = 0;

        for (GridPoint point : snek.getBody()) {

            drawBody(snek, point, bodyIndex);

            bodyIndex++;
        }

        drawHead(snek);
    }

    private void drawHead(Snake snek) {

        imageHead.setRotate(snek.getSnakeDir());

        SnapshotParameters params =
                new SnapshotParameters();

        params.setFill(Color.TRANSPARENT);

        Image rotatedImage =
                imageHead.snapshot(params, null);

        // B16 - Correct fullscreen head scaling.
        double headSize = ScaleCalculator.calculateHeadSize(
                game.getMultiplier(),
                fullScale
        );

        gc.drawImage(
                rotatedImage,
                (snek.getHead().x() * game.getMultiplier())
                        * fullScale,
                (snek.getHead().y() * game.getMultiplier())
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

            imageTail.setRotate(snek.getSnakeDir());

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

            // B17 - Retrieve turn information from TurnTracker.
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

        // B17 - Clear obsolete turn information at the tail.
        turnTracker.clearTurn(
                snek.getBody().get(0)
        );

        gc.drawImage(
                rotatedImage,
                (point.x() * game.getMultiplier())
                        * fullScale,
                (point.y() * game.getMultiplier())
                        * fullScale,
                game.getMultiplier() * fullScale * fullScale,
                game.getMultiplier() * fullScale * fullScale
        );
    }

    // B17 - Delegate direction-change tracking.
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

    // B17 - Provide turn-state reset operation.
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
