package de.oth.board;

import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldType;
import de.oth.game.ZobristHasher;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.game.community.CommunityMove;
import de.oth.utils.BoardUtilities;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.logging.Logger;

import static de.oth.utils.BoardUtilities.invertDirection;
import static java.lang.Integer.parseInt;

/**
 * Represents a game board consisting of fields, players, and game-related
 * properties.
 */
public class Board {

    private final Logger logger = Logger.getLogger(Board.class.getName());

    private BoardField[][] map;

    private int width, height;
    private int playerCount, bombStrength;

    private HashMap<Integer, Player> players;

    private int playerPlayingAsId;
    private static ZobristHasher hasher;

    private boolean boardIsFull = false;

    public Board(String mapString) {
        try (StringReader stringReader = new StringReader(mapString);
             BufferedReader bufferedReader = new BufferedReader(stringReader)) {

            this.playerCount = parseInt(bufferedReader.readLine().trim());
            int initOverrideStoneCount = parseInt(bufferedReader.readLine().trim());

            String[] bomb = bufferedReader.readLine().trim().split(" ");
            int initBombCount = parseInt(bomb[0]);
            this.bombStrength = parseInt(bomb[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.height = parseInt(dimensions[0]);
            this.width = parseInt(dimensions[1]);

            this.players = new HashMap<>();

            for (int playerId = 1; playerId <= playerCount; playerId++) {
                Player player = new Player(playerId);

                player.setOverrideStoneCount(initOverrideStoneCount);
                player.setBombStoneCount(initBombCount);
                // Bomb strength ist eigentlich für alle Spieler gleich.
                player.setBombStrength(bombStrength);

                players.put(playerId, player);
            }

            players.put(9, new Player(9));

            this.map = new BoardField[height][width];

            for (int row = 0; row < map.length; row++) {
                for (int column = 0; column < map[0].length; column++) {
                    this.map[row][column] = new BoardField(row, column);
                }
            }

            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split("\\s+");

                for (int column = 0; column < width; column++) {
                    char currentCharacter = line[column].charAt(0);
                    BoardField currentField = get(row, column);
                    // Update character because it is set to '0' at first, setCharacter also updates the type of BoardField
                    currentField.setCharacter(currentCharacter);

                    /* Store player positions */
                    if (Character.isDigit(currentCharacter) && Character.getNumericValue(currentCharacter) > 0) {
                        int playerId = Character.getNumericValue(currentCharacter);

                        //currentField.getFieldType().setMessageContent((char) ('0' + playerId));
                        FieldType.getFieldType(currentCharacter).setTrigger((char) ('0' + playerId));

                        getPlayer(playerId).addPosition(currentField);
                    }

                    // Store positions of expansion stones in player HashMap as the 9th player!
                    if (currentField.isFieldType(FieldType.EXPANSION)) {
                        getPlayer(9).addPosition(currentField);
                    }

                    // Linking every field to every next field!
                    for (int direction = 0; direction < 8; direction++) {
                        int[] deltaDirection = BoardUtilities.directionToDelta(direction);
                        int next_row = row + deltaDirection[0], next_column = column + deltaDirection[1];

                        if (inBounds(next_row, next_column)) {
                            currentField.getInput()[direction] = direction;
                        }

                        // Macht das Sin?
                        if (inBounds(next_row, next_column) && (!get(next_row, next_column).isFieldType(FieldType.WALL) || get(next_row, next_column).isFieldType(FieldType.WALL))) {
                            currentField.setNeighbour(direction, get(next_row, next_column));
                        }

                        currentField.getNeighbours2()[direction] = get(next_row, next_column);
                    }
                }
            }

            /* Parse and store transitions */
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transition = line.trim().split("\\s+<->\\s+");

                if (transition.length <= 1) continue;

                String[] left = transition[0].trim().split("\\s+");
                String[] right = transition[1].trim().split("\\s+");

                int src_column = parseInt(left[0]), src_row = parseInt(left[1]), src_output = parseInt(left[2]);
                int dest_column = parseInt(right[0]), dest_row = parseInt(right[1]), dest_output = parseInt(right[2]);

                BoardField srcField = get(src_row, src_column);
                BoardField destField = get(dest_row, dest_column);

                DirectionPair srcDirectionPair = new DirectionPair(src_output, invertDirection(dest_output));
                DirectionPair destDirectionPair = new DirectionPair(dest_output, invertDirection(src_output));

                /* ALT */
                srcField.setNeighbour(srcDirectionPair, destField);
                destField.setNeighbour(destDirectionPair, srcField);

                /* NEU */
                srcField.getNeighbours2()[src_output] = destField;
                destField.getNeighbours2()[dest_output] = srcField;

                destField.getInput()[dest_output] = BoardUtilities.invertDirection(src_output);
                srcField.getInput()[src_output] = BoardUtilities.invertDirection(dest_output);
            }

            hasher = new ZobristHasher(width, height);
        } catch (IOException exception) {
            System.err.println("[BoardHandler] Failed to read mapString and initialize board!");
            System.out.println(exception.getMessage());
            System.exit(1);
        }
    }

    /**
     * Creates a deep copy of the given other.
     *
     * @param other The other to copy.
     */
    public Board(Board other) {
        this.width = other.getWidth();
        this.height = other.getHeight();

        // Deep copy of map
        this.map = new BoardField[height][width];
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                this.map[row][column] = new BoardField(other.get(row, column));
            }
        }

        this.bombStrength = other.getBombStrength();
        this.playerCount = other.getPlayerCount();

        this.playerPlayingAsId = other.getPlayerPlayingAsId();

        this.players = new HashMap<>();

        for (Map.Entry<Integer, Player> entry : other.getPlayers().entrySet()) {
            this.players.put(entry.getKey(), new Player(entry.getValue()));
        }
    }

    /**
     * Adds a player's position to the board.
     *
     * @param player   The player identifier.
     * @param position The position to add.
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
        String output = "\n";
        for (int row = 0; row < map.length; row++) {
            for (int column = 0; column < map[0].length; column++) {
                char character = map[row][column].getCharacter();
                output += character + " ";
            }
            output += "\n";
        }
        logger.info(output);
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
        if (!inBounds(row, column))
            return null;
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
        // ??? Nicht die übergebene reference setzen, sondern bestehendes feld
        // aktualisieren
        map[field.getRow()][field.getColumn()].setCharacter(field.getCharacter());
    }

    /*
     * public void set(BoardField field) {
     * map[field.getRow()][field.getColumn()] = field;
     * }
     */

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
        int checked = 0;
        int nextId = (player.getId() % getPlayerCount()) + 1;
        Player nextPlayer = getPlayer(nextId);

        while (nextPlayer.isDisqualified()) {
            checked++;
            if (checked >= getPlayerCount()) {
                return null;
            }
            nextId = (nextPlayer.getId() % getPlayerCount()) + 1;
            nextPlayer = getPlayer(nextId);
        }

        return nextPlayer;
    }

    public HashMap<Integer, Player> getPlayers() {
        return players;
    }

    /**
     * Not a deep copy
     *
     * @param players
     */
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
     * Gets the strength of bombs.
     *
     * @return The strength of bombs.
     */
    public int getBombStrength() {
        return bombStrength;
    }


    /**
     * Checks if a transition exists for the given row, column, and direction.
     *
     * @param row       The row of the field.
     * @param column    The column of the field.
     * @param direction The direction to check for a transition.
     * @return True if a transition exists, false otherwise.
     */
    public boolean hasTransition(int row, int column, int direction) {
        BoardField field = get(row, column);
        return hasTransition(field, direction);
    }

    public boolean hasTransition(BoardField field, int direction) {
        BoardField neighbour = field.getNeighbour(direction);

        if (neighbour == null) return false;

        if (Math.abs(field.getRow() - neighbour.getRow()) > 1)
            return true;

        if (Math.abs(field.getColumn() - neighbour.getColumn()) > 1)
            return true;

        DirectionPair directionPair = field.getDirectionPair(direction, neighbour);
        if (directionPair == null) return false;

        return directionPair.getInDir() != directionPair.getOutDir();
    }

    public long getZobristHash() {
        return hasher.hash(this);
    }

    public int getPlayerPlayingAsId() {
        return playerPlayingAsId;
    }

    public Player getPlayerPlayingAs() {
        return players.get(getPlayerPlayingAsId());
    }

    public void setPlayerPlayingAsId(int playerPlayingAsId) {
        this.playerPlayingAsId = playerPlayingAsId;
    }

    public boolean isBoardFull() {
        return boardIsFull;
    }

    public void setBoardIsFull(boolean boardIsFull) {
        this.boardIsFull = boardIsFull;
    }
}
