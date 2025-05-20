package de.oth.move;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;

public class DeepeningTree {

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;

    public DeepeningTree(MoveHandler moveHandler) {
        this.moveHandler = moveHandler;
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());
    }

    public BoardField iterativeDeepening(Player player, long timeLimit) throws TimeLimitExceeded {
        BoardField bestMove = null;

        int depth = 0;
        long timeLeft, startTime = System.currentTimeMillis();
        while ((System.currentTimeMillis() - startTime) < timeLimit) {
            checkTime(startTime, timeLimit);
            bestMove = moveHandler.minimax(depth, player, startTime, timeLimit);
            System.out.println(bestMove + ", " + bestMove.getScore() + ", " + depth + ", " + player.getId());
            moveHandler.getBoard().print();
            depth++;
        }

        return bestMove;
    }

    public static void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > (timeLimit - 400)) {
            System.out.println("[DeepeningTree] Time limit exceeded!");
            throw new TimeLimitExceeded();
        }
    }

    public static class TimeLimitExceeded extends Exception { }

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }
}
