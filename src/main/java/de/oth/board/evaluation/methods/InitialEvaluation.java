package de.oth.board.evaluation.methods;

import de.oth.board.Board;
import de.oth.board.evaluation.EvaluationMethod;
import de.oth.board.types.CharacterType;

import static de.oth.utils.BoardUtilities.directionToDelta;

public class InitialEvaluation implements EvaluationMethod {

    private Board board;

    // TODO: change the values here
    private final int initialValue = 10;
    private final int wallValue = 30;


    // this method is only to fill the initial rating map! this map does not change
    // over the course of the normal game and additional factors are added on top
    // every time!

    @Override
    public int[][] evaluation(Board board) {
        this.board = board;
        int width = board.getWidth(), height = board.getHeight();

        int[][] init = new int[height][width];

        for (int row = 0; row < height; row++) {
            for (int column = 0; column < width; column++) {
                init[row][column] = 10;

                if (!board.get(row, column).isCharacterType(CharacterType.WALL)) {
                    int score = initialRateField(row, column);

                    init[row][column] = score;
                    board.get(row, column).setScore(score);
                }
            }
        }
        return init;
    }

    private int initialRateField(int row, int column) {
        // every field gets a base value of 10
        int score = initialValue;

        // works by checking all surrounding fields. if walls -> score gets raised
        // Iterate through all directions
        for (int i = 0; i < 8; i++) {
            int[] directionDelta = directionToDelta(i);
            int next_row = row + directionDelta[0];
            int next_column = column + directionDelta[1];

            if (board.inBounds(next_row, next_column)) {
                if (board.get(next_row, next_column).isCharacterType(CharacterType.WALL))
                    score += wallValue;
            } else {
                score += wallValue;
            }
        }

        return score;
    }

    @Override
    public String name() {
        return "InitialMap";
    }
}
