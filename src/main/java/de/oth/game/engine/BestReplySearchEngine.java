package de.oth.game.engine;

import de.oth.board.*;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.game.*;
import de.oth.move.CachedMoveHandler;

import java.util.*;
import java.util.logging.Logger;

public class BestReplySearchEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final CachedMoveHandler moveHandler;
    private final Board board;

    private final AlgorithmSettings settings;

    private final Player maximizingPlayer;

    private final TreeStatistics statistics;

    private final Map<Integer, BoardField> killerMoveDepth;

    public BestReplySearchEngine(CachedMoveHandler moveHandler, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();
        this.killerMoveDepth = new HashMap<>();

        this.settings = settings;
    }

    private void checkTime(int depth, long startTime, long timeLimit, double buffer) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime >= timeLimit - buffer) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depth, depth);
        }
    }

    public BoardField search(int depth, long startTime, long timeLimit, double buffer) throws TimeLimitExceeded, ValidMovesEmptyException {
        statistics.reset();
        statistics.setStartTime(startTime);

        killerMoveDepth.clear();

        List<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer, startTime, timeLimit);

        if (validMoves.isEmpty()) {
            throw new ValidMovesEmptyException("!!!!validMoves empty in minimax at depth " + depth, depth);
        }

        BoardField bestMove = validMoves.get(0);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            checkTime(depth, startTime, timeLimit, buffer);

            moveHandler.move(move, maximizingPlayer);

            int result = buildRecursive(depth - 1,
                    board.getNextNotDisqualified(maximizingPlayer), alpha, beta, 1, startTime, timeLimit, buffer);

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;
            }

            alpha = Math.max(alpha, result);

            if (beta <= alpha) {
                killerMoveDepth.put(depth, move);
                break;
            }
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.buildStatistics(depth);

        return bestMove;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta, int m, long startTime, long timeLimit, double buffer) throws TimeLimitExceeded {
        checkTime(depth, startTime, timeLimit, buffer);

        if (depth <= 0 || currentPlayer == null || currentPlayer.isDisqualified()) {
            statistics.recordNode(true);
            return Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        List<BoardField> validMoves;

        if (isMaximizingPlayer) {
            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);
        } else if (m == 1) { // P(s) != maximizer and next player != maximizer -> expand valid moves with phi move
            Player playerFollowingMaximizer = board.getNextNotDisqualified(currentPlayer);

            if (playerFollowingMaximizer != null && playerFollowingMaximizer.getId() == maximizingPlayer.getId()) {
                return buildRecursive(depth, playerFollowingMaximizer, alpha, beta, 0, startTime, timeLimit, buffer);
            }

            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);

            if (validMoves.isEmpty()) {
                Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
                return (nextPlayer != null) ? buildRecursive(depth, nextPlayer, alpha, beta, m, startTime, timeLimit, buffer)
                        : Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }

            BoardField phiMove = new BoardField(validMoves.get(0));
            phiMove.setPhiMove(true);

            validMoves.add(0, phiMove);
        } else { // P(s) != maximizer and m >= 2 -> only phiMove allowed
            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);

            if (validMoves.isEmpty()) {
                Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
                return (nextPlayer != null)
                        ? buildRecursive(depth, nextPlayer, alpha, beta, m, startTime, timeLimit, buffer)
                        : Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }

            BoardField phiMove = new BoardField(validMoves.get(0));
            phiMove.setPhiMove(true);

            validMoves.clear();
            validMoves.add(phiMove);
        }

        if (validMoves.isEmpty()) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                return buildRecursive(depth, nextPlayer, alpha, beta, m, startTime, timeLimit, buffer);
            } else {
                return Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }
        }

        sortMoves(validMoves, depth, isMaximizingPlayer);

        checkTime(depth, startTime, timeLimit, buffer);

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            checkTime(depth, startTime, timeLimit, buffer);
            moveHandler.move(move, currentPlayer);

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);

            if (isMaximizingPlayer) {
                m = 1;
            } else {
                if (move.isPhiMove()) m = 1;
                else m = m + 1;
            }

            int result = buildRecursive(depth - 1, nextPlayer, alpha, beta, m, startTime, timeLimit, buffer);

            moveHandler.undoMove();

            if (isMaximizingPlayer) {
                if (result > extremEval) {
                    extremEval = result;
                }

                alpha = Math.max(alpha, extremEval);
            } else {
                if (result < extremEval) {
                    extremEval = result;
                }

                beta = Math.min(beta, extremEval);
            }

            if (settings.isPruningEnabled() && beta <= alpha) {
                killerMoveDepth.put(depth, move);
                break;
            }
        }

        return extremEval;
    }

    public void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        if (moves == null || moves.isEmpty()) {
            return;
        }

        moves.sort((a, b) -> {
            if (settings.isKillerHeuristikEnabled() && killerMoveDepth != null) {
                boolean aIsKiller = killerMoveDepth.containsValue(a);
                boolean bIsKiller = killerMoveDepth.containsValue(b);

                if (aIsKiller && !bIsKiller)
                    return -1;
                if (!aIsKiller && bIsKiller)
                    return 1;
                if (aIsKiller) {
                    return 0;
                }
            }

            // Neither are killers, check phi moves
            if (a.isPhiMove() && !b.isPhiMove())
                return -1;
            if (!a.isPhiMove() && b.isPhiMove())
                return 1;
            if (a.isPhiMove() && b.isPhiMove())
                return 0;

            // Finally, compare by move value
            if (settings.isMoveSortingEnabled()) {
                int scoreA = a.getStaticScore();
                int scoreB = b.getStaticScore();
                return isMaximizingPlayer ? Integer.compare(scoreB, scoreA) : Integer.compare(scoreA, scoreB);
            }

            return 0;
        });
    }

    public TreeStatistics getStatistics() {
        return statistics;
    }
}
