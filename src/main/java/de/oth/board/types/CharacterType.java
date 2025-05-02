package de.oth.board.types;

/**
 * Represents the type of character on a game board.
 * This enum is used to define the different characters that can
 * appear on the board and their corresponding field types.
 */
public enum CharacterType {

    EMPTY( '0', 0),
    WALL('-', 0),
    INVERSION( 'i', 0),
    CHOICE( 'c', 1),
    EXPANSION('x', 0),
    BONUS( 'b', 20),
    PLAYER('d', 0);

    private char symbol;

    // WIRD AKTUELL NOCH IM CLIENT GESETZT UND FÜR CHOICE BEIM PROCESSOR VERWENDET: TODO: LANGFRISTIG UMSTELLEN
    private int serverByte;

    CharacterType(char symbol, int serverByte) {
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
