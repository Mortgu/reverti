package de.oth.board.types;

/**
 * Represents the type of field on a game board.
 * This enum is used to distinguish between empty and occupied fields.
 */
public enum FieldState {
    /**
     * Represents an empty field on the board.
     */
    FREE,

    /**
     * Represents an occupied field on the board.
     */
    BLOCKED;
}
