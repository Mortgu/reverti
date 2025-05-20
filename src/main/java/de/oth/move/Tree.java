package de.oth.move;

import java.util.logging.Logger;

import de.oth.board.BoardField;
import de.oth.board.Player;

public class Tree {
    private final Logger logger = Logger.getLogger("Bob");
    private final int maxDepth;
    private final long timeLimit;

    public Tree(int maxDepth, long timeLimit) {
        this.maxDepth = maxDepth;
        this.timeLimit = timeLimit;
    }

    public BoardField iterativeDeepening(Player player, MoveHandler moveHandler) {
        long startTime = System.currentTimeMillis();
        long buffer = 50;

        BoardField lastBestMove = null;

        for (int depth = 1; depth <= maxDepth; depth++) {
            long timeLeft = timeLimit - (System.currentTimeMillis() - startTime);

            if (timeLeft < buffer * 1.5) {
                break;
            }

            try {
                //long depthStart = System.currentTimeMillis();

                lastBestMove = pruningRoot(depth, startTime, player, moveHandler);
            } catch (TimeLimitExceeded exception) {
                logger.severe("TimeLimitExeceeded");
                exception.printStackTrace();
                break;
            }
        }

        return lastBestMove;
    }

    private BoardField pruningRoot(int depth, long startTime, Player player, MoveHandler moveHandler) throws TimeLimitExceeded {
        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        BoardField bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (BoardField move : moveHandler.getMoves(player)) {
            if (System.currentTimeMillis() - startTime > timeLimit) {
                throw new TimeLimitExceeded();
            }

            moveHandler.move(move, player, 0);
            int score = pruning(depth - 1, alpha, beta,
                    moveHandler.getBoard().getNextNotDisqualified(player), startTime, moveHandler);
            moveHandler.undoMove();

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }

            alpha = Math.max(alpha, bestScore);
        }

        return bestMove;
    }

    private int pruning(int depth, int alpha, int beta, Player player, long startTime, MoveHandler moveHandler) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
            throw new TimeLimitExceeded();
        }

        if (depth == 0 || moveHandler.isGameOver()) {
            return moveHandler.getBoardEvaluator().getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        if (player.getId() == moveHandler.getBoardManager().getPlayerPlayingAs()) {
            int maxEval = Integer.MIN_VALUE;
            for (BoardField move : moveHandler.getMoves(player)) {
                moveHandler.move(move, player, 0);

                int eval = pruning(depth - 1, alpha, beta, moveHandler.getBoard().getNextNotDisqualified(player), startTime, moveHandler);
                moveHandler.undoMove();

                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);

                if (beta <= alpha) break;
            }

            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (BoardField move : moveHandler.getMoves(player)) {
                moveHandler.move(move, player, 0);

                int eval = pruning(depth - 1, alpha, beta, moveHandler.getBoard().getNextNotDisqualified(player), startTime, moveHandler);
                moveHandler.undoMove();

                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);

                if (beta <= alpha) break;
            }

            return minEval;
        }
    }

    private class TimeLimitExceeded extends Exception {}
}
