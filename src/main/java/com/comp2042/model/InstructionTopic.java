package com.comp2042.model;

/**
 * Defines the categories used to organise game instructions.
 *
 * <p>Instruction topics allow instructional content to
 * be grouped independently of the graphical components
 * responsible for displaying it.</p>
 *
 * @see GameInstructions
 */
public enum InstructionTopic {

    /**
     * Keyboard controls and player input instructions.
     */
    CONTROLS,

    /**
     * Explanations of the available game modes
     * and their objectives.
     */
    GAME_MODES,

    /**
     * Information about coin types, scores
     * and power-up effects.
     */
    POWER_UPS,

    /**
     * General gameplay rules, movement restrictions
     * and collision behaviour.
     */
    RULES
}