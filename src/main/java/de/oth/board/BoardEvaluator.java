package de.oth.board;

import de.oth.board.types.CharacterType;
import de.oth.board.types.FieldState;

import java.util.HashSet;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class BoardEvaluator {

    private final Board board;
    private final int[][] staticScoreMap;

    public BoardEvaluator(Board board) {
        this.board = board;
        this.staticScoreMap = initialize();
    }

    /* Erstellt eine statische, über das Spiel gleichbleibende, Bewertungsarray, welches als Grundlage für die Dynamischen maps fungiert. */
    public int[][] initialize() {
        int[][] map = new int[board.getHeight()][board.getWidth()];

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                if (board.get(row, column).isCharacterType(CharacterType.WALL)) continue;

                int walls = 0;
                for (int direction = 0; direction < 8; direction++) {
                    int[] deltaDirection = directionToDelta(direction);
                    int next_row = row + deltaDirection[0], next_column = column + deltaDirection[1];
                    BoardField field = board.get(row, column).getNeighbour(direction);
                    if (!board.inBounds(next_row, next_column) || field.isCharacterType(CharacterType.WALL))
                        walls++;
                    if (field != null && (field.isCharacterType(CharacterType.EMPTY) || field.isCharacterType(CharacterType.PLAYER)))
                        map[field.getRow()][field.getColumn()] -= 0;
                    if (field != null && field.isCharacterType(CharacterType.PLAYER)) {
                        map[field.getRow()][field.getColumn()] += 4;
                        map[row][column] += 10 * field.getCapturePotential();
                    }
                    if (field != null && field.isCharacterType(CharacterType.EXPANSION)) {
                        map[row][column] = 2; // Sehr niedriger Wert (statt z.B. 50)
                    }
                    if (board.inBounds(next_row, next_column) && (field.isCharacterType(CharacterType.BONUS) ||
                            field.isCharacterType(CharacterType.CHOICE) || field.isCharacterType(CharacterType.INVERSION))) {
                        reduceSurrounding(next_row, next_column, map);
                        map[next_row][next_column] = 10;
                    }
                }

                map[row][column] += walls * 20;
            }
        }
        return map;
    }

    private void reduceSurrounding(int row, int column, int[][] map) {
        if (!board.inBounds(row, column)) return;
        for (int direction = 0; direction < 8; direction++) {
            int[] delta = directionToDelta(direction);
            if (!board.inBounds(row + delta[0], column + delta[1])) return;
            map[row + delta[0]][column + delta[1]] += -2;
        }
    }

    public int[][] playerScoreMap(int player) {
        int[][] playerScoreMap = new int[board.getHeight()][board.getWidth()];
        HashSet<BoardField> playerPositions = board.getPositionsOf(player);

        return playerScoreMap;
    }

    public int getScore(int player) {
        int score = 0;
        HashSet<BoardField> playerPositions = board.getPositionsOf(player);
        for (BoardField position : playerPositions)
            score += staticScoreMap[position.getRow()][position.getColumn()];

        int myStones = board.getPositionsOf(player).size();
        int totalStones = board.getPlayerPositions().values().stream().mapToInt(HashSet::size).sum();
        score += myStones - (totalStones - myStones);

        score += 10 * playerPositions.size();

        // Add dynamic reward for captured stones
        int enemy = (player % board.getPlayerCount()) + 1; // Adjust as needed
        score -= 5 * board.getPositionsOf(enemy).size(); //
        return score;
    }

    public void printMap(int[][] map) {
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                int score = map[row][column];
                if (score == 0) System.out.printf("%03d ", score);
                else if (score > 0) System.out.printf(Colors.ANSI_GREEN + "%03d" + Colors.ANSI_RESET + " ", score);
                else System.out.printf(Colors.ANSI_RED + "%03d" + Colors.ANSI_RESET + " ", score);
            }
            System.out.println(" ");
        }
    }

    public int[][] getStaticScoreMap() {
        return staticScoreMap;
    }
}
