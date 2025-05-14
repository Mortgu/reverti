package de.oth.board;

import de.oth.Main;
import de.oth.utils.TerminalColors;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

/**
 * Represents a game board consisting of fields, players, and game-related properties.
 */
public class Board {

    private final int width, height;
    private final BoardField[][] map;

    private int playerCount;
    private int bombCount, bombStrength;

    private HashMap<Integer, Player> players;

    /**
     * Creates a new board with the specified width and height.
     * Initializes all fields as empty.
     *
     * @param width  The width of the board.
     * @param height The height of the board.
     */
    public Board(int width, int height) {
        this.players = new HashMap<>();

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
        this.players = new HashMap<>();

        for (Map.Entry<Integer, Player> player : board.getPlayers().entrySet()) {
            this.players.put(player.getKey(), new Player(player.getValue()));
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

        this.players = board.getPlayers();
        this.bombCount = board.getBombCount();
        this.bombStrength = board.getBombStrength();
        this.playerCount = board.getPlayerCount();
    }

    /**
     * Adds a player's position to the board.
     *
     * @param player    The player identifier.
     * @param position  The position to add.
     */
    public void addPlayerPosition(int player, BoardField position) {
        this.players.get(player).getPositions().add(position);
    }

    /**
     * Removes a player's position from the board.
     *
     * @param player   The player identifier.
     * @param position The position to remove.
     */
    public void removePlayerPosition(int player, BoardField position) {
        this.players.get(player).getPositions().remove(position);
    }

    /**
     * Gets all positions occupied by a specific player.
     *
     * @param player The player identifier.
     * @return A set of positions occupied by the player.
     */
    public HashSet<BoardField> getPositionsOf(int player) {
        return this.players.get(player).getPositions();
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

    /*public void set(BoardField field) {
        map[field.getRow()][field.getColumn()] = field;
    }*/

    public void set(int row, int column, BoardField field) {
        map[row][column] = field;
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

    public void addPlayer(Player player) {
        this.players.put(player.getId(), player);
    }

    public void addPlayer(int playerIdentifier) {
        addPlayer(new Player(playerIdentifier));
    }

    public Player getPlayer(int playerIdentifier) {
        return this.getPlayers().get(playerIdentifier);
    }

    public Player getNextNotDisqualified(Player player) {
        int nextId = (player.getId() % Main.getBoardManager().getBoard().getPlayerCount()) + 1;
        Player nextPlayer = Main.getBoardManager().getBoard().getPlayer(nextId);

        while (nextPlayer.isDisqualified()) {
            nextId = (nextPlayer.getId() % Main.getBoardManager().getBoard().getPlayerCount()) + 1;
            nextPlayer = Main.getBoardManager().getBoard().getPlayer(nextId);
        }

        return nextPlayer;
    }

    public HashMap<Integer, Player> getPlayers() {
        return players;
    }

    public void setPlayers(HashMap<Integer, Player> players) {
        this.players = players;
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
}
