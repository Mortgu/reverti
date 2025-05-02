package de.oth.board.evaluation;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import de.oth.board.Board;
import de.oth.board.BoardField;

public class EvaluationManager {

    private final Board board;
    private int[][] evaluationMap;

    private final HashMap<String, int[][]> evaluationMaps;

    public EvaluationManager(Board board) {
        this.board = board;
        this.evaluationMap = new int[board.getHeight()][board.getWidth()];

        this.evaluationMaps = new HashMap<>();
    }

    // Deep copy constructor
    public EvaluationManager(EvaluationManager other) {
        // Assuming Board is immutable; otherwise, a deep copy of Board is required here.
        this.board = other.getBoard();

        // Deep copy evaluationMap
        this.evaluationMap = new int[other.evaluationMap.length][];
        for (int i = 0; i < other.evaluationMap.length; i++) {
            this.evaluationMap[i] = Arrays.copyOf(other.evaluationMap[i], other.evaluationMap[i].length);
        }

        // Deep copy evaluationMaps
        this.evaluationMaps = new HashMap<>();
        for (Map.Entry<String, int[][]> entry : other.evaluationMaps.entrySet()) {
            String key = entry.getKey();
            int[][] originalArray = entry.getValue();
            int[][] copiedArray = new int[originalArray.length][];
            for (int i = 0; i < originalArray.length; i++) {
                copiedArray[i] = Arrays.copyOf(originalArray[i], originalArray[i].length);
            }
            this.evaluationMaps.put(key, copiedArray);
        }
    }

    public void evaluate(EvaluationMethod evaluationMethod) {
        int[][] map = evaluationMethod.evaluation(board);
        evaluationMaps.put(evaluationMethod.name(), map);

        evaluationMap = addMatrices(evaluationMap, map);
    }

    public int calculateRating(int player) {
        int score = 0;

        HashSet<BoardField> positions = board.getPositionsOf(player);

        for (BoardField field : positions) {
            int row = field.getRow(), column = field.getColumn();
            score += evaluationMap[row][column];
        }

        return score;
    }

    public void printEvaluationMap(int[][] map) {
        for (int[] row : map) {
            for (int column = 0; column < map[0].length; column++) {
                System.out.printf("%03d ", row[column]);
            }
            System.out.println(" ");
        }
    }

    // Hilfsfunktion
    private int[][] addMatrices(int[][] a, int[][] b) {
        int rows = a.length;
        int cols = a[0].length;
        int[][] result = new int[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                result[i][j] = a[i][j] + b[i][j];
            }
        }

        return result;
    }

    public int[][] getEvaluationMap(String name) {
        if (!evaluationMaps.containsKey(name))
            return new int[board.getHeight()][board.getWidth()];
        return evaluationMaps.get(name);
    }

    public HashMap<String, int[][]> getEvaluationMaps() {
        return evaluationMaps;
    }

    public int[][] getEvaluationMap() {
        return evaluationMap;
    }

    public Board getBoard() {
        return board;
    }
}
