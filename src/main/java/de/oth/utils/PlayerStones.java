package de.oth.utils;

public class PlayerStones {

    private final int row, col;

    public PlayerStones(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}
