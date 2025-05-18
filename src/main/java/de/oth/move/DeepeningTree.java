package de.oth.move;

import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;

import java.util.HashMap;
import java.util.HashSet;

public class DeepeningTree {

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;

    // Cache
    private final HashMap<Long, HashSet<Integer>> treeCache = new HashMap<>();

    public DeepeningTree(MoveHandler moveHandler) {
        this.moveHandler = moveHandler;
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());
    }

    public BoardField iterativeDeepening(Player player, long timeLimit) throws TimeLimitExceeded {
        BoardField bestMove = null;
        int bestValue = Integer.MIN_VALUE;

        int depth = 0;
        long timeLeft, startTime = System.currentTimeMillis();
        long previousNeededTime = 0;
        while ((timeLeft = timeLimit - (System.currentTimeMillis() - startTime)) >= 100) {
            previousNeededTime += timeLimit - timeLeft;
            System.out.println(previousNeededTime);
            System.out.println(timeLeft);

            if (previousNeededTime > timeLeft) {
                throw new TimeLimitExceeded();
            }

            BoardField currentBestMove = null;
            int currentBestValue = Integer.MIN_VALUE;

            System.out.println("Current depth: " + depth);

            int alpha = Integer.MIN_VALUE;
            int beta = Integer.MAX_VALUE;

            boolean moveFound = false;

            for (BoardField move : moveHandler.getMoves(player)) {
                checkTime(startTime, timeLimit);

                moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

                try {
                    int value = alphaBetaPruning(
                            moveHandler.getBoard().getNextNotDisqualified(player),
                            depth - 1,
                            move,
                            alpha,
                            beta,
                            false
                    );

                    if (value > currentBestValue) {
                        currentBestValue = value;
                        currentBestMove = move;
                    }

                    alpha = Math.max(alpha, value);
                } finally {
                    // Board zurücksetzen
                    moveHandler.undoMove();
                }

                // Zeit nach der Wiederherstellung prüfen
                checkTime(startTime, timeLimit);
            }

            // Wenn in dieser Tiefe gültige Züge bewertet wurden, übernehmen
            if (currentBestMove != null) {
                bestMove = currentBestMove;
            } else {
                break; // Keine weiteren Züge möglich
            }

            depth++;
        }

        return bestMove;
    }

    private int alphaBetaPruning(Player player, int depth, BoardField root, int alpha, int beta, boolean maximizingPlayer) {
        if (depth == 0 || moveHandler.isGameOver()) {
            // Bewertung des aktuellen Zustands
            return boardEvaluator.getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        int bestScore = maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        long boardHash = moveHandler.getBoard().getZobristHash();

        if (treeCache.containsKey(boardHash) && !treeCache.get(boardHash).isEmpty()) {
            //System.out.println("Reconstructing state " + boardHash);

            for (int cachedMove : treeCache.get(boardHash)) {
                int[] moveCoordinates = BoardField.intToObj(cachedMove);
                BoardField move = moveHandler.getBoard().get(moveCoordinates[0], moveCoordinates[1]);
                Player executor = moveHandler.getBoard().getPlayer(moveCoordinates[2]);

                moveHandler.move(move, executor, move.getFieldProcessor().getMessageContent());

                bestScore = alphaBetaPruning(executor, depth - 1, move, alpha, beta, !maximizingPlayer);

                moveHandler.undoMove();

                if (maximizingPlayer) {
                    alpha = Math.max(alpha, bestScore);
                    if (alpha >= beta) break; // Beta-Cutoff
                } else {
                    beta = Math.min(beta, bestScore);
                    if (beta <= alpha) break; // Alpha-Cutoff
                }
            }

            return maximizingPlayer ? alpha : beta;
        }

        boardHash = moveHandler.getBoard().getZobristHash();

        //System.out.println("Calculating new branches for node " + (root == null ? "root" : root) + " as root.");

        HashSet<Integer> newlyCachedMoves = new HashSet<>();

        for (BoardField move : moveHandler.getMoves(player)) {
            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

            long hash = moveHandler.getBoard().getZobristHash();
            treeCache.computeIfAbsent(hash, k -> new HashSet<>());
            newlyCachedMoves.add(move.getInt(player.getId()));

            moveHandler.undoMove();
        }
        treeCache.put(boardHash, newlyCachedMoves);

        return bestScore;
    }

    private void restoreState(int depth) {

    }

    public static void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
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
