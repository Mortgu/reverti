package de.oth.board;

import de.oth.board.types.CharacterType;
import de.oth.board.utils.DirectionPair;
import de.oth.utils.BoardUtilities;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.HashSet;

import static de.oth.utils.BoardUtilities.*;
import static java.lang.Integer.parseInt;

public class BoardManager {

    private int playerCount;
    private int overwriteStoneCount;
    private int bombCount, bombStrength;
    private int width, height;

    private Board board;

    private HashMap<Integer, Integer> transitions;
    private final HashMap<Integer, HashSet<BoardField>> playerPositions;

    private final int playerIdentifier;

    /**
     * This is the initialization of the map after receiving it from the server.
     *
     * @param mapString
     * @param playerIdentifier
     */
    public BoardManager(String mapString, int playerIdentifier) {
        this.playerIdentifier = playerIdentifier;
        this.playerPositions = new HashMap<>();
        this.transitions = new HashMap<>();

        try (StringReader stringReader = new StringReader(mapString);
             BufferedReader bufferedReader = new BufferedReader(stringReader)) {

            playerCount = parseInt(bufferedReader.readLine().trim());
            overwriteStoneCount = parseInt(bufferedReader.readLine().trim());

            String[] bomb = bufferedReader.readLine().trim().split(" ");
            bombCount = parseInt(bomb[0]);
            bombStrength = parseInt(bomb[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            height = parseInt(dimensions[0]);
            width = parseInt(dimensions[1]);

            /* Read and store map in 2D char array */

            board = new Board(width, height);

            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < width; column++) {
                    char currentCharacter = line[column].charAt(0);
                    BoardField currentField = board.get(row, column);
                    // Update character because it is set to '0' at first, setCharacter also updates the type of BoardField
                    currentField.setCharacter(currentCharacter);

                    /* Store player positions */
                    if (Character.isDigit(currentCharacter)) {
                        int numericValue = Character.getNumericValue(currentCharacter);
                        if (numericValue > 0) {
                            //System.out.println("numericValue : " + numericValue + " " + (char) ('0' + numericValue) + " " + currentField);
                            currentField.getCharacterType().setSymbol((char) ('0' + numericValue));
                            playerPositions.computeIfAbsent(numericValue, k -> new HashSet<>());
                            playerPositions.get(numericValue).add(currentField);
                        }
                    }

                    // Store positions of expansion stones in player HashMap as the 9th player!
                    if (currentField.isCharacterType(CharacterType.EXPANSION)) {
                        playerPositions.computeIfAbsent(9, k -> new HashSet<>());
                        playerPositions.get(9).add(currentField);
                    }

                    // Linking every field to every next field!
                    for (int direction = 0; direction < 8; direction++) {
                        int[] deltaDirection = BoardUtilities.directionToDelta(direction);
                        int next_row = row + deltaDirection[0], next_column = column + deltaDirection[1];

                        if (board.inBounds(next_row, next_column)) {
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
                // First field and direction of transition
                int[] position_1 = calculateTransitionDestination(transition);

                if (position_1[0] == 1 && position_1[1] == 1) {
                    System.out.println(" ");
                }

                // Second field and direction of transition
                int[] position_2 = calculateTransitionDestination(transitions.get(transition));

                BoardField field_1 = board.get(position_1[0], position_1[1]);
                field_1.setNeighbour(new DirectionPair(position_1[2], invertDirection(position_2[2])), board.get(position_2[0], position_2[1]));

                BoardField field_2 = board.get(position_2[0], position_2[1]);
                field_2.setNeighbour(new DirectionPair(position_2[2], invertDirection(position_1[2])), board.get(position_1[0], position_1[1]));
            }

            // TODO: MAP RATING??
        } catch (IOException exception) {
            // TODO: HANDLE EXCEPTIONS
            throw new Error(exception.getMessage());
        }
    }

    public BoardManager(Board board, int playerIdentifier) {
        this.board = board;
        this.playerIdentifier = playerIdentifier;
        this.playerPositions = new HashMap<>();
    }

    /* Transition functions */
    public boolean hasTransition(int row, int column, int direction) {
        return transitions.containsKey(getTransitionKey(row, column, direction));
    }

    public boolean hasTransition(int row, int column, int[] deltaDirection) {
        return hasTransition(row, column, deltaToDirection(deltaDirection));
    }

    public int[] getTransitionDestination(int row, int column, int direction) {
        int[] dest = calculateTransitionDestination(getTransition(row, column, direction));
        return new int[]{dest[0], dest[1], invertDirection(dest[2])};
    }

    public int[] getTransitionDestination(int row, int column, int[] deltaDirection) {
        return getTransitionDestination(row, column, deltaToDirection(deltaDirection));
    }

    private int getTransition(int row, int column, int direction) {
        if (!hasTransition(row, column, direction)) return -1;
        return this.transitions.get(getTransitionKey(row, column, direction));
    }

    private int getTransitionKey(int row, int column, int direction) {
        return 10 * (row * width + column) + direction;
    }

    private int[] calculateTransitionDestination(int key) {
        int direction = key % 10;
        int position = key / 10;
        int column = position % width;
        int row = position / width;
        return new int[]{row, column, direction};
    }


    // This functions decreases the overwriteStoneCount by 1
    public void decreaseOverwriteStoneCount() {
        overwriteStoneCount--;
    }

    // This functions increases the overwriteStoneCount by 1
    public void increaseOverwriteStoneCount() {
        overwriteStoneCount++;
    }

    // This functions increases the bombCount by 1
    public void increaseBombCount() {
        bombCount++;
    }

    public int getPlayerIdentifier() {
        return playerIdentifier;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getOverwriteStoneCount() {
        return overwriteStoneCount;
    }

    public int getBombCount() {
        return bombCount;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitions;
    }

    public HashMap<Integer, HashSet<BoardField>> getPlayerPositions() {
        return playerPositions;
    }

    public HashSet<BoardField> getPlayerPosition(int player) {
        return getPlayerPositions().get(player);
    }

    public HashSet<BoardField> getCurrentPlayerPositions() {
        return getPlayerPositions().get(getPlayerIdentifier());
    }

    public Board getBoard() {
        return board;
    }
}