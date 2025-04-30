package de.oth.board;

import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;
import de.oth.board.utils.DirectionPair;
import de.oth.board.utils.NeighbourMap;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class BoardField {

    private final int row, column;
    private char character;
    private int score = 0;
    private CharacterType characterType;

    /* Empty decides if a field is playable, meaning that a player can place on it  */
    private boolean empty = true, reachable = false;

    // Pointer to neighbour fields!
    // key = {output_dir_1, output_dir_2}
    private final NeighbourMap neighbours;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;
        this.character = character;

        this.characterType = CharacterType.getType(character);
        this.neighbours = new NeighbourMap();

        // Set empty to true if it is a placeable, free field type
        setEmpty(this.characterType.isFieldState(FieldState.FREE));
    }

    public BoardField(BoardField other) {
        this.row = other.row;
        this.column = other.column;
        this.character = other.character;
        this.score = other.score;
        this.characterType = other.characterType;
        this.empty = other.empty;
        this.reachable = other.reachable;

        this.neighbours = new NeighbourMap(); // wichtig: KEINE Referenzübernahme
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ')';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BoardField field = (BoardField) obj;
        return column == field.column && row == field.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    public BoardField(int row, int column) {
        this(row, column, '0');
    }

    public void setNeighbour(int direction, BoardField boardField) {
        this.neighbours.put(new DirectionPair(direction, direction), boardField);
        boardField.setReachable(true);
    }

    public void setNeighbour(DirectionPair direction, BoardField boardField) {
        this.neighbours.put(direction, boardField);
        boardField.setReachable(true);
    }

    public boolean isAFieldOfAPlayer() {
        if (!Character.isDigit(character)) return false;
        if (Character.getNumericValue(character) > 8 || Character.getNumericValue(character) < 1)
            return false;
        if (isCharacterType(CharacterType.EXPANSION)) return true;
        return true;
    }

    public boolean isFieldOfPlayer(int player) {
        if (isCharacterType(CharacterType.EXPANSION)) return true;
        if (!isCharacterType(CharacterType.PLAYER) || !Character.isDigit(character))
            return false;
        int numericValue = Character.getNumericValue(character);
        return numericValue == player;
    }

    public boolean isEnemyOf(int player) {
        if (isCharacterType(CharacterType.EXPANSION)) return true;
        if (!isCharacterType(CharacterType.PLAYER) || !Character.isDigit(character))
            return false;
        int numericValue = Character.getNumericValue(character);
        return numericValue != player;
    }

    public HashMap<DirectionPair, BoardField> getNeighbours() {
        return neighbours;
    }

    public BoardField getNeighbour(int direction) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getKey().getOutDir() == direction) {
                return entry.getValue();
            }
        }
        return null;
    }

    public DirectionPair getDirectionPair(BoardField boardField) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getValue().equals(boardField)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public DirectionPair getDirectionPair() {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getValue().equals(this)) {
                return entry.getKey();
            }
        }
        return null;
    }


    public BoardField getNeighbour2(int direction) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getKey().getInDir() == direction) {
                return entry.getValue();
            }
        }
        return null;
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

    public boolean isReachable() {
        return reachable;
    }

    public void setReachable(boolean reachable) {
        this.reachable = reachable;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }
}
