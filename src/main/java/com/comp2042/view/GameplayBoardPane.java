package com.comp2042.view;

import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.StackPane;

import java.util.Objects;

/**
 * F14 - Displays gameplay information in the
 * unused space surrounding the existing board.
 *
 * The canvas remains centred at its original size.
 */
public final class GameplayBoardPane extends StackPane {

    private static final double GUIDE_GAP = 12.0;

    private final Canvas boardCanvas;

    private final ControlsGuideView controlsGuide;

    public GameplayBoardPane(Canvas boardCanvas) {

        this.boardCanvas =
                Objects.requireNonNull(
                        boardCanvas,
                        "Board canvas must not be null"
                );

        this.controlsGuide =
                new ControlsGuideView();

        setAlignment(Pos.CENTER);

        // Retain the original board container behaviour.

        setMinSize(0, 0);

        // F14 - An unmanaged guide cannot increase
        // the preferred size of the gameplay container.

        controlsGuide.setManaged(false);

        controlsGuide.setVisible(false);

        getChildren().addAll(
                boardCanvas,
                controlsGuide
        );
    }

    /**
     * Layout the original board and any gameplay overlays
     * before positioning the keyboard guide.
     */
    @Override
    protected void layoutChildren() {

        super.layoutChildren();

        layoutControlsGuide();
    }

    /**
     * Positions the keyboard guide using only the
     * space available to the left of the canvas.
     */
    private void layoutControlsGuide() {

        Bounds boardBounds =
                boardCanvas.getBoundsInParent();

        double leftEdge =
                snappedLeftInset();

        double topEdge =
                snappedTopInset();

        double bottomEdge =
                getHeight() - snappedBottomInset();

        double availableWidth =
                boardBounds.getMinX()
                        - leftEdge
                        - GUIDE_GAP;

        double availableHeight =
                bottomEdge - topEdge;

        // Do not shrink or move the game board
        // to accommodate the keyboard guide.

        if (availableWidth < ControlsGuideView.MIN_WIDTH
                || availableHeight <= 0) {

            controlsGuide.setVisible(false);

            return;
        }

        double guideWidth = Math.min(
                availableWidth,
                ControlsGuideView.MAX_WIDTH
        );

        double guideHeight =
                controlsGuide.prefHeight(guideWidth);

        if (guideHeight > availableHeight) {

            controlsGuide.setVisible(false);

            return;
        }

        // Centre the guide horizontally in the
        // available space beside the board.

        double guideX =
                leftEdge
                        + (availableWidth - guideWidth) / 2;

        // Align with the top of the board whenever
        // sufficient vertical space is available.

        double guideY = Math.max(
                topEdge,
                Math.min(
                        boardBounds.getMinY(),
                        bottomEdge - guideHeight
                )
        );

        controlsGuide.resizeRelocate(
                guideX,
                guideY,
                guideWidth,
                guideHeight
        );

        controlsGuide.setVisible(true);
    }
}