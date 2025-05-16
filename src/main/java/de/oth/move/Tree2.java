package de.oth.move;

import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.Map;

public class Tree2 {

    private Map<Long, CacheEntry> transpositionTable = new HashMap<>();

    public BoardField iterativeDeepening(long timeLimit, Player player, MoveHandler moveHandler) {
        BoardField currentBestMove = null;
        long startTime = System.currentTimeMillis();
        int depth = 1;

        while (true) {
            System.out.println("depth: " + depth);
            long elapsed = System.currentTimeMillis() - startTime;
            long timeLeft = timeLimit - elapsed;

            if (timeLeft < 10) break;

            try {
                currentBestMove = pruningRoot(player, depth, startTime, timeLimit, moveHandler);
            } catch (TimeLimitExceeded exception) {
                break;
            }

            depth++;
        }

        return currentBestMove;
    }

    BoardField pruningRoot(Player player, int depth, long startTime, long timeLimit, MoveHandler moveHandler) throws TimeLimitExceeded {
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        BoardField bestMove = null;
        boolean isMax = moveHandler.getBoardManager().getPlayerPlayingAs() == player.getId();

        for (BoardField move : moveHandler.getMoves(player)) {
            checkTime(startTime, timeLimit);

            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());
            int score = pruningRec(moveHandler.getBoard().getNextNotDisqualified(player), depth - 1, alpha, beta, startTime, timeLimit, moveHandler);
            moveHandler.undoMove();

            if (isMax) {
                if (score > alpha) {
                    alpha = score;
                    bestMove = move;
                }
            } else {
                if (score < beta) {
                    beta = score;
                    bestMove = move;
                }
            }
        }
        return bestMove;
    }


    int pruningRec(Player player, int depth, int alpha, int beta,
                   long startTime, long timeLimit, MoveHandler moveHandler)
            throws TimeLimitExceeded {
        checkTime(startTime, timeLimit);

        long hash = moveHandler.getBoard().getZobristHash();
        CacheEntry cache = transpositionTable.get(hash);
        if (cache != null && cache.getDepth() >= depth) {
            return cache.getScore();
        }

        if (depth == 0 || moveHandler.isGameOver()) {
            // TODO: RICHTIG?
            int eval = moveHandler.getBoardEvaluator().getScore(player.getId());
            transpositionTable.put(hash, new CacheEntry(eval, depth));
            return eval;
        }

        boolean isMax = moveHandler.getBoardManager().getPlayerPlayingAs() == player.getId();
        int best = isMax ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : moveHandler.getMoves(player)) {
            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());
            int val = pruningRec(moveHandler.getBoard().getNextNotDisqualified(player), depth - 1, alpha, beta, startTime, timeLimit, moveHandler);
            moveHandler.undoMove();

            if (isMax) {
                best = Math.max(best, val);
                alpha = Math.max(alpha, val);
            } else {
                best = Math.min(best, val);
                beta = Math.min(beta, val);
            }

            if (beta <= alpha) break;
        }

        transpositionTable.put(hash, new CacheEntry(best, depth));
        return best;
    }

    void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
            throw new TimeLimitExceeded();
        }
    }

    private class TimeLimitExceeded extends Exception {}
}
