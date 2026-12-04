
package com.comp2042.view;

import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.powerup.Coin;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import javafx.stage.Screen;

public class GameView {

    private final Game game;

    // R12 - Dedicated rendering component.
    private final BoardRenderer boardRenderer;

    // R12 - Dedicated HUD presentation component.
    private HudView hudView;

    public GameView(Game game) {

        this.game = game;

        this.boardRenderer =
                new BoardRenderer(game);
    }

    // R12 - Coordinate scene layout.
    public Scene createScene(
            Snake snek,
            Coin coin) {

        BorderPane root = new BorderPane();

        root.setPadding(
                new Insets(
                        HudLayoutCalculator.PADDING
                )
        );

        double boardWidth =
                boardRenderer.getBaseWidth();

        double boardHeight =
                boardRenderer.getBaseHeight();

        Scene scene = new Scene(
                root,
                boardWidth
                        + 2 * HudLayoutCalculator.PADDING,
                boardHeight
                        + HudLayoutCalculator.HUD_HEIGHT
                        + 2 * HudLayoutCalculator.PADDING
        );

        makeScene(
                scene,
                snek,
                coin
        );

        // R12 - Delegate HUD construction.
        root.setTop(
                hudView.getContainer()
        );

        // R12 - Delegate the rendering surface.
        StackPane boardPane = new StackPane(
                boardRenderer.getCanvas()
        );

        boardPane.setAlignment(
                Pos.CENTER
        );

        boardPane.setMinSize(0, 0);

        root.setCenter(boardPane);

        return scene;
    }

    // Preserve existing scene-initialisation interface.
    public void makeScene(
            Scene scene,
            Snake snek,
            Coin coin) {

        boardRenderer.initialiseCanvas();

        boardRenderer.render(
                coin,
                snek
        );

        hudView = new HudView(
                game.getScorePoints()
        );
    }

    // B19/R12 - Coordinate fullscreen layout.
    public void applyFullscreenLayout(
            boolean fullscreen,
            Obstacle obstacle,
            Snake snek,
            Coin coin) {

        double scale = 1.0;

        if (fullscreen) {

            double windowWidth =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getWidth();

            double windowHeight =
                    Screen.getPrimary()
                            .getVisualBounds()
                            .getHeight();

            scale = HudLayoutCalculator.calculateScale(
                    windowWidth,
                    windowHeight,
                    boardRenderer.getBaseWidth(),
                    boardRenderer.getBaseHeight(),
                    HudLayoutCalculator.HUD_HEIGHT,
                    HudLayoutCalculator.PADDING
            );
        }

        // R12 - Delegate rendering-surface resizing.
        boardRenderer.resize(scale);

        // R12 - Delegate HUD font management.
        hudView.applyFonts(fullscreen);

        render(
                coin,
                snek,
                obstacle
        );
    }

    // R12 - High-level rendering interface.
    public void render(
            Coin coin,
            Snake snek,
            Obstacle obstacle) {

        boardRenderer.render(
                coin,
                snek,
                obstacle
        );
    }

    // R12 - Delegate turn tracking.
    public void turnDir(
            Snake snek,
            Direction lastDirection,
            Direction direction) {

        boardRenderer.recordTurn(
                snek,
                lastDirection,
                direction
        );
    }

    public void resetTurns() {

        boardRenderer.resetTurns();
    }

    // R12 - Delegate game-over presentation.
    public void gameOver(Snake snek) {

        hudView.showGameOver(
                snek.getDead()
        );
    }

    // R12 - Delegate victory presentation.
    public void gameWon() {

        hudView.showGameWon(
                game.gameWon()
        );
    }

    // R12 - Delegate score presentation.
    public void updateScoreLabel() {

        hudView.updateScore(
                game.getScorePoints()
        );
    }
}
