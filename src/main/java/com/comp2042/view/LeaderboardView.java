
package com.comp2042.view;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategories;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.geometry.Pos;

import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import javafx.scene.input.KeyCode;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import javafx.util.StringConverter;

import java.io.IOException;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Logger;

// F09 - Dedicated leaderboard presentation.
public final class LeaderboardView {

    private static final Logger LOGGER =
            GameLogger.getLogger(
                    LeaderboardView.class
            );

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd MMM yyyy HH:mm",
                    Locale.ENGLISH
            ).withZone(
                    ZoneId.systemDefault()
            );

    private final LeaderboardService service;

    private final Runnable backAction;

    private final BorderPane root =
            new BorderPane();

    private final ComboBox<LeaderboardCategory>
            categorySelector = new ComboBox<>();

    private final TableView<RankedEntry> table =
            new TableView<>();

    private final Label highScoreLabel =
            new Label("0");

    private final Label recordCountLabel =
            new Label("0 / " + Leaderboard.MAX_ENTRIES);

    private final Label statusLabel =
            new Label();

    private final Label emptyLabel =
            new Label("No scores recorded yet.");

    // F09 - Immutable row projection for the table.

    private record RankedEntry(
            int rank,
            LeaderboardEntry entry) {
    }

    public LeaderboardView(
            LeaderboardService service,
            Runnable backAction) {

        this.service =
                Objects.requireNonNull(service);

        this.backAction =
                Objects.requireNonNull(backAction);

        initialiseLayout();

        initialiseCategorySelector();

        initialiseTable();

        refresh();
    }

    // =====================================================
    // Scene
    // =====================================================

    public Scene createScene() {

        Scene scene = new Scene(
                root,
                760,
                650
        );

        scene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.LEADERBOARD_STYLESHEET
                ).toExternalForm()
        );

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                event.consume();

                backAction.run();
            }
        });

        return scene;
    }

    public BorderPane getRoot() {

        return root;
    }

    // =====================================================
    // Main layout
    // =====================================================

    private void initialiseLayout() {

        root.setId("leaderboard-root");

        root.getStyleClass().add(
                "leaderboard-root"
        );

        // Screen heading.

        Label heading =
                new Label("LEADERBOARD");

        heading.getStyleClass().add(
                "leaderboard-title"
        );

        Label subtitle =
                new Label(
                        "Top 10 player records"
                );

        subtitle.getStyleClass().add(
                "leaderboard-subtitle"
        );

        VBox header = new VBox(
                4,
                heading,
                subtitle
        );

        header.setAlignment(Pos.CENTER);

        // Category selection and refresh.

        Label categoryLabel =
                new Label("Game category");

        categoryLabel.getStyleClass().add(
                "leaderboard-field-label"
        );

        categoryLabel.setLabelFor(
                categorySelector
        );

        Button refreshButton =
                new Button("Refresh");

        refreshButton.setId(
                "leaderboard-refresh-button"
        );

        refreshButton.getStyleClass().add(
                "leaderboard-secondary-button"
        );

        refreshButton.setOnAction(
                event -> refresh()
        );

        HBox selectorRow = new HBox(
                10,
                categorySelector,
                refreshButton
        );

        selectorRow.setAlignment(
                Pos.CENTER_LEFT
        );

        HBox.setHgrow(
                categorySelector,
                Priority.ALWAYS
        );

        categorySelector.setMaxWidth(
                Double.MAX_VALUE
        );

        VBox selectorSection = new VBox(
                6,
                categoryLabel,
                selectorRow
        );

        // High score statistics.

        highScoreLabel.setId(
                "leaderboard-high-score"
        );

        recordCountLabel.setId(
                "leaderboard-record-count"
        );

        VBox highScoreCard = createStatCard(
                "HIGH SCORE",
                highScoreLabel
        );

        VBox recordCard = createStatCard(
                "RECORDS",
                recordCountLabel
        );

        HBox statistics = new HBox(
                12,
                highScoreCard,
                recordCard
        );

        HBox.setHgrow(
                highScoreCard,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                recordCard,
                Priority.ALWAYS
        );

        // Status message.

        statusLabel.setId(
                "leaderboard-status"
        );

        statusLabel.setWrapText(true);

        statusLabel.getStyleClass().add(
                "leaderboard-status"
        );

        statusLabel.managedProperty().bind(
                statusLabel.visibleProperty()
        );

        statusLabel.setVisible(false);

        // Main content.

        VBox content = new VBox(
                16,
                header,
                selectorSection,
                statistics,
                table,
                statusLabel
        );

        VBox.setVgrow(
                table,
                Priority.ALWAYS
        );

        root.setCenter(content);

        // Footer and navigation.

        Label information = new Label(
                "Ranked by score, collected coins "
                        + "and earliest achievement."
        );

        information.setWrapText(true);

        information.getStyleClass().add(
                "leaderboard-information"
        );

        Button backButton =
                new Button("BACK TO MAIN MENU");

        backButton.setId(
                "leaderboard-back-button"
        );

        backButton.getStyleClass().add(
                "leaderboard-primary-button"
        );

        backButton.setMaxWidth(
                Double.MAX_VALUE
        );

        backButton.setOnAction(
                event -> backAction.run()
        );

        VBox footer = new VBox(
                10,
                information,
                backButton
        );

        footer.setAlignment(Pos.CENTER);

        root.setBottom(footer);
    }

    // =====================================================
    // Category selection
    // =====================================================

    private void initialiseCategorySelector() {

        categorySelector.setId(
                "leaderboard-category"
        );

        categorySelector.setEditable(false);

        categorySelector.setConverter(
                new StringConverter<>() {

                    @Override
                    public String toString(
                            LeaderboardCategory category) {

                        return category == null
                                ? ""
                                : category.getDisplayName();
                    }

                    @Override
                    public LeaderboardCategory fromString(
                            String value) {

                        throw new UnsupportedOperationException(
                                "Category selection is not editable"
                        );
                    }
                }
        );

        categorySelector.getItems().setAll(
                LeaderboardCategories.all()
        );

        categorySelector.setValue(
                LeaderboardCategories.defaultCategory()
        );

        categorySelector.valueProperty().addListener(
                (observable, previous, current) ->
                        refresh()
        );
    }

    // =====================================================
    // Table configuration
    // =====================================================

    private void initialiseTable() {

        table.setId(
                "leaderboard-table"
        );

        table.setEditable(false);

        table.setMinHeight(200);

        table.setPrefHeight(340);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        emptyLabel.setId(
                "leaderboard-empty"
        );

        table.setPlaceholder(
                emptyLabel
        );

        TableColumn<RankedEntry, Number> rankColumn =
                new TableColumn<>("Rank");

        rankColumn.setCellValueFactory(
                cell -> new ReadOnlyIntegerWrapper(
                        cell.getValue().rank()
                )
        );

        rankColumn.setPrefWidth(60);

        TableColumn<RankedEntry, String> playerColumn =
                new TableColumn<>("Player");

        playerColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        cell.getValue()
                                .entry()
                                .playerName()
                )
        );

        playerColumn.setPrefWidth(180);

        TableColumn<RankedEntry, Number> scoreColumn =
                new TableColumn<>("Score");

        scoreColumn.setCellValueFactory(
                cell -> new ReadOnlyIntegerWrapper(
                        cell.getValue()
                                .entry()
                                .score()
                )
        );

        scoreColumn.setPrefWidth(90);

        TableColumn<RankedEntry, Number> coinsColumn =
                new TableColumn<>("Coins");

        coinsColumn.setCellValueFactory(
                cell -> new ReadOnlyIntegerWrapper(
                        cell.getValue()
                                .entry()
                                .coinsCollected()
                )
        );

        coinsColumn.setPrefWidth(80);

        TableColumn<RankedEntry, String> dateColumn =
                new TableColumn<>("Achieved");

        dateColumn.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        DATE_FORMAT.format(
                                cell.getValue()
                                        .entry()
                                        .achievedAt()
                        )
                )
        );

        dateColumn.setPrefWidth(170);

        // Preserve the official ranking order.

        table.getColumns().add(rankColumn);
        table.getColumns().add(playerColumn);
        table.getColumns().add(scoreColumn);
        table.getColumns().add(coinsColumn);
        table.getColumns().add(dateColumn);

        for (TableColumn<RankedEntry, ?> column
                : table.getColumns()) {

            column.setSortable(false);

            column.setReorderable(false);
        }
    }

    // =====================================================
    // Load selected category
    // =====================================================

    public void refresh() {

        LeaderboardCategory category =
                categorySelector.getValue();

        clearPresentation();

        if (category == null) {

            return;
        }

        try {

            List<LeaderboardEntry> entries =
                    service.getEntries(category);

            for (int index = 0;
                 index < entries.size();
                 index++) {

                table.getItems().add(
                        new RankedEntry(
                                index + 1,
                                entries.get(index)
                        )
                );
            }

            int highScore =
                    entries.isEmpty()
                            ? 0
                            : entries.getFirst().score();

            highScoreLabel.setText(
                    String.valueOf(highScore)
            );

            recordCountLabel.setText(
                    entries.size()
                            + " / "
                            + Leaderboard.MAX_ENTRIES
            );

        } catch (IOException
                 | SecurityException exception) {

            highScoreLabel.setText("—");

            recordCountLabel.setText("—");

            emptyLabel.setText(
                    "Leaderboard unavailable."
            );

            statusLabel.setText(
                    "Unable to load saved scores. "
                            + "Select Refresh to try again."
            );

            statusLabel.setVisible(true);

            GameLogger.warning(
                    LOGGER,
                    "Unable to load leaderboard category",
                    exception
            );
        }
    }

    private void clearPresentation() {

        table.getItems().clear();

        highScoreLabel.setText("0");

        recordCountLabel.setText(
                "0 / " + Leaderboard.MAX_ENTRIES
        );

        emptyLabel.setText(
                "No scores recorded yet."
        );

        statusLabel.setText("");

        statusLabel.setVisible(false);
    }

    // =====================================================
    // Statistics card
    // =====================================================

    private VBox createStatCard(
            String title,
            Label value) {

        Label titleLabel =
                new Label(title);

        titleLabel.getStyleClass().add(
                "leaderboard-stat-title"
        );

        value.getStyleClass().add(
                "leaderboard-stat-value"
        );

        VBox card = new VBox(
                5,
                titleLabel,
                value
        );

        card.getStyleClass().add(
                "leaderboard-stat-card"
        );

        card.setMaxWidth(
                Double.MAX_VALUE
        );

        card.setAlignment(Pos.CENTER_LEFT);

        return card;
    }
}
