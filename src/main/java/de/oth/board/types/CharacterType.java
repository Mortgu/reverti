package de.oth.board.types;

/**
 * Represents the type of character on a game board.
 * This enum is used to define the different characters that can
 * appear on the board and their corresponding field types.
 */
public enum CharacterType {
    EMPTY(FieldState.FREE, '0', 0),
    WALL(FieldState.BLOCKED, '-', 0),
    INVERSION(FieldState.FREE, 'i', 0),
    CHOICE(FieldState.FREE, 'c', 1),
    EXPANSION(FieldState.BLOCKED, 'x', 0),
    BONUS(FieldState.FREE, 'b', 20),
    PLAYER(FieldState.BLOCKED, 'd', 0);

    private final FieldState fieldState;
    private char symbol;
    private int serverByte;

    CharacterType(FieldState fieldState, char symbol, int serverByte) {
        this.fieldState = fieldState;
        this.symbol = symbol;
        this.serverByte = serverByte;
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

    public int getServerByte() {
        return serverByte;
    }

    public void setServerByte(int serverByte) {
        this.serverByte = serverByte;
    }
}
