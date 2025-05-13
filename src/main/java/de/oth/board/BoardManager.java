package de.oth.board;

import de.oth.board.types.FieldProcessor;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.utils.BoardUtilities;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;

import static de.oth.utils.BoardUtilities.*;
import static java.lang.Integer.parseInt;

/**
 * The BoardManager class is responsible for managing the game board, including initialization,
 * and transitions. It provides utility methods for handling transitions
 * and accessing board-related data.
 */
public class BoardManager {

    private Player playerPlayingAs;

    private Board board;
    private HashMap<Integer, Integer> transitions;

    /**
     * Initializes the BoardManager with a map string received from the server and the player identifier.
     *
     * @param mapString       The string representation of the map.
     */
    public BoardManager(String mapString) {
        this.transitions = new HashMap<>();

        try (StringReader stringReader = new StringReader(mapString);
             BufferedReader bufferedReader = new BufferedReader(stringReader)) {

            int playerCount = parseInt(bufferedReader.readLine().trim());
            int initialOverrideStoneCount = parseInt(bufferedReader.readLine().trim());

            String[] bomb = bufferedReader.readLine().trim().split(" ");
            int bombCount = parseInt(bomb[0]);
            int bombStrength = parseInt(bomb[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            int height = parseInt(dimensions[0]);
            int width = parseInt(dimensions[1]);

            /* Read and store map in 2D char array */

            board = new Board(width, height);

            board.setPlayerCount(playerCount);
            board.setBombCount(bombCount);
            board.setBombStrength(bombStrength);

            // Anzahl der nötigen Spieler erstellen
            for (int playerId = 1; playerId <= playerCount; playerId++) {
                Player player = new Player(playerId);
                player.setOverrideStoneCount(initialOverrideStoneCount);
                player.setBombStoneCount(bombCount);
                player.setBombStrength(bombStrength);
                board.addPlayer(player);
            }

            board.addPlayer(9);

            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < width; column++) {
                    char currentCharacter = line[column].charAt(0);
                    BoardField currentField = board.get(row, column);
                    // Update character because it is set to '0' at first, setCharacter also updates the type of BoardField
                    currentField.setCharacter(currentCharacter);

                    /* Store player positions */
                    if (Character.isDigit(currentCharacter) && Character.getNumericValue(currentCharacter) > 0) {
                        int playerId = Character.getNumericValue(currentCharacter);

                        //currentField.getFieldProcessor().setMessageContent((char) ('0' + playerId));
                        FieldProcessor.getProcessor(currentCharacter).setTrigger((char) ('0' + playerId));

                        board.getPlayer(playerId).addPosition(currentField);
                    }

                    // Store positions of expansion stones in player HashMap as the 9th player!
                    if (currentField.isFieldProcessor(FieldProcessor.EXPANSION)) {
                        board.getPlayer(9).addPosition(currentField);
                    }

                    // Linking every field to every next field!
                    for (int direction = 0; direction < 8; direction++) {
                        int[] deltaDirection = BoardUtilities.directionToDelta(direction);
                        int next_row = row + deltaDirection[0], next_column = column + deltaDirection[1];

                        // Macht das Sin?
                        if (board.inBounds(next_row, next_column) && (!board.get(next_row, next_column).isFieldProcessor(FieldProcessor.WALL) ||
                                board.get(next_row, next_column).isFieldProcessor(FieldProcessor.WALL))) {
                            currentField.setNeighbour(direction, board.get(next_row, next_column));
                        }
                    }
                }
            }

            /* Parse and store transitions */
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transition = line.trim().split(" <-> ");

                String[] left = transition[0].trim().split(" ");
                String[] right = transition[1].trim().split(" ");

                int leftX = parseInt(left[0]), leftY = parseInt(left[1]), leftDir = parseInt(left[2]);
                int rightX = parseInt(right[0]), rightY = parseInt(right[1]), rightDir = parseInt(right[2]);

                int key = (leftX + leftY * width) * 10 + leftDir;
                int value = (rightX + rightY * width) * 10 + rightDir;

                transitions.put(key, value);
                transitions.put(value, key);
            }

            // Linking fields over transitions!
            for (int transition : transitions.keySet()) {
                int[] src = calculateTransitionCoordinates(transition);
                int[] dest = calculateTransitionCoordinates(transitions.get(transition));

                int src_row = src[0], src_column = src[1], src_output = src[2];
                int dest_row = dest[0], dest_column = dest[1], dest_input = invertDirection(dest[2]);

                BoardField srcField = board.get(src_row, src_column);
                BoardField destField = board.get(dest_row, dest_column);

                DirectionPair scrDirectionPair = new DirectionPair(src_output, dest_input);
                srcField.setNeighbour(scrDirectionPair, destField);

                DirectionPair destDirectionPair = new DirectionPair(dest_input, src_output);
                //destField.setNeighbour(destDirectionPair, srcField);
            }

            // TODO: MAP RATING??
        } catch (IOException exception) {
            // TODO: HANDLE EXCEPTIONS
            throw new Error(exception.getMessage());
        }
    }

    public BoardManager(String boardString, int playerIdentifier) {
        this(boardString);
        this.playerPlayingAs = board.getPlayer(playerIdentifier);
    }

    public BoardManager(Board board, int playerIdentifier) {
        this.board = board;
        this.playerPlayingAs = board.getPlayer(playerIdentifier);
    }

    /// DEEP COPY CONSTRUCTOR
    public BoardManager(BoardManager boardManager) {
        this.playerPlayingAs = new Player(boardManager.getPlayerPlayingAs());

        this.board = new Board(boardManager.getBoard());

        // Tiefe Kopie der Transitions
        this.transitions = new HashMap<>();
        this.transitions.putAll(boardManager.transitions);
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
        return transitions.containsKey(getTransitionKey(row, column, direction));
    }

    /**
     * Checks if a transition exists for the given row, column, and delta direction.
     *
     * @param row            The row of the field.
     * @param column         The column of the field.
     * @param deltaDirection The delta direction to check for a transition.
     * @return True if a transition exists, false otherwise.
     */
    public boolean hasTransition(int row, int column, int[] deltaDirection) {
        return hasTransition(row, column, deltaToDirection(deltaDirection));
    }

    /** @deprecated
     * Gets the destination of a transition for the given row, column, and direction.
     *
     * @param row       The row of the field.
     * @param column    The column of the field.
     * @param direction The direction of the transition.
     * @return An array containing the destination row, column, and inverted direction.
     */
    public int[] getTransitionDestination(int row, int column, int direction) {
        int[] dest = calculateTransitionCoordinates(getTransition(row, column, direction));
        return new int[]{dest[0], dest[1], invertDirection(dest[2])};
    }

    /** @deprecated
     * Gets the destination of a transition for the given row, column, and delta direction.
     *
     * @param row            The row of the field.
     * @param column         The column of the field.
     * @param deltaDirection The delta direction of the transition.
     * @return An array containing the destination row, column, and inverted direction.
     */
    public int[] getTransitionDestination(int row, int column, int[] deltaDirection) {
        return getTransitionDestination(row, column, deltaToDirection(deltaDirection));
    }

    /** @deprecated
     * Gets the transition value for the given row, column, and direction.
     *
     * @param row       The row of the field.
     * @param column    The column of the field.
     * @param direction The direction of the transition.
     * @return The transition value, or -1 if no transition exists.
     */
    private int getTransition(int row, int column, int direction) {
        if (!hasTransition(row, column, direction)) return -1;
        return this.transitions.get(getTransitionKey(row, column, direction));
    }

    /**
     * Gets the transition key for the given row, column, and direction.
     *
     * @param row       The row of the field.
     * @param column    The column of the field.
     * @param direction The direction of the transition.
     * @return The transition key.
     */
    private int getTransitionKey(int row, int column, int direction) {
        return 10 * (row * board.getWidth() + column) + direction;
    }

    /**
     * Calculates the transition coordinates from a given key.
     *
     * @param key The transition key.
     * @return An array containing the row, column, and direction of the transition.
     */
    private int[] calculateTransitionCoordinates(int key) {
        int direction = key % 10;
        int position = key / 10;
        int column = position % board.getWidth();
        int row = position / board.getWidth();
        return new int[]{row, column, direction};
    }

    public Player getPlayerPlayingAs() {
        return playerPlayingAs;
    }

    public void setPlayerPlayingAs(int playerIdentifier) {
        this.setPlayerPlayingAs(board.getPlayer(playerIdentifier));
    }

    public void setPlayerPlayingAs(Player playerPlayingAs) {
        this.playerPlayingAs = playerPlayingAs;
    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitions;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
    }
}