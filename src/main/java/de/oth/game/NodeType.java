package de.oth.game;

/**
 * Enum representing the type of a node in the game tree.
 * This is used to classify the evaluation results stored in the transposition table.
 */
public enum NodeType {
    /**
     * Represents an exact evaluation of a node.
     * The value stored is the precise score for this node.
     */
    EXACT,

    /**
     * Represents a lower bound evaluation of a node.
     * The value stored is the minimum possible score for this node.
     */
    LOWER_BOUND,

    /**
     * Represents an upper bound evaluation of a node.
     * The value stored is the maximum possible score for this node.
     */
    UPPER_BOUND
}
