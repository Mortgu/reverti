package de.oth.board;

import java.util.HashMap;

public class BoardField {

    private final int row, column;
    private char character;
    private CharacterType characterType;

    /* Empty decides if a field is playable, meaning that a player can place on it  */
    private boolean empty = true;
    private int transitioned = -1;

    // Pointer to neighbour fields!
    private final HashMap<Integer, BoardField> neighbours;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;
        this.character = character;

        this.characterType = CharacterType.getType(character);
        this.neighbours = new HashMap<>();

        // Set empty to true if it is a placeable, free field type
        setEmpty(this.characterType.isFieldState(FieldState.FREE));
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ')';
    }

    public BoardField(int row, int column) {
        this(row, column, '0');
    }

    public void setNeighbour(int direction, BoardField boardField) {
        this.neighbours.put(direction, boardField);
    }

    public HashMap<Integer, BoardField> getNeighbours() {
        return neighbours;
    }

    public BoardField getNeighbour(int direction) {
        return getNeighbours().getOrDefault(direction, null);
    }

    public boolean isEmpty() {
        return empty;
    }

    public void setEmpty(boolean empty) {
        this.empty = empty;
    }

    public void setCharacter(char character) {
        this.character = character;
        this.setCharacterType(CharacterType.getType(character));
        setEmpty(this.characterType.isFieldState(FieldState.FREE));
    }

    public void setCharacterType(CharacterType characterType) {
        this.characterType = characterType;
    }

    public CharacterType getCharacterType() {
        return characterType;
    }

    public boolean isCharacterType(CharacterType characterType) {
        return this.characterType == characterType;
    }

    public char getCharacter() {
        return character;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getTransitioned() {
        return transitioned;
    }

    public void setTransitioned(int transitioned) {
        this.transitioned = transitioned;
    }
}
