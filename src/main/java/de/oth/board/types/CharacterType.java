package de.oth.board.types;

/**
 * Represents the type of character on a game board.
 * This enum is used to define the different characters that can
 * appear on the board and their corresponding field types.
 */
public enum CharacterType {
    EMPTY(FieldState.FREE, '0'),
    WALL(FieldState.BLOCKED, '-'),
    INVERSION(FieldState.FREE, 'i'),
    CHOICE(FieldState.FREE, 'c'),
    EXPANSION(FieldState.BLOCKED, 'x'),
    BONUS(FieldState.FREE, 'b'),
    PLAYER(FieldState.BLOCKED, 'd');

    private final FieldState fieldState;
    private char symbol;

    CharacterType(FieldState fieldState, char symbol) {
        this.fieldState = fieldState;
        this.symbol = symbol;
    }

    public static CharacterType getType(char character) {
        if (Character.isDigit(character) && Character.getNumericValue(character) > 0)
            return PLAYER;

        for (CharacterType type : values())
            if (type.symbol == character) return type;

        return WALL;
    }

    public boolean isFieldState(FieldState fieldState) {
        return this.fieldState == fieldState;
    }

    public FieldState getFieldState() {
        return fieldState;
    }

    public void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}
