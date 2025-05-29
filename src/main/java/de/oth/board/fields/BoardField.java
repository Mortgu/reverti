package de.oth.board.fields;

import de.oth.board.NeighbourMap;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;

import java.util.HashMap;
import java.util.Map;

public class BoardField {

    private final int row, column;

    private char character;
    private FieldType fieldType;

    // -1 if field is not owned
    private int ownerId;

    private final NeighbourMap<BoardField> neighbours;

    public BoardField(int row, int column, char character) {
        this.row = row;
        this.column = column;

        setCharacter(character);

        this.neighbours = new NeighbourMap<>();
    }

    /* COPY CONSTRUCTOR */
    public BoardField(BoardField other) {
        this.row = other.row;
        this.column = other.column;
        this.character = other.character;

        this.fieldType = other.fieldType;
        this.ownerId = other.ownerId;

        this.neighbours = other.neighbours;
    }

    public boolean isEnemyOf(int playerId) {
        return ownerId != playerId;
    }

    public boolean isEnemyOf(Player player) {
        return isEnemyOf(player.getId());
    }

    public boolean isOwned() {
        return ownerId != -1;
    }

    public boolean isOwnedBy(int playerId) {
        return ownerId == playerId;
    }

    public void setCharacter(char character) {
        this.character = character;

        this.fieldType = FieldType.getFieldType(character);
        this.ownerId = Character.isDigit(character) && Character.getNumericValue(character) > 0 ?
                Character.getNumericValue(character) : -1;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public void setNeighbour(int direction, BoardField field) {
        DirectionPair directionPair = new DirectionPair(direction, direction);
        setNeighbour(directionPair, field);
    }

    public void setNeighbour(DirectionPair directionPair, BoardField field) {
        this.neighbours.put(directionPair, field);
    }

    public BoardField getNeighbour(int outDirection) {
        for (Map.Entry<DirectionPair, BoardField> entry : neighbours.entrySet()) {
            if (entry.getKey().getOutDir() == outDirection) {
                return entry.getValue();
            }
        }
        return null;
    }

    public HashMap<DirectionPair, BoardField> getNeighbours() {
        return neighbours;
    }

    public DirectionPair getDirectionPair(int outDirection, BoardField neighbour) {
        for (Map.Entry<DirectionPair, BoardField> entry : this.getNeighbours().entrySet()) {
            if (entry.getValue().equals(neighbour) && entry.getKey().getOutDir() == outDirection) {
                return entry.getKey();
            }
        }
        return null;
    }

    @Override
    public int hashCode() {
        return 31 * row + column;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BoardField field = (BoardField) obj;
        return column == field.column && row == field.row;
    }

    @Override
    public String toString() {
        return "(" + column + ", " + row + ')';
    }
}
