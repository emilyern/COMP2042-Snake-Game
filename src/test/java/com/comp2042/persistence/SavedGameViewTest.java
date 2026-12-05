package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SaveGameService;

import com.comp2042.util.FxTestSupport;

import com.comp2042.view.SavedGameView;

import javafx.scene.Node;
import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SavedGameViewTest {

    @TempDir
    Path tempDirectory;

    private FileSaveGameRepository repository;

    private SaveGameService service;

    private SavedGameView view;

    private Scene scene;

    private AtomicReference<SavedGame> loadedGame;

    private AtomicInteger loadCount;

    private AtomicInteger backCount;

    private AtomicInteger confirmationCount;

    private AtomicBoolean confirmDeletion;
    private final AtomicBoolean confirmLoad = new AtomicBoolean(true);

    // =====================================================
    // Test setup
    // =====================================================

    @BeforeAll
    static void initialiseJavaFX()
            throws Exception {

        FxTestSupport.startToolkit();
    }

    @BeforeEach
    void setUp() throws Exception {

        repository =
                new FileSaveGameRepository(
                        tempDirectory
                );

        service =
                new SaveGameService(repository);

        loadedGame =
                new AtomicReference<>();

        loadCount =
                new AtomicInteger();

        backCount =
                new AtomicInteger();

        confirmationCount =
                new AtomicInteger();

        confirmDeletion =
                new AtomicBoolean(true);

        FxTestSupport.runAndWait(() -> {

            createView(savedGame -> {

                loadedGame.set(savedGame);

                loadCount.incrementAndGet();
            });
        });
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private void createView(
            SavedGameView.LoadAction loadAction) {

        view = new SavedGameView(
                service,
                loadAction,
                backCount::incrementAndGet,
                mode -> {

                    confirmationCount.incrementAndGet();

                    return confirmDeletion.get();
                }, saved -> confirmLoad.get()
        );

        scene = view.createScene();

        scene.getRoot().applyCss();

        scene.getRoot().layout();
    }

    private <T extends Node> T findControl(
            String id,
            Class<T> type) {

        Node node =
                scene.getRoot().lookup("#" + id);

        assertNotNull(
                node,
                "Missing control: " + id
        );

        assertTrue(
                type.isInstance(node),
                "Unexpected control type: " + id
        );

        return type.cast(node);
    }

    private Button adventureLoadButton() {

        return findControl(
                "adventure-load-button",
                Button.class
        );
    }

    private Button endlessLoadButton() {

        return findControl(
                "endless-load-button",
                Button.class
        );
    }

    private Button adventureDeleteButton() {

        return findControl(
                "adventure-delete-button",
                Button.class
        );
    }

    private Button endlessDeleteButton() {

        return findControl(
                "endless-delete-button",
                Button.class
        );
    }

    private String labelText(String id) {

        return findControl(
                id,
                Label.class
        ).getText();
    }

    private String statusText() {

        return labelText("saved-games-status");
    }

    // =====================================================
    // Test 1 - Scene construction
    // =====================================================

    @Test
    void shouldCreateStandardSizedSavedGameScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    760.0,
                    scene.getWidth(),
                    0.01
            );

            assertEquals(
                    700.0,
                    scene.getHeight(),
                    0.01
            );

            assertEquals(
                    "saved-games-root",
                    scene.getRoot().getId()
            );

            assertTrue(
                    scene.getStylesheets()
                            .stream()
                            .anyMatch(path ->
                                    path.endsWith(
                                            "saved-games.css"
                                    )
                            )
            );

            assertSame(
                    scene,
                    view.createScene()
            );
        });
    }

    // =====================================================
    // Test 2 - Empty save slots
    // =====================================================

    @Test
    void emptySaveSlotsShouldDisableActions()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertTrue(
                    adventureLoadButton().isDisabled()
            );

            assertTrue(
                    adventureDeleteButton().isDisabled()
            );

            assertTrue(
                    endlessLoadButton().isDisabled()
            );

            assertTrue(
                    endlessDeleteButton().isDisabled()
            );

            assertEquals(
                    "No saved game",
                    labelText("adventure-save-detail")
            );

            assertEquals(
                    "No saved game",
                    labelText("endless-save-detail")
            );

            assertTrue(
                    statusText().contains(
                            "No saved games"
                    )
            );

            assertEquals(0, loadCount.get());

            assertEquals(0, confirmationCount.get());
        });
    }

    // =====================================================
    // Test 3 - Adventure save presentation
    // =====================================================

    @Test
    void shouldDisplayAdventureSaveInformation()
            throws Exception {

        SavedGame saved =
                SaveGameTestData.adventure();

        repository.save(saved);

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertEquals(
                    "Level " + saved.levelNumber(),
                    labelText("adventure-save-detail")
            );

            assertEquals(
                    Integer.toString(saved.score()),
                    labelText("adventure-save-score")
            );

            assertEquals(
                    saved.coinsCollected()
                            + " / "
                            + saved.snapshot().coinTarget(),
                    labelText("adventure-save-coins")
            );

            assertTrue(
                    labelText("adventure-save-date")
                            .startsWith("Saved: ")
            );

            ProgressBar progressBar =
                    findControl(
                            "adventure-save-progress-bar",
                            ProgressBar.class
                    );

            assertEquals(
                    saved.snapshot().objectiveProgress(),
                    progressBar.getProgress(),
                    0.0001
            );

            assertFalse(
                    adventureLoadButton().isDisabled()
            );

            assertFalse(
                    adventureDeleteButton().isDisabled()
            );

            assertTrue(
                    endlessLoadButton().isDisabled()
            );
        });
    }

    // =====================================================
    // Test 4 - Endless save presentation
    // =====================================================

    @Test
    void shouldDisplayEndlessSaveInformation()
            throws Exception {

        SavedGame saved =
                SaveGameTestData.endless();

        repository.save(saved);

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertEquals(
                    "Normal difficulty",
                    labelText("endless-save-detail")
            );

            assertEquals(
                    Integer.toString(saved.score()),
                    labelText("endless-save-score")
            );

            assertEquals(
                    Integer.toString(
                            saved.coinsCollected()
                    ),
                    labelText("endless-save-coins")
            );

            assertFalse(
                    endlessLoadButton().isDisabled()
            );

            assertFalse(
                    endlessDeleteButton().isDisabled()
            );

            assertTrue(
                    adventureLoadButton().isDisabled()
            );
        });
    }

    // =====================================================
    // Test 5 - Both save slots available
    // =====================================================

    @Test
    void shouldDisplayBothSavedGamesIndependently()
            throws Exception {

        repository.save(
                SaveGameTestData.adventure()
        );

        repository.save(
                SaveGameTestData.endless()
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertFalse(
                    adventureLoadButton().isDisabled()
            );

            assertFalse(
                    endlessLoadButton().isDisabled()
            );

            assertEquals(
                    "2 of 2 save slots available.",
                    statusText()
            );

            assertEquals(
                    "Level 1",
                    labelText("adventure-save-detail")
            );

            assertEquals(
                    "Normal difficulty",
                    labelText("endless-save-detail")
            );
        });
    }

    // =====================================================
    // Test 6 - Load exact saved snapshot
    // =====================================================

    @Test
    void loadButtonShouldPassCompleteSavedGame()
            throws Exception {

        SavedGame saved =
                SaveGameTestData.endlessWithPowerUps();

        repository.save(saved);

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            endlessLoadButton().fire();

            assertEquals(
                    saved,
                    loadedGame.get()
            );

            assertEquals(
                    saved.sessionId(),
                    loadedGame.get().sessionId()
            );

            assertEquals(
                    saved.snapshot().activePowerUps(),
                    loadedGame.get()
                            .snapshot()
                            .activePowerUps()
            );

            assertEquals(1, loadCount.get());
        });

        assertEquals(
                saved,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 7 - Correct slot selection
    // =====================================================

    @Test
    void adventureLoadShouldNotSelectEndlessSave()
            throws Exception {

        SavedGame adventure =
                SaveGameTestData.adventure();

        repository.save(adventure);

        repository.save(
                SaveGameTestData.endless()
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            adventureLoadButton().fire();

            assertEquals(
                    adventure,
                    loadedGame.get()
            );

            assertEquals(
                    GameMode.ADVENTURE,
                    loadedGame.get().mode()
            );

            assertEquals(1, loadCount.get());
        });
    }

    // =====================================================
    // Test 8 - Save changed after displaying
    // =====================================================

    @Test
    void changedSaveShouldRequireAnotherLoadSelection()
            throws Exception {

        SavedGame original =
                SaveGameTestData.endless();

        repository.save(original);

        FxTestSupport.runAndWait(view::refresh);

        SavedGame replacement =
                SaveGameTestData.withScore(
                        original,
                        100
                );

        repository.save(replacement);

        FxTestSupport.runAndWait(() -> {

            endlessLoadButton().fire();

            assertEquals(0, loadCount.get());

            assertNull(loadedGame.get());

            assertEquals(
                    "100",
                    labelText("endless-save-score")
            );

            assertTrue(
                    statusText().contains("changed")
            );

            endlessLoadButton().fire();

            assertEquals(1, loadCount.get());

            assertEquals(
                    replacement,
                    loadedGame.get()
            );
        });
    }

    // =====================================================
    // Test 9 - Save deleted after displaying
    // =====================================================

    @Test
    void removedSaveShouldNotStartGameplay()
            throws Exception {

        repository.save(
                SaveGameTestData.endless()
        );

        FxTestSupport.runAndWait(view::refresh);

        repository.delete(GameMode.ENDLESS);

        FxTestSupport.runAndWait(() -> {

            endlessLoadButton().fire();

            assertEquals(0, loadCount.get());

            assertTrue(
                    endlessLoadButton().isDisabled()
            );

            assertTrue(
                    endlessDeleteButton().isDisabled()
            );

            assertTrue(
                    statusText().contains(
                            "no longer exists"
                    )
            );
        });
    }

    // =====================================================
    // Test 10 - Corrupted save isolation
    // =====================================================

    @Test
    void corruptedSaveShouldNotPreventLoadingOtherMode()
            throws Exception {

        SavedGame adventure =
                SaveGameTestData.adventure();

        repository.save(adventure);

        Path endlessFile =
                repository.getFilePath(
                        GameMode.ENDLESS
                );

        String corrupted = "Corrupted save file";

        Files.writeString(
                endlessFile,
                corrupted
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertTrue(
                    endlessLoadButton().isDisabled()
            );

            assertFalse(
                    endlessDeleteButton().isDisabled()
            );

            assertEquals(
                    "Saved game unavailable",
                    labelText("endless-save-detail")
            );

            assertFalse(
                    adventureLoadButton().isDisabled()
            );

            adventureLoadButton().fire();

            assertEquals(
                    adventure,
                    loadedGame.get()
            );
        });

        assertEquals(
                corrupted,
                Files.readString(endlessFile)
        );
    }

    // =====================================================
    // Test 11 - Cancel save deletion
    // =====================================================

    @Test
    void cancellingDeletionShouldPreserveSavedGame()
            throws Exception {

        SavedGame saved =
                SaveGameTestData.endless();

        repository.save(saved);

        confirmDeletion.set(false);

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            endlessDeleteButton().fire();

            assertEquals(
                    1,
                    confirmationCount.get()
            );

            assertFalse(
                    endlessLoadButton().isDisabled()
            );
        });

        assertEquals(
                saved,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 12 - Confirmed save deletion
    // =====================================================

    @Test
    void deletingSaveShouldPreserveOtherApplicationData()
            throws Exception {

        SavedGame adventure =
                SaveGameTestData.adventure();

        repository.save(adventure);

        repository.save(
                SaveGameTestData.endless()
        );

        Path progression =
                tempDirectory.resolve(
                        "adventure-progress.properties"
                );

        Path leaderboard =
                tempDirectory.resolve(
                        "leaderboard.tsv"
                );

        Path audio =
                tempDirectory.resolve(
                        "audio-settings.properties"
                );

        Files.writeString(
                progression,
                "Existing progression"
        );

        Files.writeString(
                leaderboard,
                "Existing leaderboard"
        );

        Files.writeString(
                audio,
                "Existing audio preferences"
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            endlessDeleteButton().fire();

            assertEquals(
                    1,
                    confirmationCount.get()
            );

            assertTrue(
                    endlessLoadButton().isDisabled()
            );

            assertTrue(
                    endlessDeleteButton().isDisabled()
            );

            assertFalse(
                    adventureLoadButton().isDisabled()
            );

            assertEquals(
                    "Endless saved game deleted.",
                    statusText()
            );
        });

        assertFalse(
                repository.exists(GameMode.ENDLESS)
        );

        assertEquals(
                adventure,
                repository.load(
                        GameMode.ADVENTURE
                ).orElseThrow()
        );

        assertEquals(
                "Existing progression",
                Files.readString(progression)
        );

        assertEquals(
                "Existing leaderboard",
                Files.readString(leaderboard)
        );

        assertEquals(
                "Existing audio preferences",
                Files.readString(audio)
        );
    }

    // =====================================================
    // Test 13 - Delete corrupted save
    // =====================================================

    @Test
    void shouldAllowExplicitDeletionOfCorruptedSave()
            throws Exception {

        Path file =
                repository.getFilePath(
                        GameMode.ADVENTURE
                );

        Files.writeString(
                file,
                "Invalid saved gameplay"
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertTrue(
                    adventureLoadButton().isDisabled()
            );

            assertFalse(
                    adventureDeleteButton().isDisabled()
            );

            adventureDeleteButton().fire();

            assertTrue(
                    adventureDeleteButton().isDisabled()
            );

            assertEquals(
                    "No saved game",
                    labelText("adventure-save-detail")
            );
        });

        assertFalse(Files.exists(file));
    }

    // =====================================================
    // Test 14 - Gameplay restoration failure
    // =====================================================

    @Test
    void failedGameplayRestorationShouldPreserveSave()
            throws Exception {

        SavedGame saved =
                SaveGameTestData.endless();

        repository.save(saved);

        FxTestSupport.runAndWait(() -> {

            createView(selectedGame -> {

                throw new IOException(
                        "Simulated restoration failure"
                );
            });

            endlessLoadButton().fire();

            assertTrue(
                    statusText().contains(
                            "Unable to load"
                    )
            );

            assertFalse(
                    endlessLoadButton().isDisabled()
            );

            assertEquals(0, backCount.get());
        });

        assertEquals(
                saved,
                repository.load(
                        GameMode.ENDLESS
                ).orElseThrow()
        );
    }

    // =====================================================
    // Test 15 - Unavailable storage slot
    // =====================================================

    @Test
    void inaccessibleSaveSlotShouldDisableActions()
            throws Exception {

        Files.createDirectories(
                repository.getFilePath(
                        GameMode.ADVENTURE
                )
        );

        FxTestSupport.runAndWait(() -> {

            view.refresh();

            assertEquals(
                    "Unable to access save slot",
                    labelText("adventure-save-detail")
            );

            assertTrue(
                    adventureLoadButton().isDisabled()
            );

            assertTrue(
                    adventureDeleteButton().isDisabled()
            );
        });
    }

    // =====================================================
    // Test 16 - Refresh button
    // =====================================================

    @Test
    void refreshButtonShouldDiscoverNewSavedGame()
            throws Exception {

        repository.save(
                SaveGameTestData.endless()
        );

        FxTestSupport.runAndWait(() -> {

            assertTrue(
                    endlessLoadButton().isDisabled()
            );

            findControl(
                    "saved-games-refresh-button",
                    Button.class
            ).fire();

            assertFalse(
                    endlessLoadButton().isDisabled()
            );

            assertEquals(
                    "1 of 2 save slots available.",
                    statusText()
            );
        });
    }

    // =====================================================
    // Test 17 - Back navigation
    // =====================================================

    @Test
    void backButtonShouldInvokeNavigationCallback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            findControl(
                    "saved-games-back-button",
                    Button.class
            ).fire();

            assertEquals(1, backCount.get());

            assertEquals(0, loadCount.get());
        });
    }

    // =====================================================
    // Test 18 - Escape navigation
    // =====================================================

    @Test
    void escapeShouldReturnToMainMenu()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            KeyEvent escape = new KeyEvent(
                    KeyEvent.KEY_PRESSED,
                    "",
                    "",
                    KeyCode.ESCAPE,
                    false,
                    false,
                    false,
                    false
            );

            scene.getOnKeyPressed().handle(escape);

            assertTrue(escape.isConsumed());

            assertEquals(1, backCount.get());
        });
    }

    // =====================================================
    // Test 19 - Constructor validation
    // =====================================================

    @Test
    void shouldRejectNullRequiredDependencies()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new SavedGameView(
                            null,
                            savedGame -> {},
                            () -> {}
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new SavedGameView(
                            service,
                            null,
                            () -> {}
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new SavedGameView(
                            service,
                            savedGame -> {},
                            null
                    )
            );
        });
    }
    @Test
    void cancellingLoadShouldPreserveSave() throws Exception {
        SavedGame saved = SaveGameTestData.endless();
        repository.save(saved);
        confirmLoad.set(false);
        FxTestSupport.runAndWait(() -> {
            view.refresh();
            endlessLoadButton().fire();
            assertEquals(0, loadCount.get());
            assertFalse(endlessLoadButton().isDisabled());
        });
        assertEquals(saved, repository.load(GameMode.ENDLESS).orElseThrow());
    }
}