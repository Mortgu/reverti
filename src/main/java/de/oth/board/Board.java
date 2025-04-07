package de.oth.board;

import de.oth.utils.BoardUtilities;
import de.oth.utils.playerStone;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class Board {

    private char[][] map;
    private final int rows, columns;

    private final HashMap<Integer, Integer> transitions;
    private final ArrayList<Object> stones;

    private int player_count, player_identifier;
    private int overwrite_stone_count;
    private int bomb_count, bomb_strength;

    public Board(String boardPath, int player_identifier) {
        this.player_identifier = player_identifier;
        this.transitions = new HashMap<>();
        this.stones = new ArrayList<>();

        try (FileReader fileReader = new FileReader(boardPath);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            this.player_count = Integer.parseInt(bufferedReader.readLine().trim());

            this.overwrite_stone_count = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombStats = bufferedReader.readLine().trim().split(" ");
            this.bomb_count = Integer.parseInt(bombStats[0]);
            this.bomb_strength = Integer.parseInt(bombStats[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.rows = Integer.parseInt(dimensions[0]);
            this.columns = Integer.parseInt(dimensions[1]);


            /* Read and store map in 2D char array */
            this.map = new char[rows][columns];
            for (int y = 0; y < rows; y++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int x = 0; x < columns; x++) {
                    if (isOurStone(x, y)) stones.add(new playerStone(x, y));

                    char character = line[x].charAt(0);
                    this.map[y][x] = character;
                }
            }

            // Transitions are getting parsed and saved
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transition = line.trim().split(" <-> ");

                String[] left = transition[0].trim().split(" ");
                String[] right = transition[1].trim().split(" ");

                // preparing the values for the HashMap
                int startX = Integer.parseInt(left[0]);
                int startY = Integer.parseInt(left[1]);
                int startDir = Integer.parseInt(left[2]);

                int endX = Integer.parseInt(right[0]);
                int endY = Integer.parseInt(right[1]);
                int endDir = Integer.parseInt(right[2]);
                // key is start in 1D * 10 + direction, value is goal in 1D * 10
                int key = (startX + startY * columns) * 10 + startDir;
                int value = (endX + endY * columns) * 10 + endDir;

                transitions.put(key, value);
                transitions.put(value, key);
            }

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public void setField(int x, int y, char character) {
        this.map[y][x] = character;
    }

    public void setField(int x, int y, int player_identifier) {
        this.map[y][x] = (char) ('0' + player_identifier);
    }

    public boolean isOurStone(int x, int y) {
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value == this.player_identifier;
    }

    /**  */
    public boolean isPlayerAt(int player_identifier, int x, int y) {
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value == player_identifier;
    }

    /**  */
    public boolean isPlayerAt(int x, int y) {
        if (!inBounds(x, y)) return false;
        if (!Character.isDigit(map[y][x])) return false;
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value == player_identifier;
    }

    /**  */
    public boolean isEnemy(int x, int y) {
        if (!inBounds(x, y)) return false;
        if (!Character.isDigit(map[y][x])) return false;
        if (isFieldType(x, y, 'x')) return true;
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value > 0 && numeric_value != player_identifier;
    }

    /**  */
    public boolean isFieldType(int x, int y, char type) {
        if (!inBounds(x, y)) return false;
        return map[y][x] == type;
    }

    public char getFieldType(int x, int y) {
        if (!inBounds(x, y)) return '-';
        return map[y][x];
    }

    public boolean isNotFieldType(int x, int y, char type) {
        if (!inBounds(x, y)) return false;
        return map[y][x] != type;
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && x < columns && y >= 0 && y < rows;
    }

    /** Transition functions */

    /* Using row, column and direction to generate a unique transition id */
    public int getTransitionKey(int x, int y, int direction) {
        return 10 * (y * columns + x) + direction;
    }

    /* Checks if the field has a transition in the exact same direction */
    public boolean hasTransition(int x, int y, int direction) {
        int key = getTransitionKey(x, y, direction);
        return this.transitions.containsKey(key);
    }

    public boolean hasTransition(int x, int y, int[] deltaDirection) {
        int direction = BoardUtilities.deltaToDirection(deltaDirection);
        return hasTransition(x, y, direction);
    }

    /* Checks if the field has at least one transition. Returns number of transition */
    public int hasTransition(int x, int y) {
        int number_of_transitions = 0;

        for (int i = 0; i < 7; i++) {
            if (hasTransition(x, y, i)) number_of_transitions += 1;
        }

        return number_of_transitions;
    }

    public int[] getDestinationOfTransition(int x, int y, int direction) {
        int key = getTransitionKey(x, y, direction);
        int transition = getTransition(x, y, direction);
        return transitionKeyToCoordinates(transition);
    }

    public int[] transitionKeyToCoordinates(int key) {
        int direction = key % 10;
        int position = key / 10;
        int x = position % columns;
        int y = position / columns;
        return new int[] { x, y, direction };
    }

    /* Returns a transition */
    public int getTransition(int x, int y, int direction) {
        if (!hasTransition(x, y, direction)) return -1;
        return this.transitions.get(getTransitionKey(x, y, direction));
    }


    public HashMap<int[], int[]> getAllTransitions(int x, int y) {
        HashMap<int[], int[]> transitions = new HashMap<>();

        for (int i = 0; i < 7; i++) {
            if (hasTransition(x, y, i)) {
                int[] dest = transitionKeyToCoordinates(getTransition(x, y, i));
                transitions.put(new int[]{ x, y, i }, dest);
            }
        }

        return transitions;
    }

    public void print() {
        System.out.println(" ------ MAP ------ ");
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < columns; x++) {
                System.out.print(map[y][x] + " ");
            }
            System.out.println(" ");
        }
        System.out.println(" ---- MAP END ---- ");
    }

    public char[][] getMap() {
        return map;
    }

    public void setMap(char[][] map) {
        this.map = map;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitions;
    }

    public ArrayList<Object> getStones() {
        return stones;
    }

    public int getPlayerCount() {
        return player_count;
    }

    public void setPlayerCount(int playerCount) {
        this.player_count = playerCount;
    }

    public int getPlayerIdentifier() {
        return player_identifier;
    }

    public void setPlayerIdentifier(int player_identifier) {
        this.player_identifier = player_identifier;
    }

    public int getOverwriteStoneCount() {
        return overwrite_stone_count;
    }

    public void setOverwriteStoneCount(int new_overwrite_stone_count) {
        this.overwrite_stone_count = new_overwrite_stone_count;
    }

    public int getBombCount() {
        return bomb_count;
    }

    public void setBombCount(int bomb_count) {
        this.bomb_count = bomb_count;
    }

    public int getBombStrength() {
        return bomb_strength;
    }

    public void setBombStrength(int bomb_strength) {
        this.bomb_strength = bomb_strength;
    }
}
