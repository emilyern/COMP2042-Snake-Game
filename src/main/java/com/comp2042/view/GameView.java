
package com.comp2042.view;

import com.comp2042.event.GameEvent;
import com.comp2042.event.GameEventListener;
import com.comp2042.event.GameEventType;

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

// R13 - GameView implements the Observer interface.
public class GameView implements GameEventListener {

    private final Game game;

    // R12 - Dedicated board-rendering component.
    private final BoardRenderer boardRenderer;

    // R12 - Dedicated HUD presentation component.
    private HudView hudView;

    public GameView(Game game) {

        this.game = game;

        this.boardRenderer =
                new BoardRenderer(game);
    }

    // R12 - Coordinate scene creation and layout.
    public Scene createScene(
            Snake snake,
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
                snake,
                coin
        );

        // R12 - Delegate HUD presentation.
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
    }

    // B19/R12 - Coordinate fullscreen layout.
    public void applyFullscreenLayout(
            boolean fullscreen,
            Obstacle obstacle,
            Snake snake,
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
                snake,
                obstacle
        );
    }

    // R12 - High-level board-rendering interface.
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

    // R12 - Delegate turn tracking.
    public void turnDir(
            Snake snake,
            Direction previousDirection,
            Direction direction) {

        boardRenderer.recordTurn(
                snake,
                previousDirection,
                direction
        );
    }

    // B17/R12 - Clear previous turning information.
    public void resetTurns() {

        boardRenderer.resetTurns();
    }

    // =====================================================
    // R13 - Observer Pattern integration
    // =====================================================

    // Receive immutable gameplay-presentation information.
    @Override
    public void onGameEvent(GameEvent event) {

        // Only handle presentation-related notifications.
        if (event.type()
                != GameEventType.PRESENTATION_UPDATED) {

            return;
        }

        // Preserve the existing presentation-update order.
        hudView.showGameWon(
                event.won()
        );

        hudView.showGameOver(
                event.dead()
        );

        hudView.updateScore(
                event.score()
        );
    }

    // =====================================================
    // Existing presentation compatibility methods
    // =====================================================

    // Preserve the existing game-over presentation interface.
    public void gameOver(Snake snake) {

        hudView.showGameOver(
                snake.getDead()
        );
    }

    // Preserve the existing victory presentation interface.
    public void gameWon() {

        hudView.showGameWon(
                game.gameWon()
        );
    }

    // Preserve the existing score-presentation interface.
    public void updateScoreLabel() {

        hudView.updateScore(
                game.getScorePoints()
        );
    }
}
