package de.oth.board;

import de.oth.Main;

import java.util.Objects;

public class Stone {
    
    private final int row, column;
    private char character;
    private Field type;

    private final Board board;
    private boolean needOverwriteStone;

    public Stone(int row, int column, Board board) {
        this.row = row;
        this.column = column;
        this.board = board;

        this.character = board.getCharacterAt(row, column);
        this.type = Field.getType(character);
    }

    public Stone(int row, int column) {
        this.row = row;
        this.column = column;
        this.board = null;
    }

    public Stone(int row, int column, boolean needOverwriteStone) {
        this.row = row;
        this.column = column;
        this.board = null;
        this.needOverwriteStone = needOverwriteStone;
    }

    public boolean inBounds() {
        return board.inBounds(row, column);
    }

    public boolean settable() {
        return type == Field.EMPTY || type == Field.BONUS || type == Field.INVERSION || type == Field.CHOICE;
    }

    public boolean isEmpty() {
        return character == '0' || type == Field.EMPTY;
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

    public void setCharacter(char character) {
        this.character = character;
        this.type = Field.getType(character);
    }

    public Field getType() {
        return type;
    }

    public void setType(Field type) {
        this.type = type;
    }

    public Board getBoard() {
        return board;
    }

    public boolean isNeedOverwriteStone() {
        return needOverwriteStone;
    }

    public void setNeedOverwriteStone(boolean needOverwriteStone) {
        this.needOverwriteStone = needOverwriteStone;
    }
}
