package de.oth.map;

import de.oth.utils.playerStone;
import de.oth.player.Player;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class Board {

    private int playerId;

    private final int rows, columns;
    private final int width, height;
    private final char[][] map;
    private int[][] initialMapRating; // done once at the start, contains values for walls and corner protection
    private int[][] SituationRating; // done more frequently, adds enemy positions etc to the initialMapRating
    private final HashMap<Integer, Integer> transitionList;
    private ArrayList<ArrayList<playerStone>> playerStones;
    // private ArrayList<playerStone> stoneList;

    private int playerCount, initialOverwriteStones, initialBombs, bombStrength;

    public Board(String fileName, int playerId) {
        this.playerId = playerId;

        transitionList = new HashMap<>();
        playerStones = new ArrayList<ArrayList<playerStone>>();
        for (int i = 0; i < 8; i++) {
            playerStones.add(new ArrayList<playerStone>());
        }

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
            this.width = this.rows - 1;
            this.height = this.columns - 1;

            /* Initialize and read map */
            this.map = new char[rows][columns];
            for (int row = 0; row < rows; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < columns; column++) {

                    char character = line[column].charAt(0);
                    this.map[row][column] = character;

                    if (isPlayableStoneAt(row, column)) {
                        playerStones.get(Character.getNumericValue(character) - 1).add(new playerStone(row, column));
                        // playerStones[Character.getNumericValue(character)].add(new PlayerStone());
                    }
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

        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }

        initialMapRating = initialMapRating();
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

    public int isTransition(int row, int col, int dir) {
        int key = 10 * (row * width + col) + dir;
        return transitionList.get(key); // returns number if a transition exists otherwise returns null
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

    public boolean isSpecialField(int row, int column) {
        if (row < 0 || row >= getRows() || column < 0 || column >= getColumns()) {
            return false;
        }
        char field = this.getCharacterAt(row, column);
        return field == 'c' || field == 'i' || field == 'b';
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

    public boolean isPlayableStoneAt(int row, int column) {
        int value = Character.getNumericValue(getCharacterAt(row, column));
        return value >= 1 && value <= 8;
    }

    public boolean isEnemy(int playerId, int row, int column) {
        int number = Character.getNumericValue(getCharacterAt(row, column));
        return number > 0 && number <= 8 && number != playerId;
    }

    public boolean isEnemyOf(int playerId, int row, int column) {
        int number = Character.getNumericValue(getCharacterAt(row, column));
        return number > 0 && number != playerId;
    }

    public boolean hasTransition(int row, int column) {
        return this.getCharacterAt(row, column) == 't';
    }

    public boolean isTransitionField(int row, int column) {
        return this.getCharacterAt(row, column) == 't';
    }

    public boolean isExpansionStone(int row, int column) {
        return this.getCharacterAt(row, column) == 'x';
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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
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

    public ArrayList<playerStone> getStoneList() {
        return playerStones.get(playerId - 1);
    }

    // offsets for all 8 directions (N, NE, E, SE, S, SW, W, NW)
    private int[][] directions = {
            { -1, 0 },
            { -1, 1 },
            { 0, 1 },
            { 1, 1 },
            { 1, 0 },
            { 1, -1 },
            { 0, -1 },
            { -1, -1 }
    };

    // please change the values here
    private int initialValue = 10;
    private int wallValue = 30;
    private int cornerProtectionValue = -50;
    private int enemyValue = 20;
    private int specialFieldValue = 50;
    private int specialProtectionValue = -40;

    public int initialRateField(int row, int col) {
        int score = initialValue; // every field gets a base value of 10
        // works by checking all surrounding fields. if walls -> score gets raised
        // Iterate through all directions
        for (int[] dir : directions) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];
            // Check if the new position is within bounds
            if (newRow >= 0 && newRow < getRows() && newCol >= 0 && newCol < getColumns()) {
                if (isWall(newRow, newCol)) {
                    score += wallValue;
                }
            } else {
                score += wallValue;
            }
        }

        return score;
    }

    public int[][] initialMapRating() {
        // this method is only to fill the initial rating map! this map does not change
        // over the course of the normal game and additional factors are added on top
        // every time!
        int[][] init = new int[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                init[r][c] = 10;
                if (map[r][c] != '-') {
                    init[r][c] = initialRateField(r, c);
                }
            }
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                if (init[r][c] >= initialValue + wallValue * 5) {
                    for (int[] dir : directions) {
                        int newRow = r + dir[0];
                        int newCol = c + dir[1];
                        // Check if the position is within bounds
                        if (newRow >= 0 && newRow < getRows() && newCol >= 0 && newCol < getColumns()) {
                            if (!isWall(newRow, newCol)) {
                                init[newRow][newCol] += cornerProtectionValue;
                            }
                        }
                    }
                }
            }
        }
        return init;
    }

    public int[][] situationRating() {
        // this method cann be called to rate an acutal situation containing enemies etc
        int[][] ratedMap = new int[rows][columns];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                ratedMap[r][c] = initialMapRating[r][c];
            }
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                // when enemy stone, all free fields around the enemy are considered more
                // valuable

                if (isEnemy(playerId, r, c)) {

                    for (int[] dir : directions) {
                        int newRow = r + dir[0];
                        int newCol = c + dir[1];
                        // Check if the position is within bounds
                        if (newRow >= 0 && newRow < getRows() && newCol >= 0 && newCol < getColumns()
                                && isEmpty(newRow, newCol)) {
                            ratedMap[newRow][newCol] += enemyValue;
                        }
                    }
                }
                // if the field is a special field, it gets a higher value
                // TODO: protection of special fields
                else if (isSpecialField(r, c)) {
                    ratedMap[r][c] += specialFieldValue;
                    for (int[] dir : directions) {
                        int newRow = r + dir[0];
                        int newCol = c + dir[1];
                        // Check if the position is within bounds
                        if (newRow >= 0 && newRow < getRows() && newCol >= 0 && newCol < getColumns()
                                && !isSpecialField(newRow, newCol)) {
                            ratedMap[newRow][newCol] += specialProtectionValue;
                        }
                    }
                }
            }
        }
        return ratedMap;
    }

    public int calculateRating(int playerNumber) {
        if (SituationRating == null) {
            SituationRating = situationRating();
        }
        int score = 0;
        ArrayList<playerStone> temp = playerStones.get(playerNumber - 1);
        for (int i = 0; i < temp.size(); i++) {
            int newRow = temp.get(i).getRow();
            int newCol = temp.get(i).getCol();
            score += SituationRating[newRow][newCol];
        }

        return score;
    }

    public int[] calculateAllRatings() {
        int[] scores = new int[playerCount];
        for (int i = 1; i <= playerCount; i++) {
            scores[i - 1] = calculateRating(i);
        }
        return scores;
    }
    /////////////////////// print methods to hopefully make the output easier

    public void printInitMapRating() {
        System.out.println("");
        System.out.println("Initial Map rating (just the walls and basic value of fields): ");
        for (int i = 0; i < rows; i++) {
            for (int z = 0; z < columns; z++) {
                if (map[i][z] == '-') {
                    System.out.print(" - ");
                } else {
                    System.out.printf("%03d", initialMapRating[i][z]);
                }

                System.out.print(" ");
            }
            System.out.println();
        }
    }

    public void printSituationRating() {
        System.out.println("");
        System.out.println("mapped rating of the current situation:");
        if (SituationRating == null) {
            SituationRating = situationRating();
        }
        for (int i = 0; i < rows; i++) {
            for (int z = 0; z < columns; z++) {
                if (map[i][z] == '-') {
                    System.out.print(" - ");
                } else {
                    System.out.printf("%03d", SituationRating[i][z]);
                }

                System.out.print(" ");
            }
            System.out.println();
        }
    }

    public void printMap() {
        System.out.println("");
        System.out.println("Map: ");
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                System.out.print(getCharacterAt(row, col));
                System.out.print(" ");
            }
            System.out.println("");
        }
    }

    public void printTransitions() {
        System.out.println("");
        System.out.println("Transitions: " + transitionList);
    }

    public void printRatingScore() {

        int score[] = calculateAllRatings();
        for (int i = 0; i < playerCount; i++) {
            System.out.println(" Spieler " + (i + 1) + " hat den score: ");
            System.out.println(score[i]);

        }
        int sum = 0;
        for (int z = 0; z < playerCount; z++) {
            sum += score[z];
        }
        System.out.println("Eigener Anteil der Punkte: ");
        double share = (double) score[playerId - 1] / sum * 100;
        System.out.printf("%.2f", share);
    }
}
