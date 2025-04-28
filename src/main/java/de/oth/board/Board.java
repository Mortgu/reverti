package de.oth.board;

import de.oth.utils.BoardUtilities;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;

public class Board {

    private char[][] map;
    private final int height, width;

    private final HashMap<Integer, Integer> transitions;
    // done once at the start, contains values for walls and corner protection
    private final int[][] initialMapRating;
    private int[][] SituationRating;

    private final ArrayList<ArrayList<Stone>> playerStones;
    private final HashMap<Integer, Player> players;

    private int playerCount, playerIdentifier;
    private int overwriteStoneCount;
    private int bombCount, bombStrength;

    public Board(String boardString, int playerID) {
        this.playerIdentifier = playerID;
        this.transitions = new HashMap<>();

        this.players = new HashMap<>();
        playerStones = new ArrayList<ArrayList<Stone>>();

        for (int i = 0; i < 8; i++) {
            playerStones.add(new ArrayList<Stone>());
        }

        try (StringReader stringReader = new StringReader(boardString);
                BufferedReader bufferedReader = new BufferedReader(stringReader)) {

            this.playerCount = Integer.parseInt(bufferedReader.readLine().trim());

            this.overwriteStoneCount = Integer.parseInt(bufferedReader.readLine().trim());

            String[] bombStats = bufferedReader.readLine().trim().split(" ");
            this.bombCount = Integer.parseInt(bombStats[0]);
            this.bombStrength = Integer.parseInt(bombStats[1]);

            String[] dimensions = bufferedReader.readLine().trim().split(" ");
            this.height = Integer.parseInt(dimensions[0]);
            this.width = Integer.parseInt(dimensions[1]);

            /* Read and store map in 2D char array */
            this.map = new char[height][width];

            for (int row = 0; row < height; row++) {
                String[] line = bufferedReader.readLine().trim().split(" ");
                for (int column = 0; column < width; column++) {
                    char character = line[column].charAt(0);
                    map[row][column] = character;
                    if (isPlayableStoneAt(row, column)) {
                        int playerIdentifier = Character.getNumericValue(character);
                        players.computeIfAbsent(playerIdentifier, k -> new Player(playerIdentifier));
                        players.get(playerIdentifier).addPosition(new Stone(row, column));

                        System.out.println(players.get(playerIdentifier));

                        playerStones.get(Character.getNumericValue(character) - 1).add(new Stone(row, column));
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
                int key = (startX + startY * width) * 10 + startDir;
                int value = (endX + endY * width) * 10 + endDir;

                transitions.put(key, value);
                transitions.put(value, key);
            }
            initialMapRating = initialMapRating();
        } catch (IOException exception) {
            throw new Error(exception.getMessage());
        }
    }

    public void calculatePlayerStones(int player) {
        playerStones.get(player - 1).clear();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                int currentTile = Character.getNumericValue(map[row][col]);
                if (currentTile == player) {
                    playerStones.get(player - 1).add(new Stone(row, col));
                }
            }
        }
    }

    public void calculateAllPlayerStones() {
        for (int player = 1; player <= playerCount; player++) {
            playerStones.get(player - 1).clear();
        }
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (isPlayableStoneAt(row, col)) {
                    int player = Character.getNumericValue(map[row][col]);
                    playerStones.get(player - 1).add(new Stone(row, col));
                }
            }
        }
    }

    public void setPlayerStones(int player, ArrayList<Stone> stones) {
        playerStones.set(player - 1, stones);
    }

    public void placePlayerStonesOnBoard(int player) {
        for (Stone s : playerStones.get(player - 1)) {
            setField(s.getRow(), s.getColumn(), player);
        }
    }

    public void switch2Players(int player1, int player2) {
        calculatePlayerStones(player1);
        calculatePlayerStones(player2);
        ArrayList<Stone> temp = playerStones.get(player1 - 1);
        setPlayerStones(player1, playerStones.get(player2 - 1));
        setPlayerStones(player2, temp);
    }
    
    public char getField(int row, int column) {
        return this.map[row][column];
    }

    public void setField(int row, int column, char character) {
        this.map[row][column] = character;
    }

    public void setField(int row, int column, int player) {
        setField(row, column, (char) ('0' + player));
    }

    public void setField(int row, int column, char[][] map, char character) {
        map[row][column] = character;
    }

    public void setField(int row, int column, char[][] map, int player) {
        setField(row, column, map, (char) ('0' + player));
    }

    public boolean isPlayerAt(int playerID, int row, int column) {
        if (!inBounds(row, column)) return false;
        int numeric_value = Character.getNumericValue(map[row][column]);
        return numeric_value == playerID;
    }

    // Checks if position is one of our stone.
    public boolean isCurrentPlayerAt(int row, int column, int playerID) {
        if (!inBounds(row, column))
            return false;
        if (!Character.isDigit(map[row][column]))
            return false;
        int numeric_value = Character.getNumericValue(map[row][column]);
        return numeric_value == playerID;
    }

    public boolean isPlayableStoneAt(int row, int column) {
        int value = Character.getNumericValue(getCharacterAt(row, column));
        return value >= 1 && value <= 8;
    }

    public char getCharacterAt(int row, int column) {
        if (!inBounds(row, column)) return '-';
        return map[row][column];
    }

    // TODO: Can be improved
    public boolean isEnemy(int row, int column, int playerID) {
        if (!inBounds(row, column))
            return false;
        if (isFieldType(row, column, 'x'))
            return true;
        if (!Character.isDigit(map[row][column]))
            return false;

        int numeric_value = Character.getNumericValue(map[row][column]);
        return numeric_value > 0 && numeric_value != playerID;
    }

    /**  */
    public boolean isFieldType(int row, int column, char type) {
        if (!inBounds(row, column))
            return false;
        return map[row][column] == type;
    }

    public char getFieldType(int row, int column) {
        if (!inBounds(row, column))
            return '-';
        return map[row][column];
    }

    public boolean inBounds(int row, int column) {
        return column >= 0 && column < width && row >= 0 && row < height;
    }

    /**
     * @param row       = y coordinate of the transition field
     * @param column    = x coordinate of the transition field
     * @param direction = direction of transition field
     * @return int[] = returns an int array which contains the row, column and
     *         direction of a transition
     */
    public int[] getTransitionDestination(int row, int column, int direction) {
        int transition = getTransition(row, column, direction);
        int[] dest_coordinates = calculateTransitionDestination(transition);

        int dest_row = dest_coordinates[0];
        int dest_column = dest_coordinates[1];
        int dest_dir = BoardUtilities.invertDirection(dest_coordinates[2]);

        return new int[] { dest_row, dest_column, dest_dir };
    }

    public int[] getTransitionDestination(int row, int column, int[] deltaDirection) {
        return getTransitionDestination(row, column, BoardUtilities.deltaToDirection(deltaDirection));
    }

    /**
     * @param row       = y coordinate of the transition field
     * @param column    = x coordinate of the transition field
     * @param direction = direction to check
     * @return boolean = returns true there is a transition located on row, column
     *         in direction
     */
    public boolean hasTransition(int row, int column, int direction) {
        return transitions.containsKey(getTransitionKey(row, column, direction));
    }

    public boolean hasTransition(int row, int column, int[] deltaDirection) {
        return hasTransition(row, column, BoardUtilities.deltaToDirection(deltaDirection));
    }

    private int getTransition(int row, int column, int direction) {
        if (!hasTransition(row, column, direction))
            return -1;
        return this.transitions.get(getTransitionKey(row, column, direction));
    }

    // Used to calculate the unique transition key used for storing. Based on row,
    // column and direction to ensure uniqueness.
    private int getTransitionKey(int row, int column, int direction) {
        return 10 * (row * width + column) + direction;
    }

    private int[] calculateTransitionDestination(int key) {
        int direction = key % 10;
        int position = key / 10;
        int column = position % width;
        int row = position / width;
        return new int[] { row, column, direction };
    }

    // please change the values here
    private final int initialValue = 10;
    private final int wallValue = 30;
    private final int cornerProtectionValue = -50;
    private final int enemyValue = 20;
    private final int specialFieldValue = 50;
    private final int specialProtectionValue = -40;

    public int initialRateField(int row, int column) {
        // every field gets a base value of 10
        int score = initialValue;

        // works by checking all surrounding fields. if walls -> score gets raised
        // Iterate through all directions
        for (int i = 0; i < 8; i++) {
            int[] directionDelta = BoardUtilities.directionToDelta(i);
            int next_row = row + directionDelta[0];
            int next_column = column + directionDelta[1];

            if (inBounds(next_row, next_column)) {
                if (isWall(next_row, next_column))
                    score += wallValue;
            } else {
                score += wallValue;
            }
        }

        return score;
    }

    public boolean isWall(int row, int column) {
        if (row >= getHeight() || column >= getWidth() || row < 0 || column < 0)
            return true;
        return this.getCharacterAt(row, column) == '-';
    }

    public int[][] initialMapRating() {
        // this method is only to fill the initial rating map! this map does not change
        // over the course of the normal game and additional factors are added on top
        // every time!
        int[][] init = new int[height][width];
        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                init[row][column] = 10;

                if (map[row][column] != '-') {
                    init[row][column] = initialRateField(row, column);
                }
            }
        }

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                if (init[row][column] >= initialValue + wallValue * 5) {
                    for (int i = 0; i < 8; i++) {
                        int[] deltaDirection = BoardUtilities.directionToDelta(i);

                        int next_row = row + deltaDirection[0];
                        int next_column = column + deltaDirection[1];

                        if (inBounds(next_row, next_column)) {
                            if (!isWall(next_row, next_column)) {
                                init[next_row][next_column] += cornerProtectionValue;
                            }
                        }
                    }
                }
            }
        }

        return init;
    }

    public boolean isEmpty(int row, int column) {
        if (row >= getHeight() || column >= getWidth() || row < 0 || column < 0)
            return false;
        return this.getCharacterAt(row, column) == '0';
    }

    public int[][] situationRating(int playerID) {
        // this method can be called to rate an actual situation containing enemies etc
        int[][] ratedMap = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                ratedMap[row][column] = initialMapRating[row][column];
            }
        }

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                // when enemy stone, all free fields around the enemy are considered more
                // valuable

                if (isEnemy(row, column, playerID)) {
                    for (int i = 0; i < 8; i++) {
                        int[] deltaDirections = BoardUtilities.directionToDelta(i);

                        int next_row = row + deltaDirections[0];
                        int next_column = column + deltaDirections[1];

                        if (next_row >= 0 && next_row < getHeight() && next_column >= 0 && next_column < getWidth()
                                && isEmpty(next_row, next_column)) {
                            ratedMap[next_row][next_column] += enemyValue;
                        }
                    }
                }
                // if the field is a special field, it gets a higher value
                // TODO: protection of special fields
                else if (isSpecialField(row, column)) {
                    ratedMap[row][column] += specialFieldValue;

                    for (int i = 0; i < 8; i++) {
                        int[] deltaDirections = BoardUtilities.directionToDelta(i);

                        int next_row = row + deltaDirections[0];
                        int next_column = column + deltaDirections[1];

                        // Check if the position is within bounds
                        if (next_row >= 0 && next_row < getHeight() && next_column >= 0 && next_column < getWidth()
                                && !isSpecialField(next_row, next_column)) {
                            ratedMap[next_row][next_column] += specialProtectionValue;
                        }
                    }
                }
            }
        }

        return ratedMap;
    }

    public boolean isSpecialField(int row, int column) {
        if (!inBounds(row, column))
            return false;
        char field = this.getCharacterAt(row, column);
        return field == 'c' || field == 'i' || field == 'b';
    }

    public int calculateRating(int playerID) {
        if (SituationRating == null) {
            SituationRating = situationRating(playerID);
        }
        int score = 0;
        ArrayList<Stone> temp = playerStones.get(playerID - 1);
        for (int i = 0; i < temp.size(); i++) {
            int newRow = temp.get(i).getRow();
            int newCol = temp.get(i).getColumn();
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
        for (int i = 0; i < height; i++) {
            for (int z = 0; z < width; z++) {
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

    public void printSituationRating(int playerID) {
        System.out.println("");
        System.out.println("mapped rating of the current situation:");
        if (SituationRating == null) {
            SituationRating = situationRating(playerID);
        }
        for (int i = 0; i < height; i++) {
            for (int z = 0; z < width; z++) {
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
        int[] score = calculateAllRatings();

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

    public void printBoard() {
        System.out.println("Board -------------------");
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                System.out.print(map[y][x] + " ");
            }
            System.out.println(" ");
        }
        System.out.println("-------------------------");
    }

    public void printBoard(char[][] map) {
        System.out.println("Board -------------------");
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                System.out.print(map[y][x] + " ");
            }
            System.out.println(" ");
        }
        System.out.println("-------------------------");
    }

    public char[][] getMap() {
        return map;
    }

    public void setMap(char[][] map) {
        this.map = map;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public HashMap<Integer, Integer> getTransitions() {
        return transitions;
    }

    public int[][] getInitialMapRating() {
        return initialMapRating;
    }

    public int[][] getSituationRating() {
        return SituationRating;
    }

    public ArrayList<Stone> getPlayerStones(int player) {
        return playerStones.get(player - 1);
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

    public void setPlayerIdentifier(int playerID) {
        this.playerIdentifier = playerID;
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