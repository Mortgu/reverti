package de.oth.move;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.networking.Move;

import java.util.HashMap;
import java.util.HashSet;

public class DeepeningTree {

    private final MoveHandler moveHandler;
    private final BoardEvaluator boardEvaluator;

    // Cache
    private final HashMap<Long, HashSet<Integer>> treeCache = new HashMap<>();

    public DeepeningTree(MoveHandler moveHandler) {
        this.moveHandler = new MoveHandler(moveHandler);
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
            System.out.println(timeLeft);

            BoardField currentBestMove = null;
            int currentBestValue = Integer.MIN_VALUE;

            if (previousNeededTime > timeLeft) {
                //break;
            }

            System.out.println("Current depth: " + depth);

            int alpha = Integer.MIN_VALUE;
            int beta = Integer.MAX_VALUE;

            for (BoardField move : moveHandler.getMoves(player)) {
                checkTime(startTime, timeLimit);

                moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

                int value = alphaBetaPruning(moveHandler.getBoard().getNextNotDisqualified(player),
                        depth - 1, move, alpha, beta, startTime, timeLimit, false);

                if (value > currentBestValue) {
                    currentBestValue = value;
                    currentBestMove = move;
                }

                alpha = Math.max(alpha, value);
                moveHandler.undoMove();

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

    private int alphaBetaPruning(Player player, int depth, BoardField root, int alpha, int beta, long startTime, long timeLimit, boolean maximizingPlayer) throws TimeLimitExceeded {
        checkTime(startTime, timeLimit);

        if (depth == 0 || moveHandler.isGameOver()) {
            // Bewertung des aktuellen Zustands
            return boardEvaluator.getScore(moveHandler.getBoardManager().getPlayerPlayingAs());
        }

        int bestScore = maximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        long boardHash = moveHandler.getBoard().getZobristHash();

        if (treeCache.containsKey(boardHash) && !treeCache.get(boardHash).isEmpty()) {
            checkTime(startTime, timeLimit);
            for (int cachedMove : treeCache.get(boardHash)) {
                checkTime(startTime, timeLimit);
                int[] moveCoordinates = BoardField.intToObj(cachedMove);
                BoardField move = moveHandler.getBoard().get(moveCoordinates[0], moveCoordinates[1]);
                Player executor = moveHandler.getBoard().getPlayer(moveCoordinates[2]);

                moveHandler.move(move, executor, move.getFieldProcessor().getMessageContent());

                int score = alphaBetaPruning(executor, depth - 1, move, alpha, beta, startTime, timeLimit, !maximizingPlayer);
                bestScore = maximizingPlayer ? Math.max(bestScore, score) : Math.min(bestScore, score);

                moveHandler.undoMove();
                checkTime(startTime, timeLimit);
                // Alpha-Cutoff
                if (maximizingPlayer) {
                    alpha = Math.max(alpha, bestScore);
                } else {
                    beta = Math.min(beta, bestScore);
                }
                if (alpha >= beta) break; // Beta-Cutoff
            }

            return bestScore;
        }

        boardHash = moveHandler.getBoard().getZobristHash();

        //System.out.println("Calculating new branches for node " + (root == null ? "root" : root) + " as root.");

        HashSet<Integer> newlyCachedMoves = new HashSet<>();

        for (BoardField move : moveHandler.getMoves(player)) {
            checkTime(startTime, timeLimit);
            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

            long hash = moveHandler.getBoard().getZobristHash();
            treeCache.computeIfAbsent(hash, k -> new HashSet<>());
            newlyCachedMoves.add(move.getInt(player.getId()));

            moveHandler.undoMove();
            checkTime(startTime, timeLimit);
        }
        treeCache.put(boardHash, newlyCachedMoves);

        return bestScore;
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
