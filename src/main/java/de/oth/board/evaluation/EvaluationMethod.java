package de.oth.board.evaluation;

import de.oth.board.Board;

public interface EvaluationMethod {
    int[][] evaluation(Board board);
    String name();
}
