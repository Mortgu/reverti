package de.oth.board;

import java.util.HashMap;
import java.util.HashSet;

public class Board {

    private final int width, height;
    private final BoardField[][] map;

    private int playerCount, overrideStoneCount;
    private int bombCount, bombStrength;

    private HashMap<Integer, HashSet<BoardField>> playerPositions;

    public Board(int width, int height) {
        this.playerPositions = new HashMap<>();

        this.width = width;
        this.height = height;
        this.map = new BoardField[height][width];

        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                this.map[row][column] = new BoardField(row, column);
            }
        }
    }

    /// DEEP COPY CONSTRUCTOR
    public Board(Board board) {
        this.playerPositions = new HashMap<>();
        for (var entry : board.getPlayerPositions().entrySet()) {
            HashSet<BoardField> newSet = new HashSet<>();
            for (BoardField field : entry.getValue()) {
                newSet.add(new BoardField(field)); // <-- tiefe Kopie!
            }
            this.playerPositions.put(entry.getKey(), newSet);
        }

        this.width = board.getWidth();
        this.height = board.getHeight();

        // Deep copy of map
        this.map = new BoardField[height][width];
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                this.map[row][column] = new BoardField(board.get(row, column));
            }
        }

        this.overrideStoneCount = board.getOverrideStoneCount();
        this.bombCount = board.getBombCount();
        this.bombStrength = board.getBombStrength();
        this.playerCount = board.getPlayerCount();
    }

    public void addPlayerPosition(int player, BoardField position) {
        this.playerPositions.computeIfAbsent(player, k -> new HashSet<>())
                .add(position);
    }

    public void removePlayerPosition(int player, BoardField position) {
        this.getPlayerPositions().get(player).remove(position);
    }

    public HashSet<BoardField> getPositionsOf(int player) {
        if (!getPlayerPositions().containsKey(player))
            return new HashSet<>();
        return getPlayerPositions().get(player);
    }

    public void print() {
        // Print column numbers
        System.out.print("   ");
        for (int column = 0; column < map[0].length; column++) {
            System.out.printf("%2d ", column);
        }
        System.out.println();

        for (int row = 0; row < map.length; row++) {
            // Print row number
            System.out.print((row) + "  ");
            for (int column = 0; column < map[0].length; column++) {
                char character = map[row][column].getCharacter();
                if (character == '1')
                    System.out.printf(TerminalColors.ANSI_RED + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '2')
                    System.out.printf(TerminalColors.ANSI_BLUE + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '3')
                    System.out.printf(TerminalColors.ANSI_GREEN + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '4')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '5')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '6')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '7')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%2c " + TerminalColors.ANSI_RESET, character);
                else if (character == '8')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%2c " + TerminalColors.ANSI_RESET, character);
                else System.out.printf("%2c ", character);
            }
            System.out.println();
        }
    }

    // Fügt ein Feld dem Board hinzu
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

    public BoardField get(BoardField field) {
        return get(field.getRow(), field.getColumn());
    }

    // Used to set a given copy of a field to the actual board!
    public void set(BoardField field) {
        // ??? Nicht die übergebene reference setzen, sondern bestehendes feld aktualisieren
        map[field.getRow()][field.getColumn()].setCharacter(field.getCharacter());
    }

    public boolean inBounds(int row, int column) {
        return column >= 0 && column < width && row >= 0 && row < height;
    }

    public HashMap<Integer, HashSet<BoardField>> getPlayerPositions() {
        return playerPositions;
    }

    public void setPlayerPositions(HashMap<Integer, HashSet<BoardField>> playerPositions) {
        this.playerPositions = playerPositions;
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

    public boolean hasOverrideStones() {
        return overrideStoneCount > 0;
    }

    // This functions decreases the overwriteStoneCount by 1
    public void decreaseOverrideStoneCount() {
        //System.out.println("ÜBERSCHREIBSTEINE REDUZIERT VON " + overrideStoneCount + " UM 1 WENIGER!!!");
        overrideStoneCount--;
    }

    // This functions increases the overwriteStoneCount by 1
    public void increaseOverrideStoneCount() {
        System.out.println("Increased override stones: +1");
        overrideStoneCount++;
    }

    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getBombCount() {
        return bombCount;
    }

    public void setBombCount(int bombCount) {
        this.bombCount = bombCount;
    }

    // This functions increases the bombCount by 1
    public void increaseBombCount() {
        bombCount++;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public void setBombStrength(int bombStrength) {
        this.bombStrength = bombStrength;
    }
}
