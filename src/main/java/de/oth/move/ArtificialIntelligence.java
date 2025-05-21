package de.oth.move;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Logger;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;

public class ArtificialIntelligence {

    private final Logger logger = Logger.getLogger("Bob");
    private final MoveHandler moveHandler;

    private final BoardEvaluator boardEvaluator;

    private final BoardManager boardManager;
    private final Board board;

    private int totalNodes = 0;
    private int interiorNodes = 0;
    private int leafNodes = 0;
    private int totalMoves = 0;

    private long startTime;

    private boolean isAlphaBetaEnabled = true;
    private boolean isMoveSortingEnabled = true;

    public ArtificialIntelligence(MoveHandler moveHandler) {
        this.moveHandler = moveHandler;
        this.boardEvaluator = new BoardEvaluator(moveHandler.getBoard());
        this.boardManager = moveHandler.getBoardManager();
        this.board = moveHandler.getBoard();
    }

    // TODO: Bessere Lösung finden um zu bestimmen ob ein Spielende im Baum erreicht
    // wurde. Zum Beispiel durch eine
    // Funktion ähnlich zu getMoves die aber true return sobald auch nur 1 Zug
    // gefunden wurde. (evt. hasValidMove)
    public boolean isGameOver() {
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !moveHandler.getMoves(player).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public BoardField minimax(int depth, Player player, long startTime2, long timeLimit)
            throws ArtificialIntelligence.TimeLimitExceeded {
        ArtificialIntelligence.checkTime(startTime2, timeLimit);
        startTime = System.nanoTime();
        moveHandler.getUndoStack().clear();

        HashSet<BoardField> validMoves = moveHandler.getMoves(player);

        BoardField bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        totalNodes = 1;
        leafNodes = 0;
        interiorNodes = 1;

        // boolean withPruning = Main.getArguments().get("-!ab") != null ? false : true;

        for (BoardField move : validMoves) {
            moveHandler.move(move, player, move.getFieldProcessor().getMessageContent());

            int result;

            if (isAlphaBetaEnabled) {
                result = minimaxRecursivePruning(depth - 1, board.getNextNotDisqualified(player), board, alpha, beta,
                        false, startTime2, timeLimit);
            } else {
                result = minimaxRecursive(depth - 1, board.getNextNotDisqualified(player), board, false);
            }

            moveHandler.undoMove();

            if (result > bestScore) {
                bestScore = result;
                bestMove = move;
            }

            alpha = Math.max(alpha, result);
        }

        return bestMove;
    }

    private int minimaxRecursivePruning(int depth, Player currentPlayer, Board board, int alpha, int beta,
            boolean isMaximizing, long startTime, long timeLimit) throws ArtificialIntelligence.TimeLimitExceeded {
        totalNodes++;

        if (depth <= 0 || isGameOver()) {
            leafNodes++;
            return boardEvaluator.getScore(boardManager.getPlayerPlayingAs());
        }
        // isGameOver sollte eigener Fall sein
        HashSet<BoardField> validMoves;
        if (currentPlayer.isDisqualified() || (validMoves = moveHandler.getMoves(currentPlayer)).isEmpty()) {
            return minimaxRecursivePruning(depth, board.getNextNotDisqualified(currentPlayer), board, alpha, beta,
                    isMaximizing, startTime, timeLimit);
        }
        List<BoardField> sortedMoves = validMoves.stream().toList();
        if (isMoveSortingEnabled) {
            if (isMaximizing) {
                sortedMoves = validMoves.stream()
                        .sorted(Comparator.comparingInt(field -> -field.getScore())) // Absteigend sortieren
                        .toList();
            } else {
                sortedMoves = validMoves.stream()
                        .sorted(Comparator.comparingInt(field -> field.getScore())) // Aufsteigend sortieren
                        .toList();
            }
        }

        interiorNodes++;

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : sortedMoves) {
            if (System.currentTimeMillis() - startTime > (timeLimit - 250)) {
                return extremeEval;
            }
            // DeepeningTree.checkTime(startTime, timeLimit);
            moveHandler.move(move, currentPlayer, move.getFieldProcessor().getMessageContent());

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            boolean nextIsMaximizing = nextPlayer.getId() == boardManager.getPlayerPlayingAs();

            int result = minimaxRecursivePruning(depth - 1, nextPlayer, board, alpha, beta, nextIsMaximizing, startTime,
                    timeLimit);

            moveHandler.undoMove();

            if (isMaximizing) {
                extremeEval = Math.max(extremeEval, result);
                alpha = Math.max(alpha, extremeEval);
            } else {
                extremeEval = Math.min(extremeEval, result);
                beta = Math.min(beta, extremeEval);
            }

            if ((beta <= alpha)) {
                break;
            }
        }

        return extremeEval;
    }

    private int minimaxRecursive(int depth, Player currentPlayer, Board board, boolean isMaximizing) {
        totalNodes++;
        if (depth == 0 || isGameOver()) {
            leafNodes++;
            return boardEvaluator.getScore(boardManager.getPlayerPlayingAs());
        }
        // isGameOver sollte eigener Fall sein

        if (currentPlayer.isDisqualified()
                || moveHandler.getMoves(currentPlayer).isEmpty()) {
            return minimaxRecursive(depth, board.getNextNotDisqualified(currentPlayer), board,
                    isMaximizing);
        }
        interiorNodes++;

        HashSet<BoardField> validMoves = moveHandler.getMoves(currentPlayer);

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, currentPlayer, move.getFieldProcessor().getMessageContent());

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            boolean nextIsMaximizing = nextPlayer.getId() == boardManager.getPlayerPlayingAs();

            int result = minimaxRecursive(depth - 1, nextPlayer,
                    board, nextIsMaximizing);

            moveHandler.undoMove();

            if (isMaximizing) {
                extremeEval = Math.max(extremeEval, result);
            } else {
                extremeEval = Math.min(extremeEval, result);
            }
        }

        return extremeEval;
    }

    public BoardField iterativeDeepening(Player player, long timeLimit) {
        BoardField bestMove = null;

        int depth = 0;
        long timeLeft;
        long startTime = System.currentTimeMillis();

        for (depth = 0; depth <= 20; depth++) {
            try {
                checkTime(startTime, timeLimit);
                bestMove = minimax(depth, player, startTime, timeLimit);
                logger.info("bestMove for depth " + depth + " is " + bestMove);
                logger.info(bestMove + ", " + bestMove.getScore() + ", " + depth + ", " + player.getId());
            } catch (TimeLimitExceeded e) {
                logger.info("[DeepeningTree] Time limit exceeded! Returning best move so far!");
                printStatistics(depth);
                return bestMove;
            }
            // moveHandler.getBoard().print();
        }
        printStatistics(depth);

        return bestMove;
    }

    public static void checkTime(long startTime, long timeLimit) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > (timeLimit - 250)) {
            throw new TimeLimitExceeded();
        }
    }

    public void printStatistics(int depth) {
        long totalTimeNano = System.nanoTime() - startTime;
        double totalTimeMs = totalTimeNano / 1_000_000.0;

        double timePerStateUs = (totalNodes == 0) ? 0 : totalTimeNano / (double) totalNodes / 1_000.0;

        double branchingFactor = (interiorNodes == 0) ? 0 : (totalNodes - 1.0) / interiorNodes;
        // double branchingFactor = (interiorNodes == 0) ? 0 : (double) (totalNodes -
        // leafNodes) / interiorNodes;

        String stats = """
                === Minimax Statistics ===
                Move: %d
                Total nodes: %d, Interior: %d, Leaf: %d
                Branching factor: %.3f
                Time per state (us): %.3f
                Total computation time (ms): %3f
                ===========================""".formatted(++totalMoves, totalNodes, interiorNodes, leafNodes,
                branchingFactor, timePerStateUs, totalTimeMs);
        logger.info(stats);

    }

    public static class TimeLimitExceeded extends Exception {
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public void increaseCount() {
        totalNodes++;
    }

    public void setMoveSorting(boolean value) {
        this.isMoveSortingEnabled = value;
    }

    public void setAlphaBetaEnabled(boolean value) {
        this.isAlphaBetaEnabled = value;
    }

    public MoveHandler getMoveHandler() {
        return moveHandler;
    }

    public BoardEvaluator getBoardEvaluator() {
        return boardEvaluator;
    }
}
