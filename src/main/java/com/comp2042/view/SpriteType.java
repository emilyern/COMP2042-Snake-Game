package com.comp2042.view;

/**
 * Identifies the graphical sprites used to render the snake.
 *
 * <p>Each sprite type represents a different part of the
 * snake and can be combined with a rotation to represent
 * its orientation on the gameplay board.</p>
 *
 * @see SpriteCache
 * @see BoardRenderer
 */
public enum SpriteType {

    /** Sprite representing the snake's head. */
    HEAD,

    /** Sprite representing a straight body segment. */
    BODY,

    /** Sprite representing a corner body segment. */
    TURN,

    /** Sprite representing the snake's tail. */
    TAIL
}