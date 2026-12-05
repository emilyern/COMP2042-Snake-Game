
package com.comp2042.view;

import com.comp2042.model.Difficulty;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.persistence.FileLeaderboardRepository;

import com.comp2042.util.FxTestSupport;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.event.Event;

import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.Instant;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardViewTest {

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private static final LeaderboardCategory NORMAL =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final LeaderboardCategory EASY =
            LeaderboardCategory.endless(
                    Difficulty.EASY
            );

    private static final LeaderboardCategory ADVENTURE =
            LeaderboardCategory.adventure(1);

    @TempDir
    Path temporaryDirectory;

    private Path filePath;

    private LeaderboardService service;

    private AtomicInteger backCalls;

    @BeforeAll
    static void initialiseJavaFX()
            throws Exception {

        FxTestSupport.startToolkit();
    }

    @BeforeEach
    void setUp() {

        filePath =
                temporaryDirectory.resolve(
                        "leaderboard.tsv"
                );

        service =
                new LeaderboardService(
                        new FileLeaderboardRepository(
                                filePath
                        )
                );

        backCalls =
                new AtomicInteger();
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private LeaderboardView createView() {

        return new LeaderboardView(
                service,
                backCalls::incrementAndGet
        );
    }

    private void submit(
            LeaderboardCategory category,
            String name,
            int score,
            int coins,
            long seconds)
            throws IOException {

        assertTrue(
                service.submit(
                        new CompletedScore(
                                category,
                                score,
                                coins,
                                TIME.plusSeconds(seconds)
                        ),
                        name
                )
        );
    }

    private TableView<?> table(
            LeaderboardView view) {

        TableView<?> table =
                (TableView<?>) view.getRoot()
                        .lookup("#leaderboard-table");

        assertNotNull(table);

        return table;
    }

    @SuppressWarnings("unchecked")
    private ComboBox<LeaderboardCategory> selector(
            LeaderboardView view) {

        ComboBox<LeaderboardCategory> selector =
                (ComboBox<LeaderboardCategory>)
                        view.getRoot().lookup(
                                "#leaderboard-category"
                        );

        assertNotNull(selector);

        return selector;
    }

    private Label label(
            LeaderboardView view,
            String id) {

        Label label =
                (Label) view.getRoot().lookup(
                        "#" + id
                );

        assertNotNull(label);

        return label;
    }

    private Button button(
            LeaderboardView view,
            String id) {

        Button button =
                (Button) view.getRoot().lookup(
                        "#" + id
                );

        assertNotNull(button);

        return button;
    }

    private Object cellValue(
            TableView<?> table,
            int row,
            int column) {

        return table.getColumns()
                .get(column)
                .getCellData(row);
    }

    // =====================================================
    // Initial presentation
    // =====================================================

    // Test 1

    @Test
    void shouldCreateLeaderboardScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            Scene scene =
                    view.createScene();

            assertSame(
                    view.getRoot(),
                    scene.getRoot()
            );

            assertEquals(
                    "leaderboard-root",
                    scene.getRoot().getId()
            );

            assertTrue(
                    scene.getStylesheets().contains(
                            ResourceLoader.requireUrl(
                                    GameResources
                                            .LEADERBOARD_STYLESHEET
                            ).toExternalForm()
                    )
            );
        });
    }

    // Test 2

    @Test
    void shouldDisplayAllEightCategories()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertEquals(
                    8,
                    selector(view)
                            .getItems()
                            .size()
            );

            assertFalse(
                    selector(view).isEditable()
            );
        });
    }

    // Test 3

    @Test
    void shouldSelectEndlessNormalByDefault()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertEquals(
                    NORMAL,
                    selector(view).getValue()
            );
        });
    }

    // Test 4

    @Test
    void emptyLeaderboardShouldDisplayZeroStatistics()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertTrue(
                    table(view).getItems().isEmpty()
            );

            assertEquals(
                    "0",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );

            assertEquals(
                    "0 / 10",
                    label(
                            view,
                            "leaderboard-record-count"
                    ).getText()
            );

            Label placeholder =
                    (Label) table(view)
                            .getPlaceholder();

            assertEquals(
                    "No scores recorded yet.",
                    placeholder.getText()
            );

            assertFalse(
                    Files.exists(filePath)
            );
        });
    }

    // =====================================================
    // Table configuration
    // =====================================================

    // Test 5

    @Test
    void shouldDisplayAllRequiredColumns()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertEquals(
                    List.of(
                            "Rank",
                            "Player",
                            "Score",
                            "Coins",
                            "Achieved"
                    ),
                    table(view)
                            .getColumns()
                            .stream()
                            .map(column -> column.getText())
                            .toList()
            );
        });
    }

    // Test 6

    @Test
    void tableShouldNotAllowScoreEditing()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertFalse(
                    table(view).isEditable()
            );
        });
    }

    // Test 7

    @Test
    void columnsShouldPreserveOfficialRankingOrder()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            table(view).getColumns()
                    .forEach(column -> {

                        assertFalse(
                                column.isSortable()
                        );

                        assertFalse(
                                column.isReorderable()
                        );
                    });
        });
    }

    // =====================================================
    // Saved score presentation
    // =====================================================

    // Test 8

    @Test
    void shouldDisplaySavedLeaderboardEntry()
            throws Exception {

        submit(
                NORMAL,
                "Player One",
                150,
                20,
                0
        );

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            TableView<?> table =
                    table(view);

            assertEquals(
                    1,
                    table.getItems().size()
            );

            assertEquals(
                    1,
                    cellValue(table, 0, 0)
            );

            assertEquals(
                    "Player One",
                    cellValue(table, 0, 1)
            );

            assertEquals(
                    150,
                    cellValue(table, 0, 2)
            );

            assertEquals(
                    20,
                    cellValue(table, 0, 3)
            );

            assertFalse(
                    cellValue(table, 0, 4)
                            .toString()
                            .isBlank()
            );
        });
    }

    // Test 9

    @Test
    void shouldDisplayHighestScoreFirst()
            throws Exception {

        submit(NORMAL, "A", 50, 5, 0);

        submit(NORMAL, "B", 200, 20, 1);

        submit(NORMAL, "C", 100, 10, 2);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            TableView<?> table =
                    table(view);

            assertEquals(
                    3,
                    table.getItems().size()
            );

            assertEquals(
                    "B",
                    cellValue(table, 0, 1)
            );

            assertEquals(
                    "C",
                    cellValue(table, 1, 1)
            );

            assertEquals(
                    "A",
                    cellValue(table, 2, 1)
            );

            assertEquals(
                    1,
                    cellValue(table, 0, 0)
            );

            assertEquals(
                    2,
                    cellValue(table, 1, 0)
            );

            assertEquals(
                    3,
                    cellValue(table, 2, 0)
            );
        });
    }

    // Test 10

    @Test
    void shouldDisplayCorrectHighScoreAndRecordCount()
            throws Exception {

        submit(NORMAL, "A", 100, 10, 0);

        submit(NORMAL, "B", 250, 25, 1);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertEquals(
                    "250",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );

            assertEquals(
                    "2 / 10",
                    label(
                            view,
                            "leaderboard-record-count"
                    ).getText()
            );
        });
    }

    // Test 11

    @Test
    void shouldDisplayOnlyTopTenEntries()
            throws Exception {

        for (int index = 1;
             index <= 20;
             index++) {

            submit(
                    NORMAL,
                    "Player " + index,
                    index * 10,
                    index,
                    index
            );
        }

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            TableView<?> table =
                    table(view);

            assertEquals(
                    10,
                    table.getItems().size()
            );

            assertEquals(
                    200,
                    cellValue(table, 0, 2)
            );

            assertEquals(
                    110,
                    cellValue(table, 9, 2)
            );

            assertEquals(
                    10,
                    cellValue(table, 9, 0)
            );

            assertEquals(
                    "10 / 10",
                    label(
                            view,
                            "leaderboard-record-count"
                    ).getText()
            );
        });
    }

    // =====================================================
    // Category switching
    // =====================================================

    // Test 12

    @Test
    void changingDifficultyShouldDisplaySeparateRankings()
            throws Exception {

        submit(NORMAL, "Normal Player", 150, 20, 0);

        submit(EASY, "Easy Player", 300, 40, 1);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertEquals(
                    "Normal Player",
                    cellValue(table(view), 0, 1)
            );

            selector(view).setValue(EASY);

            assertEquals(
                    "Easy Player",
                    cellValue(table(view), 0, 1)
            );

            assertEquals(
                    "300",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );
        });
    }

    // Test 13

    @Test
    void changingGameModeShouldDisplaySeparateRankings()
            throws Exception {

        submit(NORMAL, "Endless Player", 300, 40, 0);

        submit(ADVENTURE, "Adventure Player", 150, 10, 1);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            selector(view).setValue(
                    ADVENTURE
            );

            assertEquals(
                    "Adventure Player",
                    cellValue(table(view), 0, 1)
            );

            assertEquals(
                    "150",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );
        });
    }

    // Test 14

    @Test
    void switchingToEmptyCategoryShouldClearOldScores()
            throws Exception {

        submit(NORMAL, "Player", 150, 20, 0);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            selector(view).setValue(
                    ADVENTURE
            );

            assertTrue(
                    table(view).getItems().isEmpty()
            );

            assertEquals(
                    "0",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );

            assertEquals(
                    "0 / 10",
                    label(
                            view,
                            "leaderboard-record-count"
                    ).getText()
            );
        });
    }

    // Test 15

    @Test
    void switchingBackShouldRestoreOriginalCategory()
            throws Exception {

        submit(NORMAL, "Normal Player", 150, 20, 0);

        submit(EASY, "Easy Player", 300, 40, 1);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            selector(view).setValue(EASY);

            selector(view).setValue(NORMAL);

            assertEquals(
                    "Normal Player",
                    cellValue(table(view), 0, 1)
            );

            assertEquals(
                    "150",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );
        });
    }

    // =====================================================
    // Refresh behaviour
    // =====================================================

    // Test 16

    @Test
    void refreshShouldLoadNewlySavedScores()
            throws Exception {

        LeaderboardView[] holder =
                new LeaderboardView[1];

        FxTestSupport.runAndWait(() -> {

            holder[0] = createView();

            assertTrue(
                    table(holder[0])
                            .getItems()
                            .isEmpty()
            );
        });

        submit(NORMAL, "New Player", 250, 30, 0);

        FxTestSupport.runAndWait(() -> {

            button(
                    holder[0],
                    "leaderboard-refresh-button"
            ).fire();

            assertEquals(
                    1,
                    table(holder[0])
                            .getItems()
                            .size()
            );

            assertEquals(
                    "New Player",
                    cellValue(
                            table(holder[0]),
                            0,
                            1
                    )
            );

            assertEquals(
                    "250",
                    label(
                            holder[0],
                            "leaderboard-high-score"
                    ).getText()
            );
        });
    }

    // Test 17

    @Test
    void repeatedRefreshShouldNotDuplicateEntries()
            throws Exception {

        submit(NORMAL, "Player", 150, 20, 0);

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            view.refresh();

            view.refresh();

            view.refresh();

            assertEquals(
                    1,
                    table(view)
                            .getItems()
                            .size()
            );
        });
    }

    // =====================================================
    // Error handling
    // =====================================================

    // Test 18

    @Test
    void corruptedFileShouldDisplayErrorMessage()
            throws Exception {

        Files.writeString(
                filePath,
                "INVALID_LEADERBOARD\n"
        );

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            assertTrue(
                    table(view).getItems().isEmpty()
            );

            Label status = label(
                    view,
                    "leaderboard-status"
            );

            assertTrue(status.isVisible());

            assertTrue(
                    status.getText().contains(
                            "Unable to load saved scores"
                    )
            );

            assertEquals(
                    "—",
                    label(
                            view,
                            "leaderboard-high-score"
                    ).getText()
            );
        });

        assertEquals(
                "INVALID_LEADERBOARD\n",
                Files.readString(filePath)
        );
    }

    // Test 19

    @Test
    void refreshShouldRecoverAfterFileIsRepaired()
            throws Exception {

        Files.writeString(
                filePath,
                "INVALID_LEADERBOARD\n"
        );

        LeaderboardView[] holder =
                new LeaderboardView[1];

        FxTestSupport.runAndWait(() -> {

            holder[0] = createView();

            assertTrue(
                    label(
                            holder[0],
                            "leaderboard-status"
                    ).isVisible()
            );
        });

        Files.delete(filePath);

        submit(NORMAL, "Player", 150, 20, 0);

        FxTestSupport.runAndWait(() -> {

            holder[0].refresh();

            assertFalse(
                    label(
                            holder[0],
                            "leaderboard-status"
                    ).isVisible()
            );

            assertEquals(
                    1,
                    table(holder[0])
                            .getItems()
                            .size()
            );

            assertEquals(
                    "150",
                    label(
                            holder[0],
                            "leaderboard-high-score"
                    ).getText()
            );
        });
    }

    // Test 20

    @Test
    void failedRefreshShouldClearPreviouslyDisplayedScores()
            throws Exception {

        submit(NORMAL, "Player", 150, 20, 0);

        LeaderboardView[] holder =
                new LeaderboardView[1];

        FxTestSupport.runAndWait(() -> {

            holder[0] = createView();

            assertEquals(
                    1,
                    table(holder[0])
                            .getItems()
                            .size()
            );
        });

        Files.writeString(
                filePath,
                "INVALID_FILE\n"
        );

        FxTestSupport.runAndWait(() -> {

            holder[0].refresh();

            assertTrue(
                    table(holder[0])
                            .getItems()
                            .isEmpty()
            );

            assertTrue(
                    label(
                            holder[0],
                            "leaderboard-status"
                    ).isVisible()
            );
        });
    }

    // =====================================================
    // Main menu navigation
    // =====================================================

    // Test 21

    @Test
    void backButtonShouldInvokeNavigationAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            button(
                    view,
                    "leaderboard-back-button"
            ).fire();

            assertEquals(
                    1,
                    backCalls.get()
            );
        });
    }

    // Test 22

    @Test
    void escapeShouldInvokeNavigationAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            Scene scene =
                    view.createScene();

            Event.fireEvent(
                    scene,
                    new KeyEvent(
                            KeyEvent.KEY_PRESSED,
                            "",
                            "",
                            KeyCode.ESCAPE,
                            false,
                            false,
                            false,
                            false
                    )
            );

            assertEquals(
                    1,
                    backCalls.get()
            );
        });
    }

    // Test 23

    @Test
    void categorySwitchShouldNotInvokeBackAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            LeaderboardView view =
                    createView();

            selector(view).setValue(EASY);

            selector(view).setValue(ADVENTURE);

            assertEquals(
                    0,
                    backCalls.get()
            );
        });
    }

    // =====================================================
    // Dependency validation
    // =====================================================

    // Test 24

    @Test
    void shouldRejectNullLeaderboardService()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new LeaderboardView(
                            null,
                            () -> {}
                    )
            );
        });
    }

    // Test 25

    @Test
    void shouldRejectNullNavigationAction()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new LeaderboardView(
                            service,
                            null
                    )
            );
        });
    }
}
