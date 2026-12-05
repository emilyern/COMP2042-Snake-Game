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

public class GameView {

    private final Game game;

    private final BoardRenderer boardRenderer;

    private HudView hudView;

    // F06 - Active power-up presentation.

    private PowerUpHud powerUpHud;

    public GameView(Game game) {

        this.game = Objects.requireNonNull(game);

        this.boardRenderer =
                new BoardRenderer(game);
    }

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

        // F14 - Display keyboard instructions using
        // the unused space surrounding the original board.

        GameplayBoardPane boardPane =
                new GameplayBoardPane(
                        boardRenderer.getCanvas()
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
    }

    public void render(
            Coin coin,
            Snake snake,
            Obstacle obstacle) {

        boardRenderer.render(
                coin,
                snake,
                obstacle
        );
    }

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

    public void restoreTurns(Snake snake) {

        boardRenderer.restoreTurns(snake);
    }

    public void resetTurns() {

        boardRenderer.resetTurns();
    }

    public void updateScoreLabel() {

        if (hudView != null) {

            hudView.updateScore(
                    game.getScorePoints()
            );
        }
    }

    public void onGameEvent(GameEvent event) {

        Objects.requireNonNull(event);

        if (event.type()
                == GameEventType.PRESENTATION_UPDATED
                && hudView != null) {

            hudView.updateScore(
                    event.score()
            );
        }
    }

    // F06 - Display immutable power-up snapshots.

    public void updatePowerUps(
            PowerUpSnapshot snapshot) {

        if (powerUpHud != null) {

            powerUpHud.update(snapshot);
        }
    }
}