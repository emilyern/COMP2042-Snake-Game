package com.comp2042.controller;

import com.comp2042.model.*;
import com.comp2042.model.level.LevelRepository;
import com.comp2042.model.leaderboard.LeaderboardService;
import com.comp2042.model.powerup.Coin;
import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.save.*;
import com.comp2042.persistence.FileLeaderboardRepository;
import com.comp2042.persistence.FileSaveGameRepository;
import com.comp2042.util.DefaultRandomSource;
import com.comp2042.util.FxTestSupport;
import com.comp2042.view.GameView;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class LiveSaveLoadIntegrationTest {
    @TempDir Path directory;

    @BeforeAll static void startFx() throws Exception {
        FxTestSupport.startToolkit();
    }

    private GameSnapshot sample(GameConfig config) {
        GameConfigurationSnapshot configuration = new GameConfigurationSnapshot(
                config.getGameMode(), config.getWidth(), config.getHeight(),
                config.isPowerUp(), config.isBorderWrapping(), config.getMovementRate(),
                config.getDifficultyProfile(), config.getLevelConfig().map(l -> l.levelNumber()).orElse(0));
        List<GridPoint> body = List.of(new GridPoint(5, 5), new GridPoint(5, 6),
                new GridPoint(6, 6), new GridPoint(7, 6));
        List<GridPoint> obstacles = List.of(new GridPoint(2, 2), new GridPoint(3, 2), new GridPoint(8, 8));
        int target = config.getGameMode() == GameMode.ADVENTURE
                ? config.getAdventureCoinTarget() : config.getWidth() * config.getHeight() - 2 - obstacles.size();
        return new GameSnapshot(configuration, new SnakeSnapshot(body, Direction.LEFT, Direction.UP, true),
                new CoinSnapshot(new GridPoint(10, 10), CoinType.GOLD), obstacles, 20, 2, target,
                config.getMovementRate() + CoinType.RAINBOW_SPEED_BONUS,
                List.of(new PowerUpSaveState(PowerUpType.RAINBOW, 3_000_000_000L),
                        new PowerUpSaveState(PowerUpType.GHOST, 4_000_000_000L)), 0L);
    }

    private void roundTrip(GameConfig config) throws Exception {
        SavedGame original = new SavedGame(UUID.randomUUID(), Instant.now(), sample(config));
        FileSaveGameRepository repository = new FileSaveGameRepository(directory);
        repository.save(original);
        SaveGameService service = new SaveGameService(new FileSaveGameRepository(directory));
        SavedGame loaded = service.load(original.mode()).orElseThrow();
        FxTestSupport.runAndWait(() -> {
            var random = new DefaultRandomSource();
            Game game = new Game(BoardStateRestorer.restoreConfiguration(loaded.snapshot().configuration()));
            Obstacle obstacles = BoardStateRestorer.restoreObstacles(loaded.snapshot(), random);
            game.restoreScore(loaded.snapshot());
            Snake snake = Snake.restore(loaded.snapshot(), obstacles);
            Coin coin = new Coin(loaded.snapshot().coin());
            GameView view = new GameView(game);
            Stage stage = new Stage();
            GameController controller = new GameController(snake, coin, game, view, obstacles, stage,
                    random, stage::close, new LeaderboardService(new FileLeaderboardRepository(directory.resolve("leaderboard.tsv"))), Clock.systemUTC());
            Scene scene = view.createScene(snake, coin);
            scene.setOnKeyPressed(controller::handle);
            controller.installSaveGameService(service);
            controller.installPauseControls(scene);
            controller.restorePausedSession(loaded);
            stage.setScene(scene);
            stage.show();
            try {
                assertEquals(loaded.sessionId(), controller.getSessionId());
                assertEquals(loaded.snapshot(), controller.captureSaveSnapshot());
                assertEquals(loaded.snapshot().snake().body(), snake.snapshotBody());
                assertEquals(Direction.UP.getRotation(), snake.getSnakeDir());
                assertEquals(CoinType.GOLD, coin.getType());
                Button save = (Button) scene.lookup("#pause-save-button");
                assertNotNull(save);
                assertTrue(save.isVisible());
                assertFalse(save.isDisabled());
                // Exercise real paused capture and save service, without blocking on modal dialogs.
                SaveGameController saveController = new SaveGameController(service, () -> true,
                        controller::captureSaveSnapshot, controller::getSessionId);
                assertEquals(SaveGameController.Result.SAVED, saveController.saveCurrentGame(() -> true));
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.P,
                        false, false, false, false));
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.P,
                        false, false, false, false));
                assertThrows(IllegalStateException.class, controller::captureSaveSnapshot);
                controller.reset();
                assertNotEquals(loaded.sessionId(), controller.getSessionId());
            } catch (java.io.IOException exception) {
                throw new AssertionError(exception);
            } finally {
                stage.close();
            }
        });
        assertEquals(loaded.snapshot(), service.load(original.mode()).orElseThrow().snapshot());
        assertEquals(loaded.sessionId(), service.load(original.mode()).orElseThrow().sessionId());
    }

    @Test void endlessRoundTripRestoresRealController() throws Exception {
        roundTrip(GameConfig.forEndlessDifficulty(Difficulty.NORMAL));
    }

    @Test void adventureRoundTripRestoresRealController() throws Exception {
        roundTrip(GameConfig.forAdventureLevel(LevelRepository.getLevel(2)));
    }

    @Test void restoredStateRejectsSecondPauseTransition() {
        GameStateMachine machine = new GameStateMachine();
        assertTrue(machine.restorePaused());
        assertEquals(GameState.PAUSED, machine.getState());
        assertFalse(machine.restorePaused());
        assertTrue(machine.resume());
        assertEquals(GameState.RUNNING, machine.getState());
    }

    @Test void instructionsDescribeSaveAndContinue() {
        var titles = GameInstructions.getEntries(InstructionTopic.RULES).stream()
                .map(GameInstructions.Entry::title).toList();
        assertTrue(titles.containsAll(List.of("Save Game", "Continue Game", "Saved Game Completion")));
    }
    @Test void newGameplayCanBeSavedAndCompletionInvalidatesItsSlot() throws Exception {
        var repository = new FileSaveGameRepository(directory);
        var service = new SaveGameService(repository);
        FxTestSupport.runAndWait(() -> {
            Game game = new Game(GameConfig.forEndlessDifficulty(Difficulty.NORMAL));
            var random = new DefaultRandomSource();
            var obstacles = new Obstacle(game.getWidth(), game.getHeight(), random);
            var snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacles);
            // Fixed coin away from the snake's straight-left path.
            var coin = new Coin(new CoinSnapshot(new GridPoint(0, 0), CoinType.NORMAL));
            var view = new GameView(game);
            var stage = new Stage();
            var controller = new GameController(snake, coin, game, view, obstacles, stage, random,
                    stage::close, new LeaderboardService(new FileLeaderboardRepository(directory.resolve("leaderboard.tsv"))), Clock.systemUTC());
            Scene scene = view.createScene(snake, coin);
            scene.setOnKeyPressed(controller::handle);
            controller.installSaveGameService(service);
            controller.installPauseControls(scene);
            stage.setScene(scene);
            stage.show();
            try {
                controller.handle(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.LEFT,
                        false, false, false, false));
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.P,
                        false, false, false, false));
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.P,
                        false, false, false, false));
                var snapshot = controller.captureSaveSnapshot();
                assertEquals(2, snapshot.snakeLength());
                assertEquals(0, snapshot.coinsCollected());
                var saveController = new SaveGameController(service, () -> true,
                        controller::captureSaveSnapshot, controller::getSessionId);
                assertEquals(SaveGameController.Result.SAVED, saveController.saveCurrentGame(() -> true));
                UUID id = controller.getSessionId();
                assertEquals(snapshot, service.load(GameMode.ENDLESS).orElseThrow().snapshot());
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.P,
                        false, false, false, false));
                Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", KeyCode.P,
                        false, false, false, false));
                // Advance deterministic real controller ticks on the FX thread.
                var tick = GameController.class.getDeclaredMethod("runMovementTick");
                tick.setAccessible(true);
                for (int i = 0; i < 12; i++) tick.invoke(controller);
                assertTrue(snake.getDead());
                assertTrue(service.isCompleted(id));
                assertFalse(service.hasSave(GameMode.ENDLESS));
            } catch (ReflectiveOperationException | java.io.IOException exception) {
                throw new AssertionError(exception);
            } finally {
                stage.close();
            }
        });
    }
}
