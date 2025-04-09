package de.oth.board;

public class Stone {
    
    private final int row, column;
    private final char character;

    public Stone(int row, int column) {
        this.row = row;
        this.column = column;
        this.character = ' ';
    }

    public Stone(int row, int column, char character) {
        this.row = row;
        this.column = column;
        this.character = character;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Stone stone = (Stone) obj;
        return column == stone.column && row == stone.row;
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
}
