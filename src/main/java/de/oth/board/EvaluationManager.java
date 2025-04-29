package de.oth.board;

import java.util.HashMap;
import java.util.HashSet;

import de.oth.Main;
import de.oth.board.evaluation.EvaluationMethod;

public class EvaluationManager {

    private final Board board;
    private int[][] evaluationMap;

    private final HashMap<String, int[][]> evaluationMaps;

    public EvaluationManager(Board board) {
        this.board = board;
        this.evaluationMap = new int[board.getHeight()][board.getWidth()];

        this.evaluationMaps = new HashMap<>();
    }

    public void evaluate(EvaluationMethod evaluationMethod) {
        int[][] map = evaluationMethod.evaluation(board);
        evaluationMaps.put(evaluationMethod.name(), map);

        evaluationMap = addMatrices(evaluationMap, map);
    }

    public int calculateRating(int player) {
        int score = 0;

        HashSet<BoardField> positions = Main.getBoardManager().getPlayerPosition(player);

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
}
