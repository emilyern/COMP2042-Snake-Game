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
 * Both guides are unmanaged so they cannot change
 * the preferred dimensions of the gameplay board.
 */
public final class GameplayBoardPane extends StackPane {

    private static final double GUIDE_GAP = 12.0;

    private final Canvas boardCanvas;

    private final ControlsGuideView controlsGuide;

    private final ObjectiveGuideView objectiveGuide;

    private final CoinGuideView coinGuide;

    /**
     * Preserves compatibility with existing layout tests.
     */
    public GameplayBoardPane(Canvas boardCanvas) {

        this(boardCanvas, null);
    }

    /**
     * F14 - Creates a board with controls, objectives
     * and coin information.
     */
    public GameplayBoardPane(
            Canvas boardCanvas,
            Game game) {

        this.boardCanvas =
                Objects.requireNonNull(
                        boardCanvas,
                        "Board canvas must not be null"
                );

        this.controlsGuide =
                new ControlsGuideView();

        setAlignment(Pos.CENTER);

        setMinSize(0, 0);

        // Unmanaged guides do not affect the original
        // canvas or container preferred dimensions.

        controlsGuide.setManaged(false);

        controlsGuide.setVisible(false);

        getChildren().addAll(
                boardCanvas,
                controlsGuide
        );

        if (game != null) {

            // F14 - Objective below keyboard controls.

            objectiveGuide =
                    new ObjectiveGuideView(game);

            controlsGuide.getChildren().add(
                    objectiveGuide
            );

            // F14 - Coin reference on the right.

            coinGuide =
                    new CoinGuideView(
                            game.isPowerUp()
                    );

            coinGuide.setManaged(false);

            coinGuide.setVisible(false);

            getChildren().add(coinGuide);

        } else {

            objectiveGuide = null;

            coinGuide = null;
        }
    }

    /**
     * Refreshes the current objective without
     * changing the gameplay board.
     */
    public void refreshObjective() {

        if (objectiveGuide != null
                && objectiveGuide.refresh()) {

            requestLayout();
        }
    }

    /**
     * Layout the existing board and gameplay overlays
     * before positioning the information guides.
     */
    @Override
    protected void layoutChildren() {

        super.layoutChildren();

        layoutControlsGuide();

        layoutCoinGuide();
    }

    /**
     * Positions the keyboard controls and objective
     * in the space to the left of the board.
     */
    private void layoutControlsGuide() {

        Bounds boardBounds =
                boardCanvas.getBoundsInParent();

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
                ControlsGuideView.MAX_WIDTH
        );
    }

    /**
     * Positions the coin reference guide
     * in the space to the right of the board.
     */
    private void layoutCoinGuide() {

        if (coinGuide == null) {

            return;
        }

        Bounds boardBounds =
                boardCanvas.getBoundsInParent();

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
                CoinGuideView.MAX_WIDTH
        );
    }

    /**
     * F14 - Shared sidebar layout logic.
     *
     * The guide is hidden whenever the available
     * space is insufficient.
     */
    private void layoutGuide(
            Region guide,
            double availableStartX,
            double availableWidth,
            double minimumWidth,
            double maximumWidth) {

        Bounds boardBounds =
                boardCanvas.getBoundsInParent();

        double topEdge =
                snappedTopInset();

        double bottomEdge =
                getHeight() - snappedBottomInset();

        double availableHeight =
                bottomEdge - topEdge;

        if (availableWidth < minimumWidth
                || availableHeight <= 0) {

            guide.setVisible(false);

            return;
        }

        double guideWidth = Math.min(
                availableWidth,
                maximumWidth
        );

        double guideHeight =
                guide.prefHeight(guideWidth);

        if (!Double.isFinite(guideHeight)
                || guideHeight > availableHeight) {

            guide.setVisible(false);

            return;
        }

        // Centre the guide within the available
        // horizontal space.

        double guideX =
                availableStartX

                        + (availableWidth - guideWidth)
                        / 2.0;

        // Align with the top of the board,
        // while keeping the guide inside the container.

        double guideY = Math.max(

                topEdge,

                Math.min(
                        boardBounds.getMinY(),
                        bottomEdge - guideHeight
                )
        );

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