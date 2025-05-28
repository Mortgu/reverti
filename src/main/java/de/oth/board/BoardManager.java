package de.oth.board;

import de.oth.board.types.FieldType;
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

    private int playerPlayingAs;

    private Board board;
    private HashMap<Integer, Integer> transitions;

    /**
     * Initializes the BoardManager with a map string received from the server and the player identifier.
     *
     * @param mapString       The string representation of the map.
     */

    public BoardManager(Board board, int playerIdentifier) {
        this.board = board;
        this.playerPlayingAs = playerIdentifier;
    }

    /// DEEP COPY CONSTRUCTOR
    public BoardManager(BoardManager boardManager) {
        this.playerPlayingAs = boardManager.getPlayerPlayingAs();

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

    public int getPlayerPlayingAs() {
        return playerPlayingAs;
    }

    public void setPlayerPlayingAs(int playerIdentifier) {
        this.playerPlayingAs = playerIdentifier;
    }

    public void setPlayerPlayingAs(Player playerPlayingAs) {
        this.setPlayerPlayingAs(playerPlayingAs.getId());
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