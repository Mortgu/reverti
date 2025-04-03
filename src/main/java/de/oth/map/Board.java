package de.oth.map;

import de.oth.utils.playerStone;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class Board {

    private int playerId;

    private final int rows, columns;
    private final char[][] map;
    private final HashMap<Integer, Integer> transitionList;
    private ArrayList<Object> stoneList;

    private int playerCount, initialOverwriteStones, initialBombs, bombStrength;

    public Board(String fileName, int playerId) {
        this.playerId = playerId;

        transitionList = new HashMap<>();
        stoneList = new ArrayList<>(); // meant to keep track of all the own stones

        try (FileReader fileReader = new FileReader(fileName);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            // Read playerCount from Line 1
            this.playerCount = Integer.parseInt(bufferedReader.readLine().trim());
            // Read Overwrite Stones
            this.initialOverwriteStones = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombStats = bufferedReader.readLine().trim().split(" ");
            this.initialBombs = Integer.parseInt(bombStats[0]);
            this.bombStrength = Integer.parseInt(bombStats[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.rows = Integer.parseInt(dimensions[0]);
            this.columns = Integer.parseInt(dimensions[1]);


            /* Initialize and read map */
            this.map = new char[rows][columns];
            for (int row = 0; row < rows; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < columns; column++) {
                    if (isPlayerAt(playerId, row, column)) {
                        stoneList.add(new playerStone(row, column));
                    }

                    char character = line[column].charAt(0);
                    this.map[row][column] = character;
                }
            }

            // Transitions are getting parsed and saved
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] transitions = line.trim().split(" <-> ");

                String[] left = transitions[0].trim().split(" ");
                String[] right = transitions[1].trim().split(" ");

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

                transitionList.put(key, value);
                transitionList.put(value, key);
            }

            //System.out.println("Transitions: " + transitionList);
        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitionList;
    }

    public int[] transitionKeyToCoordinates(int key) {
        int direction = key % 10;
        int position = key / 10;
        int x = position % columns;
        int y = position / columns;
        return new int[] { x, y, direction };
    }

    /* Using row, column and direction to generate a unique transition id */
    public int getTransitionKey(int row, int column, int direction) {
        return 10 * (row * columns + column) + direction;
    }

    /* Checks weather or not the ArrayList contains a transition key */
    public boolean hasTransition(int row, int column, int direction) {
        return transitionList.containsKey(getTransitionKey(row, column, direction));
    }

    /* Returns a transition */
    public int getTransition(int row, int column, int direction) {
        if (!hasTransition(row, column, direction)) return -1;
        return transitionList.get(getTransitionKey(row, column, direction));
    }

    public void setField(int row, int col, char c) {
        map[row][col] = c;
    }

    public char getCharacterAt(int row, int column) {
        return map[row][column];
    }

    public boolean isWall(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return true;
        return this.getCharacterAt(row, column) == '-';
    }

    public boolean isInversionField(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return true;
        return this.getCharacterAt(row, column) == 'i';
    }

    public boolean isEmpty(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return false;
        return this.getCharacterAt(row, column) == '0';
    }

    public boolean isChoiceField(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return false;
        return this.getCharacterAt(row, column) == 'c';
    }

    public boolean isBonusField(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return false;
        return this.getCharacterAt(row, column) == 'b';
    }

    public boolean isExpansionField(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return false;
        return this.getCharacterAt(row, column) == 'x';
    }

    public boolean hasExpansionStones() {
        return initialOverwriteStones > 0;
    }

    public boolean isPlayerAt(int id, int row, int column) {
        return Character.getNumericValue(getCharacterAt(row, column)) == id;
    }

    public boolean isEnemyOf(int playerId, int row, int column) {
        int number = Character.getNumericValue(getCharacterAt(row, column));
        return number > 0 && number != playerId;
    }

    public boolean isTransitionField(int row, int column) {
        return this.getCharacterAt(row, column) == 't';
    }

    public void printMap() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                System.out.print(getCharacterAt(row, col));
            }
            System.out.println("");
        }
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public int getInitialOverwriteStones() {
        return initialOverwriteStones;
    }

    public void setOverwriteStones(int newOverwriteStoneCount) {
        this.initialOverwriteStones = newOverwriteStoneCount;
    }

    public int getInitialBombs() {
        return initialBombs;
    }

    public void setBombCount(int newCount) {
        initialBombs = newCount;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public char[][] getMap() {
        return map;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int newPlayerid) {
        playerId = newPlayerid;
    }

    public HashMap<Integer, Integer> getTransitionList() {
        return transitionList;
    }

    public ArrayList<Object> getStoneList() {
        return stoneList;
    }
}
