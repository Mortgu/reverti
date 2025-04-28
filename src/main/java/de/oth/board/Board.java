package de.oth.board;

public class Board {

    private final int width, height;
    private final BoardField[][] map;

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
        this.map = new BoardField[height][width];

        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                this.map[row][column] = new BoardField(row, column);
            }
        }
    }

    public Board(Board board) {
        this.width = board.getWidth();
        this.height = board.getHeight();

        // Deep copy of map
        this.map = new BoardField[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                this.map[row][column] = board.get(row, column);
            }
        }
    }

    public void print() {
        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                System.out.print(map[row][column].getCharacter() + " ");
            }
            System.out.println(" ");
        }
    }

    public void add(BoardField boardField) {
        map[boardField.getRow()][boardField.getColumn()] = boardField;
    }

    public void add(int row, int column, BoardField boardField) {
        map[row][column] = boardField;
    }

    public BoardField get(int row, int column) {
        if (!inBounds(row, column)) return null;
        return map[row][column];
    }

    public boolean inBounds(int row, int column) {
        return column >= 0 && column < width && row >= 0 && row < height;
    }

    public BoardField[][] getMap() {
        return map;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
