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
 * <p>The original canvas dimensions and centre
 * position are preserved.</p>
 *
 * <p>The controls and objective guides are positioned
 * on the left of the board, while the coin guide is
 * positioned on the right.</p>
 *
 * <p>Sidebars are unmanaged graphical components.
 * Consequently, they do not contribute to the
 * preferred dimensions of the board container.</p>
 *
 * <p>Each guide is displayed only when sufficient
 * horizontal and vertical space is available.
 * Insufficient space causes the corresponding guide
 * to be hidden rather than resizing the gameplay board.</p>
 *
 * <p>The layout is recalculated when the canvas dimensions
 * change or the displayed objective information is updated.</p>
 *
 * @see GameView
 * @see ControlsGuideView
 * @see ObjectiveGuideView
 * @see CoinGuideView
 */
public final class GameplayBoardPane extends StackPane {

    /** Minimum horizontal separation between the board and each guide. */
    private static final double GUIDE_GAP = 12.0;

    /** Managed canvas representing the original gameplay board. */
    private final Canvas boardCanvas;

    /** Guide displaying supported gameplay keyboard controls. */
    private final ControlsGuideView controlsGuide;

    /** Optional guide displaying the current gameplay objective. */
    private final ObjectiveGuideView objectiveGuide;

    /** Optional guide displaying coin and power-up information. */
    private final CoinGuideView coinGuide;

    /**
     * Creates a board with keyboard instructions.
     *
     * <p>No objective or coin guide is created when
     * using this constructor.</p>
     *
     * @param boardCanvas the canvas displaying the gameplay board
     * @throws NullPointerException if the board canvas is null
     */
    public GameplayBoardPane(Canvas boardCanvas) {

        this(boardCanvas, null);
    }

    /**
     * Creates a board with controls, objectives
     * and coin information.
     *
     * <p>The canvas remains the managed central component,
     * while sidebars are installed as unmanaged components.</p>
     *
     * <p>When a game model is supplied, the objective guide
     * is added to the controls guide and a separate coin
     * reference guide is created. Otherwise, only the
     * keyboard reference is installed.</p>
     *
     * <p>Canvas dimension listeners request a new layout
     * whenever the board is resized.</p>
     *
     * @param boardCanvas the canvas displaying gameplay
     * @param game the game supplying objective and power-up
     *             information, or null for controls only
     * @throws NullPointerException if the board canvas is null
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
     *
     * <p>The guide is initially hidden and excluded from
     * ordinary managed layout calculations.</p>
     *
     * <p>Mouse interaction and focus traversal are disabled
     * for the guide so that it remains an informational
     * component rather than an interactive control.</p>
     *
     * @param guide the graphical guide to install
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
     *
     * <p>A new layout is requested only when the objective
     * guide exists and its displayed information changes.</p>
     *
     * <p>This avoids unnecessary explicit layout requests
     * when the objective text remains unchanged.</p>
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
     *
     * <p>Delegates ordinary managed-component layout to
     * {@link StackPane}. The canvas bounds are then used
     * to calculate available space for the two sidebars.</p>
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
     *
     * <p>The available horizontal space is calculated
     * from the container's left inset, the left edge
     * of the canvas and the required guide gap.</p>
     *
     * @param boardBounds the canvas bounds in the parent container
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
     *
     * <p>The operation is ignored when no coin guide
     * has been installed.</p>
     *
     * <p>Available horizontal space is calculated
     * between the board's right edge, the guide gap
     * and the container's right inset.</p>
     *
     * @param boardBounds the canvas bounds in the parent container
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
     * <p>A guide is only displayed when it can fit
     * completely inside the available space.</p>
     *
     * <p>Invalid dimensions, insufficient horizontal space
     * or excessive preferred content height cause the
     * guide to be hidden.</p>
     *
     * <p>The guide width is limited by its configured
     * maximum width. Its preferred height is then measured
     * using that width to account for wrapped text.</p>
     *
     * <p>Visible guides are centred horizontally within
     * the available sidebar space and aligned as closely
     * as possible with the top of the gameplay board,
     * subject to the container's vertical boundaries.</p>
     *
     * <p>The board dimensions are not modified by
     * this layout operation.</p>
     *
     * @param guide the sidebar to position
     * @param availableStartX the horizontal start of the available space
     * @param availableWidth the available sidebar width
     * @param minimumWidth the minimum width required to display the guide
     * @param maximumWidth the maximum permitted guide width
     * @param boardBounds the canvas bounds used for vertical alignment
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