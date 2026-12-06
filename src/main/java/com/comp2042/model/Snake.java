package com.comp2042.model;

import com.comp2042.model.powerup.Coin;
import com.comp2042.model.save.GameSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/**
 * Represents the mutable gameplay state of the snake.
 *
 * <p>The snake maintains its head position separately
 * from its body segments. Internal body segments are
 * ordered from tail to head, excluding the head itself.</p>
 *
 * <p>This class is responsible for movement, growth,
 * collision handling and temporary border-wrapping
 * behaviour. Boundary calculations are delegated to
 * {@link Board}, while collision detection is delegated
 * to {@link CollisionChecker}.</p>
 *
 * <p>Movement is validated before modifying the snake's
 * positions. This allows collision protection to be
 * applied without leaving the snake in an invalid
 * or partially updated state.</p>
 *
 * @see Board
 * @see CollisionChecker
 * @see Direction
 * @see GridPoint
 * @see GameSnapshot
 */
public class Snake {

    /** Whether the snake has suffered a fatal collision. */
    private boolean dead = false;

    /** Current position of the snake's head. */
    private GridPoint head;

    /** Body segments stored in tail-to-head order. */
    private final ArrayList<GridPoint> body =
            new ArrayList<>();

    /** Board used for boundary validation and wrapping. */
    private final Board board;

    /** Obstacle model used during collision detection. */
    private final Obstacle obstacle;

    /** Whether border wrapping is enabled by default. */
    private final boolean noBorder;

    /** Whether temporary border wrapping is enabled. */
    private boolean ignoreBorders = false;

    // R17 - Descriptive field naming.

    /** Current graphical rotation of the snake's head. */
    private int headRotation = 270;

    /**
     * Creates a snake with its initial two-cell body.
     *
     * <p>The head is placed at the centre of the board
     * and the first body segment is placed one cell
     * to its right. The snake initially faces left.</p>
     *
     * @param width the board width in grid cells
     * @param height the board height in grid cells
     * @param noBorder whether border wrapping is enabled by default
     * @param obstacle the obstacle model used for collision checking
     * @throws IllegalArgumentException if the board dimensions
     *         are rejected by {@link Board}
     */
    public Snake(
            int width,
            int height,
            boolean noBorder,
            Obstacle obstacle) {

        this.board = new Board(width, height);

        this.noBorder = noBorder;

        this.obstacle = obstacle;

        head = new GridPoint(
                width / 2,
                height / 2
        );

        body.add(
                new GridPoint(
                        width / 2 + 1,
                        height / 2
                )
        );
    }

    // =====================================================
    // Existing movement interfaces
    // =====================================================

    /**
     * Creates an immutable snapshot of all occupied
     * snake positions.
     *
     * <p>Unlike the internal body representation, the
     * returned list contains the head followed by body
     * segments in head-to-tail order. This ordering
     * is used by the saved-game representation.</p>
     *
     * @return an immutable list of occupied cells
     *         in head-to-tail order
     */
    public List<GridPoint> snapshotBody() {
        ArrayList<GridPoint> positions = new ArrayList<>();
        positions.add(head);
        positions.addAll(body.reversed());
        return List.copyOf(positions);
    }

    /**
     * Reconstructs a snake from a saved game snapshot.
     *
     * <p>The saved positions are validated before restoration.
     * The saved snake must contain at least two cells,
     * and its length must equal the initial length plus
     * the number of collected coins.</p>
     *
     * <p>Saved body positions are converted from head-to-tail
     * order into the model's internal tail-to-head order.
     * The head rotation is restored using the appropriate
     * movement direction, accounting for pending input.</p>
     *
     * <p>On boards wider and higher than two cells, the
     * restored direction must agree with the adjacent
     * head and body positions.</p>
     *
     * @param snapshot the saved gameplay state
     * @param obstacle the obstacle model associated with the
     *                 restored session
     * @return a reconstructed snake containing the saved positions,
     *         head rotation and effective border behaviour
     * @throws IllegalArgumentException if the saved body,
     *         length or head direction is invalid
     */
    public static Snake restore(GameSnapshot snapshot,
                                Obstacle obstacle) {
        BoardStateRestorer.validateSnakeBody(snapshot);
        var saved = snapshot.snake();
        if (saved.length() < 2 || (long) saved.length() != 2L + snapshot.coinsCollected()) {
            throw new IllegalArgumentException("Invalid saved snake length");
        }
        var config = snapshot.configuration();
        Snake snake = new Snake(config.width(), config.height(), config.noBorder(), obstacle);
        snake.head = saved.head();
        snake.body.clear();
        snake.body.addAll(saved.body().subList(1, saved.length()).reversed());
        Direction facing = saved.keyPressed() ? saved.lastDirection() : saved.direction();
        if (config.width() > 2 && config.height() > 2
                && directionBetween(saved.body().get(1), saved.head(), config.width(), config.height()) != facing) {
            throw new IllegalArgumentException("Saved snake direction does not match its head");
        }
        snake.headRotation = facing.getRotation();
        snake.ignoreBorders(snapshot.isBorderWrappingEnabled());
        return snake;
    }

    /**
     * Determines the movement direction between two
     * adjacent grid positions.
     *
     * <p>Wrapped adjacency is supported so that segments
     * crossing a board boundary can be reconstructed
     * correctly during saved-game restoration.</p>
     *
     * <p>If more than one direction matches on a small
     * board, the first matching enum value is returned.</p>
     *
     * @param from the starting grid position
     * @param to the destination grid position
     * @param width the board width used for horizontal wrapping
     * @param height the board height used for vertical wrapping
     * @return the direction connecting the two positions
     * @throws IllegalArgumentException if the positions
     *         cannot be connected by one cardinal movement
     * @throws ArithmeticException if either wrapping dimension
     *         is zero
     */
    public static Direction directionBetween(GridPoint from, GridPoint to, int width, int height) {
        for (Direction direction : Direction.values()) {
            if (Math.floorMod(from.x() + direction.getDx(), width) == to.x()
                    && Math.floorMod(from.y() + direction.getDy(), height) == to.y()) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Disconnected snake segments");
    }

    /**
     * Attempts to move the snake one cell in the
     * specified direction without collecting a coin.
     *
     * <p>This overload delegates to the standard movement
     * implementation with no coin position.</p>
     *
     * @param direction the requested movement direction
     */
    public void move(Direction direction) {

        move(direction, null);
    }

    /**
     * Attempts to move the snake one cell, allowing
     * growth when the destination contains a coin.
     *
     * <p>Collision protection is disabled for this
     * overload.</p>
     *
     * @param direction the requested movement direction
     * @param coinPosition the current coin position,
     *                     or null if no coin is considered
     * @return {@code true} if the movement collects a coin;
     *         otherwise {@code false}
     */
    public boolean move(
            Direction direction,
            GridPoint coinPosition) {

        // Preserve existing behaviour when
        // collision protection is not supplied.

        return move(
                direction,
                coinPosition,
                () -> false
        );
    }

    // =====================================================
    // F06 - Shield-aware atomic movement
    // =====================================================

    /**
     * Attempts to move the snake with optional
     * collision protection.
     *
     * <p>The proposed destination is validated before
     * any head or body positions are modified. If the
     * destination causes a collision, the protection
     * supplier is consulted to determine whether the
     * collision should be fatal.</p>
     *
     * <p>A protected collision leaves the snake alive
     * without changing its position. An unprotected
     * collision marks the snake as dead, also without
     * changing its position.</p>
     *
     * <p>When the snake collects a coin, its existing
     * tail is retained to increase its length by one.
     * Otherwise, the tail is removed before the
     * previous head is added to the body.</p>
     *
     * <p>A previously dead snake cannot be revived
     * through collision protection.</p>
     *
     * @param direction the requested movement direction
     * @param coinPosition the current coin position,
     *                     or null if no coin is considered
     * @param collisionProtection a supplier returning true
     *                            when a detected collision
     *                            can be absorbed
     * @return {@code true} if a coin is collected;
     *         otherwise {@code false}
     * @throws NullPointerException if the collision protection
     *         supplier is null
     */
    public boolean move(
            Direction direction,
            GridPoint coinPosition,
            BooleanSupplier collisionProtection) {

        Objects.requireNonNull(
                collisionProtection,
                "Collision protection must not be null"
        );

        // Shield must never revive an already dead snake.

        if (dead) {

            return false;
        }

        GridPoint nextHead =
                resolveDestination(
                        direction,
                        coinPosition
                );

        // F06 - Request protection only when
        // an actual fatal collision is detected.

        if (nextHead == null) {

            dead =
                    !collisionProtection.getAsBoolean();

            // Protected or unprotected collisions
            // must not modify head or body positions.

            return false;
        }

        boolean coinCollected =
                nextHead.equals(coinPosition);

        // B09 - Remove the tail only when
        // the snake is not growing.

        if (!coinCollected) {

            body.remove(0);
        }

        body.add(head);

        head = nextHead;

        headRotation =
                direction.getRotation();

        return coinCollected;
    }

    // =====================================================
    // F06 - Non-mutating movement validation
    // =====================================================

    /**
     * Determines whether the snake can move in the
     * specified direction without a collision.
     *
     * <p>This method does not modify the snake, consume
     * collision protection or collect a coin. It can
     * therefore be used to validate a proposed movement
     * before committing the movement operation.</p>
     *
     * @param direction the proposed movement direction
     * @param coinPosition the current coin position,
     *                     or null if no coin is considered
     * @return {@code true} if the snake is alive and
     *         the destination is valid
     */
    public boolean canMove(
            Direction direction,
            GridPoint coinPosition) {

        return !dead
                && resolveDestination(
                direction,
                coinPosition
        ) != null;
    }

    /**
     * Calculates and validates a proposed head position.
     *
     * <p>The destination is checked against board boundaries,
     * obstacle positions and the snake's own body. Boundary
     * wrapping is applied when enabled by the base game
     * configuration or a temporary power-up.</p>
     *
     * <p>Self-collision validation considers whether the
     * snake will grow during the movement, because its
     * existing tail remains occupied when a coin is
     * collected.</p>
     *
     * @param direction the proposed movement direction
     * @param coinPosition the current coin position,
     *                     or null if no coin is considered
     * @return the valid destination, or null if the
     *         proposed movement causes a collision
     */
    private GridPoint resolveDestination(
            Direction direction,
            GridPoint coinPosition) {

        GridPoint nextHead = head.translate(
                direction.getDx(),
                direction.getDy()
        );

        // R06 - Delegate boundary handling to Board.

        if (board.isOutside(nextHead)) {

            if (!ignoreBorders && !noBorder) {

                return null;
            }

            nextHead = board.wrap(nextHead);
        }

        // R06 - Delegate obstacle collision checking.

        if (CollisionChecker.hitsObstacle(
                nextHead,
                obstacle.getObstacles())) {

            return null;
        }

        boolean coinCollected =
                nextHead.equals(coinPosition);

        // R06 - Delegate self-collision checking.

        if (CollisionChecker.hitsSelf(
                nextHead,
                body,
                coinCollected)) {

            return null;
        }

        return nextHead;
    }

    // =====================================================
    // Coin detection
    // =====================================================

    /**
     * Determines whether the snake's head currently
     * occupies the position of the specified coin.
     *
     * <p>This query does not modify the snake or coin.</p>
     *
     * @param coin the coin to check
     * @return {@code true} if the head overlaps the coin
     * @throws NullPointerException if the coin is null
     */
    public boolean ateCoin(Coin coin) {

        return ateCoinAt(
                coin.getPos()
        );
    }

    // Preserve the existing regression-test interface.

    /**
     * Determines whether the snake's head occupies
     * the specified coin position.
     *
     * <p>This package-private query supports model-level
     * regression testing without requiring a complete
     * coin instance.</p>
     *
     * @param coinPosition the position to check
     * @return {@code true} if the position equals the head
     */
    boolean ateCoinAt(GridPoint coinPosition) {

        return head.equals(coinPosition);
    }

    // =====================================================
    // Collision queries
    // =====================================================

    /**
     * Determines whether the current head overlaps
     * any existing body segment.
     *
     * @return {@code true} if the head overlaps the body
     */
    public boolean hitSelf() {

        return CollisionChecker.hitsSelf(
                head,
                body,
                true
        );
    }

    // =====================================================
    // Rendering information
    // =====================================================

    /**
     * Returns the graphical orientation of a body segment.
     *
     * <p>For index zero, the method returns the default
     * orientation. Other body segments are compared with
     * their preceding segment to determine whether they
     * should be rendered horizontally or vertically.</p>
     *
     * @param index the index of the body segment in
     *              tail-to-head order
     * @return a rotation of zero or 270 degrees
     * @throws IndexOutOfBoundsException if a non-zero
     *         index is outside the body list
     */
    public int getBodyDir(int index) {

        if (index == 0) {

            return 0;
        }

        GridPoint currentSegment =
                body.get(index);

        GridPoint previousSegment =
                body.get(index - 1);

        return currentSegment.y()
                == previousSegment.y()
                ? 270
                : 0;
    }

    // R17 - Preserve defensive copying.

    /**
     * Returns a defensive copy of the snake's body.
     *
     * <p>The returned collection excludes the head and
     * contains segments in tail-to-head order. Modifying
     * the returned list does not modify the snake's
     * internal body collection.</p>
     *
     * @return a mutable copy of the body positions
     */
    public ArrayList<GridPoint> getBody() {

        return new ArrayList<>(body);
    }

    /**
     * Returns the current head position.
     *
     * @return the immutable grid coordinate of the head
     */
    public GridPoint getHead() {

        return head;
    }

    /**
     * Determines whether the snake has suffered
     * a fatal collision.
     *
     * @return {@code true} if the snake is dead
     */
    public boolean getDead() {

        return dead;
    }

    /**
     * Enables or disables temporary border wrapping.
     *
     * <p>Disabling temporary wrapping does not override
     * border wrapping already enabled by the base
     * game configuration.</p>
     *
     * @param enabled whether temporary border wrapping
     *                should be enabled
     */
    public void ignoreBorders(boolean enabled) {

        this.ignoreBorders = enabled;
    }

    /**
     * Returns the current graphical rotation
     * of the snake's head.
     *
     * @return the head rotation in degrees
     */
    public int getSnakeDir() {

        return headRotation;
    }
}