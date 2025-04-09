package de.oth.board;

import de.oth.Main;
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
    private final int width, height;

    private final HashMap<Integer, Integer> transitions;
    private int[][] initialMapRating; // done once at the start, contains values for walls and corner protection
    private int[][] SituationRating;
    private ArrayList<ArrayList<playerStone>> playerStones;

    private int playerCount, playerIdentifier;
    private int overwriteStoneCount;
    private int bombCount, bombStrength;

    public Board(String boardPath, int player_identifier) {
        this.playerIdentifier = player_identifier;
        this.transitions = new HashMap<>();
        playerStones = new ArrayList<ArrayList<playerStone>>();
        for (int i = 0; i < 8; i++) {
            playerStones.add(new ArrayList<playerStone>());
        }
        
        try (FileReader fileReader = new FileReader(boardPath);
             BufferedReader bufferedReader = new BufferedReader(fileReader)) {

            this.playerCount = Integer.parseInt(bufferedReader.readLine().trim());

            this.overwriteStoneCount = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombStats = bufferedReader.readLine().trim().split(" ");
            this.bombCount = Integer.parseInt(bombStats[0]);
            this.bombStrength = Integer.parseInt(bombStats[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.rows = Integer.parseInt(dimensions[0]);
            this.columns = Integer.parseInt(dimensions[1]);
            this.width = this.rows - 1;
            this.height = this.columns - 1;

            /* Read and store map in 2D char array */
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
            initialMapRating = initialMapRating();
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
        return numeric_value == this.playerIdentifier;
    }

    /**  */
    public boolean isPlayerAt(int player_identifier, int x, int y) {
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value == player_identifier;
    }

    public boolean isPlayableStoneAt(int row, int column) {
        int value = Character.getNumericValue(getCharacterAt(row, column));
        return value >= 1 && value <= 8;
    }

    /**  */
    public boolean isPlayerAt(int x, int y) {
        if (!inBounds(x, y)) return false;
        if (!Character.isDigit(map[y][x])) return false;
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value == playerIdentifier;
    }

    public char getCharacterAt(int row, int column) {
        return map[row][column];
    }

    /**  */
    public boolean isEnemy(int x, int y) {
        if (!inBounds(x, y)) return false;
        if (!Character.isDigit(map[y][x])) return false;
        if (isFieldType(x, y, 'x')) return true;
        int numeric_value = Character.getNumericValue(map[y][x]);
        return numeric_value > 0 && numeric_value != playerIdentifier;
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
    
    /** Rating functions */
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
    public boolean isWall(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return true;
        return this.getCharacterAt(row, column) == '-';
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

    public boolean isEmpty(int row, int column) {
        if (row >= getRows() || column >= getColumns() || row < 0 || column < 0) return false;
        return this.getCharacterAt(row, column) == '0';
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

                if (isEnemy(r, c)) {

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

    public boolean isSpecialField(int row, int column) {
        if (row < 0 || row >= getRows() || column < 0 || column >= getColumns()) {
            return false;
        }
        char field = this.getCharacterAt(row, column);
        return field == 'c' || field == 'i' || field == 'b';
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
        double share = (double) score[getPlayerIdentifier() - 1] / sum * 100;
        System.out.printf("%.2f", share);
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

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int[][] getInitialMapRating() {
        return initialMapRating;
    }

    public int[][] getSituationRating() {
        return SituationRating;
    }

    public ArrayList<ArrayList<playerStone>> getPlayerStones() {
        return playerStones;
    }

    public int[][] getDirections() {
        return directions;
    }

    public int getInitialValue() {
        return initialValue;
    }

    public int getWallValue() {
        return wallValue;
    }

    public int getCornerProtectionValue() {
        return cornerProtectionValue;
    }

    public int getEnemyValue() {
        return enemyValue;
    }

    public int getSpecialFieldValue() {
        return specialFieldValue;
    }

    public int getSpecialProtectionValue() {
        return specialProtectionValue;
    }

    public int getPlayerCount() {
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        this.playerCount = playerCount;
    }

    public int getPlayerIdentifier() {
        return playerIdentifier;
    }

    public void setPlayerIdentifier(int player_identifier) {
        this.playerIdentifier = player_identifier;
    }

    public int getOverwriteStoneCount() {
        return overwriteStoneCount;
    }

    public void setOverwriteStoneCount(int new_overwrite_stone_count) {
        this.overwriteStoneCount = new_overwrite_stone_count;
    }

    public int getBombCount() {
        return bombCount;
    }

    public void setBombCount(int bomb_count) {
        this.bombCount = bomb_count;
    }

    public int getBombStrength() {
        return bombStrength;
    }

    public void setBombStrength(int bomb_strength) {
        this.bombStrength = bomb_strength;
    }
}
