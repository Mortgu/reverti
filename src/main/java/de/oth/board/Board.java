package de.oth.board;

import de.oth.Main;

import java.util.HashMap;
import java.util.HashSet;

/**
 * Represents a game board consisting of fields, players, and game-related properties.
 */
public class Board {

    private final int width, height;
    private final BoardField[][] map;

    private int playerCount, overrideStoneCount;
    private int bombCount, bombStrength;

    private HashMap<Integer, HashSet<BoardField>> playerPositions;
    private HashMap<Integer, Integer> playerOverrides;
    private HashMap<Integer, Boolean> playerDisqualified;
    //private HashMap<Player, HashSet<BoardField>> playerPositions;

    /**
     * Creates a new board with the specified width and height.
     * Initializes all fields as empty.
     *
     * @param width  The width of the board.
     * @param height The height of the board.
     */
    public Board(int width, int height) {
        this.playerPositions = new HashMap<>();
        this.playerOverrides = new HashMap<>();
        this.playerDisqualified = new HashMap<>();

        this.width = width;
        this.height = height;
        this.map = new BoardField[height][width];

        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                this.map[row][column] = new BoardField(row, column);
            }
        }
    }

    /**
     * Creates a deep copy of the given board.
     *
     * @param board The board to copy.
     */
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

    /*public int getPlayerById(int id) {
        for (Player p : playerPositions.keySet()) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }*

    /**
     * Adds a player's position to the board.
     *
     * @param player    The player identifier.
     * @param position  The position to add.
     */
    public void addPlayerPosition(int player, BoardField position) {
        this.playerPositions.computeIfAbsent(player, k -> new HashSet<>())
                .add(position);
    }

    /**
     * Removes a player's position from the board.
     *
     * @param player    The player identifier.
     * @param position  The position to remove.
     */
    public void removePlayerPosition(int player, BoardField position) {
        this.getPlayerPositions().get(player).remove(position);
    }

    /**
     * Gets all positions occupied by a specific player.
     *
     * @param player The player identifier.
     * @return A set of positions occupied by the player.
     */
    public HashSet<BoardField> getPositionsOf(int player) {
        if (!getPlayerPositions().containsKey(player))
            return new HashSet<>();
        return getPlayerPositions().get(player);
    }

    /**
     * Prints the board to the console, including player positions and field states.
     */
    public void print() {
        // Print column numbers
        System.out.println();
        System.out.print("   ");
        for (int column = 0; column < map[0].length; column++) {
            System.out.printf("%1d ", column);
        }
        System.out.println();

        for (int row = 0; row < map.length; row++) {
            // Print row number
            System.out.printf("%2d  ", (row));
            for (int column = 0; column < map[0].length; column++) {
                char character = map[row][column].getCharacter();
                if (character == '1')
                    System.out.printf(TerminalColors.ANSI_RED + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '2')
                    System.out.printf(TerminalColors.ANSI_BLUE + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '3')
                    System.out.printf(TerminalColors.ANSI_GREEN + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '4')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '5')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '6')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '7')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%1c " + TerminalColors.ANSI_RESET, character);
                else if (character == '8')
                    System.out.printf(TerminalColors.ANSI_PURPLE + "%1c " + TerminalColors.ANSI_RESET, character);
                else System.out.printf("%1c ", character);
            }
            System.out.println();
        }
    }

    /**
     * Adds a field to the board.
     *
     * @param boardField The field to add.
     */
    public void add(BoardField boardField) {
        map[boardField.getRow()][boardField.getColumn()] = boardField;
    }

    /**
     * Adds a field to the board at the specified position.
     *
     * @param row        The row of the field.
     * @param column     The column of the field.
     * @param boardField The field to add.
     */
    public void add(int row, int column, BoardField boardField) {
        map[row][column] = boardField;
    }

    /**
     * Gets the field at the specified position.
     *
     * @param row    The row of the field.
     * @param column The column of the field.
     * @return The field at the specified position, or null if out of bounds.
     */
    public BoardField get(int row, int column) {
        if (!inBounds(row, column)) return null;
        return map[row][column];
    }

    /**
     * Gets the field corresponding to the given field's position.
     *
     * @param field The field to retrieve.
     * @return The field at the same position.
     */
    public BoardField get(BoardField field) {
        return get(field.getRow(), field.getColumn());
    }

    /**
     * Updates the board with the given field's state.
     *
     * @param field The field to update.
     */
    public void set(BoardField field) {
        // ??? Nicht die übergebene reference setzen, sondern bestehendes feld aktualisieren
        map[field.getRow()][field.getColumn()].setCharacter(field.getCharacter());
    }

    /**
     * Checks if the specified position is within the board's bounds.
     *
     * @param row    The row to check.
     * @param column The column to check.
     * @return True if the position is within bounds, false otherwise.
     */
    public boolean inBounds(int row, int column) {
        return column >= 0 && column < width && row >= 0 && row < height;
    }

    /**
     * Gets the player positions on the board.
     *
     * @return A map of player positions.
     */
    public HashMap<Integer, HashSet<BoardField>> getPlayerPositions() {
        return playerPositions;
    }

    /**
     * Sets the player positions on the board.
     *
     * @param playerPositions A map of player positions.
     */
    public void setPlayerPositions(HashMap<Integer, HashSet<BoardField>> playerPositions) {
        this.playerPositions = playerPositions;
    }

    /**
     * Gets the board's map of fields.
     *
     * @return A 2D array of board fields.
     */
    public BoardField[][] getMap() {
        return map;
    }

    /**
     * Gets the width of the board.
     *
     * @return The width of the board.
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the board.
     *
     * @return The height of the board.
     */
    public int getHeight() {
        return height;
    }

    /**
     * Checks if there are override stones available.
     *
     * @return True if override stones are available, false otherwise.
     */
    public boolean hasOverrideStones() {
        return overrideStoneCount > 0;
    }

    /**
     * Decreases the override stone count by 1.
     */
    public void decreaseOverrideStoneCount() {
        //System.out.println("ÜBERSCHREIBSTEINE REDUZIERT VON " + overrideStoneCount + " UM 1 WENIGER!!!");
        overrideStoneCount--;
    }

    /**
     * Increases the override stone count by 1.
     */
    public void increaseOverrideStoneCount() {
        System.out.println("Increased override stones: +1");
        overrideStoneCount++;
    }

    /**
     * Gets the number of override stones.
     *
     * @return The number of override stones.
     */
    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    /**
     * Sets the number of override stones.
     *
     * @param overrideStoneCount The number of override stones.
     */
    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }

    /**
     * Gets the number of players on the board.
     *
     * @return The number of players.
     */
    public int getPlayerCount() {
        return playerCount;
    }

    /**
     * Sets the number of players on the board.
     *
     * @param playerCount The number of players.
     */
    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    /**
     * Gets the number of bombs available.
     *
     * @return The number of bombs.
     */
    public int getBombCount() {
        return bombCount;
    }

    /**
     * Sets the number of bombs available.
     *
     * @param bombCount The number of bombs.
     */
    public void setBombCount(int bombCount) {
        this.bombCount = bombCount;
    }

    /**
     * Increases the bomb count by 1.
     */
    public void increaseBombCount() {
        bombCount++;
    }

    /**
     * Gets the strength of bombs.
     *
     * @return The strength of bombs.
     */
    public int getBombStrength() {
        return bombStrength;
    }

    /**
     * Sets the strength of bombs.
     *
     * @param bombStrength The strength of bombs.
     */
    public void setBombStrength(int bombStrength) {
        this.bombStrength = bombStrength;
    }

    public HashMap<Integer, Integer> getPlayerOverrides() {
        return playerOverrides;
    }

    public void setPlayerOverrides(HashMap<Integer, Integer> playerOverrides) {
        this.playerOverrides = playerOverrides;
    }

    public HashMap<Integer, Boolean> getPlayerDisqualified() {
        return playerDisqualified;
    }

    public void setPlayerDisqualified(HashMap<Integer, Boolean> playerDisqualified) {
        this.playerDisqualified = playerDisqualified;
    }
}
