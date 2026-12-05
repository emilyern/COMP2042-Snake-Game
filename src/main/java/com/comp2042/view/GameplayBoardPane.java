package com.comp2042.view;

import com.comp2042.model.Game;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/**
 * F14 - Displays gameplay information in the
 * unused space surrounding the existing board.
 *
 * The original canvas dimensions and centre
 * position are preserved.
 */
public final class GameplayBoardPane extends StackPane {

    private static final double GUIDE_GAP = 12.0;

    private final Canvas boardCanvas;

    private final ControlsGuideView controlsGuide;

    private final ObjectiveGuideView objectiveGuide;

    private final CoinGuideView coinGuide;

    /**
     * Creates a board with keyboard instructions.
     */
    public GameplayBoardPane(Canvas boardCanvas) {

        this(boardCanvas, null);
    }

    /**
     * Creates a board with controls, objectives
     * and coin information.
     */
    public GameplayBoardPane(
            Canvas boardCanvas,
            Game game) {

        this.boardCanvas = Objects.requireNonNull(
                boardCanvas,
                "Board canvas must not be null"
        );

        this.controlsGuide =
                new ControlsGuideView();

        setAlignment(Pos.CENTER);

        setMinSize(0, 0);

        // Retain the original board as the managed
        // centre component.

        getChildren().add(boardCanvas);

        // F14 - Guides must not influence the
        // preferred dimensions of the container.

        installGuide(controlsGuide);

        if (game != null) {

            objectiveGuide =
                    new ObjectiveGuideView(game);

            controlsGuide.getChildren().add(
                    objectiveGuide
            );

            coinGuide = new CoinGuideView(
                    game.isPowerUp()
            );

            installGuide(coinGuide);

        } else {

            objectiveGuide = null;

            coinGuide = null;
        }

        // F14 - Automatically recalculate the layout
        // whenever the fullscreen renderer changes
        // the canvas dimensions.

        boardCanvas.widthProperty().addListener(
                (observable, oldValue, newValue) ->
                        requestLayout()
        );

        boardCanvas.heightProperty().addListener(
                (observable, oldValue, newValue) ->
                        requestLayout()
        );
    }

    /**
     * Installs a sidebar without allowing it to
     * change the board container's preferred size.
     */
    private void installGuide(Region guide) {

        guide.setManaged(false);

        guide.setVisible(false);

        guide.setMouseTransparent(true);

        guide.setFocusTraversable(false);

        getChildren().add(guide);
    }

    /**
     * Refreshes the current gameplay objective.
     */
    public void refreshObjective() {

        if (objectiveGuide != null
                && objectiveGuide.refresh()) {

            requestLayout();
        }
    }

    /**
     * Positions the original board and any existing
     * gameplay overlays before laying out the guides.
     */
    @Override
    protected void layoutChildren() {

        super.layoutChildren();

        Bounds boardBounds =
                boardCanvas.getBoundsInParent();

        layoutControlsGuide(boardBounds);

        layoutCoinGuide(boardBounds);
    }

    /**
     * Positions the controls and objective guide
     * to the left of the original gameplay board.
     */
    private void layoutControlsGuide(
            Bounds boardBounds) {

        double leftEdge =
                snappedLeftInset();

        double availableWidth =
                boardBounds.getMinX()
                        - leftEdge
                        - GUIDE_GAP;

        layoutGuide(
                controlsGuide,
                leftEdge,
                availableWidth,
                ControlsGuideView.MIN_WIDTH,
                ControlsGuideView.MAX_WIDTH,
                boardBounds
        );
    }

    /**
     * Positions the coin and power-up reference
     * guide to the right of the gameplay board.
     */
    private void layoutCoinGuide(
            Bounds boardBounds) {

        if (coinGuide == null) {

            return;
        }

        double rightEdge =
                getWidth() - snappedRightInset();

        double guideStart =
                boardBounds.getMaxX() + GUIDE_GAP;

        double availableWidth =
                rightEdge - guideStart;

        layoutGuide(
                coinGuide,
                guideStart,
                availableWidth,
                CoinGuideView.MIN_WIDTH,
                CoinGuideView.MAX_WIDTH,
                boardBounds
        );
    }

    /**
     * Shared responsive layout logic.
     *
     * A guide is only displayed when it can fit
     * completely inside the available space.
     */
    private void layoutGuide(
            Region guide,
            double availableStartX,
            double availableWidth,
            double minimumWidth,
            double maximumWidth,
            Bounds boardBounds) {

        double topEdge =
                snappedTopInset();

        double bottomEdge =
                getHeight() - snappedBottomInset();

        double availableHeight =
                bottomEdge - topEdge;

        // Reject insufficient or invalid space.

        if (!Double.isFinite(availableWidth)
                || !Double.isFinite(availableHeight)
                || availableWidth < minimumWidth
                || availableHeight <= 0) {

            guide.setVisible(false);

            return;
        }

        // Never increase the window or reduce
        // the board size to accommodate a guide.

        double guideWidth = Math.min(
                availableWidth,
                maximumWidth
        );

        // Measure the content using the actual
        // available width, including wrapped text.

        double guideHeight =
                Math.ceil(
                        guide.prefHeight(guideWidth)
                );

        if (!Double.isFinite(guideHeight)
                || guideHeight <= 0
                || guideHeight > availableHeight) {

            guide.setVisible(false);

            return;
        }

        // Centre the guide horizontally inside
        // the available sidebar space.

        double guideX =
                availableStartX
                        + (availableWidth - guideWidth)
                        / 2.0;

        // Align with the top of the game board
        // whenever sufficient space is available.

        double guideY = Math.max(
                topEdge,
                Math.min(
                        boardBounds.getMinY(),
                        bottomEdge - guideHeight
                )
        );

        // Position the guide without affecting the
        // managed board or other gameplay components.

        guide.resizeRelocate(
                guideX,
                guideY,
                guideWidth,
                guideHeight
        );

        guide.setVisible(true);

        guide.layout();
    }
}