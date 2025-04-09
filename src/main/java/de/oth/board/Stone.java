package de.oth.board;

import de.oth.Main;

import java.util.Objects;

public class Stone {
    
    private final int row, column;
    private char character;

    private boolean isExpansionStone = false;
    private Field type;

    public Stone(int row, int column, Board board) {
        this(row, column);
        this.type = Field.getType(Main.getBoard().getCharacterAt(row, column));
    }

    public Stone(int row, int column, char character) {
        this(row, column);
        this.character = character;
    }

    public Stone(int row, int column) {
        this.row = row;
        this.column = column;
        this.character = ' ';
        this.type = Field.EMPTY;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Stone stone = (Stone) obj;
        return column == stone.column && row == stone.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    @Override
    public String toString() {
        return "(" + column + "," + row + ")";
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public char getCharacter() {
        return character;
    }

    public boolean isExpansionStone() {
        return isExpansionStone;
    }

    public void setExpansionStone(boolean expansionStone) {
        isExpansionStone = expansionStone;
    }

    public Field getType() {
        return type;
    }

    public void setType(Field type) {
        this.type = type;
    }
}
