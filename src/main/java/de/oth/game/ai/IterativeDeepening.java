package de.oth.game.ai;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.game.IntelligenceEngine;
import de.oth.move.MoveHandler;
import de.oth.move.TimeLimitExceeded;

public class IterativeDeepening {

    private final MoveHandler moveHandler;
    private final BoardEvaluator evaluator;

    private final int MAX_DEPTH = 2550;

    public IterativeDeepening(MoveHandler moveHandler, BoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.evaluator = evaluator;
    }

    public BoardField run(long... args) {
        long timeLimit = args[0];
        long startTime = System.currentTimeMillis();

        MinimaxEngine minimaxEngine = new MinimaxEngine(
                new MoveHandler(moveHandler), evaluator);

        BoardField bestMove = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            try {
                bestMove = minimaxEngine.setTimeLimit(timeLimit, startTime)
                        .build(depth);
            } catch (TimeLimitExceeded e) {
                System.out.println(e.getMessage() + ": ");
                break;
            }
        }

        moveHandler.getBoard().print();

        return bestMove;
    }
}
