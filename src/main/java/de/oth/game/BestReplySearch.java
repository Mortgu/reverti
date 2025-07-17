package de.oth.game;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.Evaluator;
import de.oth.board.Player;
import de.oth.board.types.FieldType;
import de.oth.exceptions.TimeLimitExceeded;
import de.oth.exceptions.ValidMovesEmptyException;
import de.oth.move.CachedMoveHandler;
import de.oth.game.Timer;

import java.util.*;
import java.util.logging.Logger;

public class BestReplySearch {

    private final Logger logger = Logger.getLogger("Bob");
    private Timer timer = Timer.getTimer();

    private final CachedMoveHandler moveHandler;
    private final Board board;

    private final AlgorithmSettings settings;

    private final Player maximizingPlayer;

    private final TreeStatistics statistics;

    private final Map<Integer, BoardField> killerMoveDepth;
    private final Map<TranspositionKey, TranspositionEntry> transpositionTable;

    private static int ttHitCount = 0;

    public BestReplySearch(CachedMoveHandler moveHandler, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();
        this.killerMoveDepth = new HashMap<>();
        this.transpositionTable = new HashMap<>();

        this.settings = settings;
    }

    public BoardField run(int depthLimit) throws TimeLimitExceeded, ValidMovesEmptyException {
        ttHitCount = 0;

        statistics.reset();
        statistics.setStartTime(timer.getStartTime());

        killerMoveDepth.clear();

        List<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer);
        // Need time check because if moveHandler detects time limit exceeded it returns
        // and this throws the error.
        timer.checkTimeEx("BestReplySearch.run(): TimeLimitExceeded after getting valid moves");

        if (validMoves.isEmpty()) {
            throw new ValidMovesEmptyException("[BestReplySearch] ValidMoves is empty! (dept=" + depthLimit + ")",
                    depthLimit);
        }

        BoardField bestMove = validMoves.get(0);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            timer.checkTimeEx("BestReplySearch.run(): TimeLimitExceeded iterating over valid moves");

            int flippedStones = moveHandler.move(move, maximizingPlayer);

            Player nextPlayer = board.getNextNotDisqualified(maximizingPlayer);
            int result = buildRecursive(depthLimit - 1, nextPlayer, alpha, beta, 0);

            result += flippedStones * Evaluator.FLIPPED_STONE_BONUS;

            if (move.isFieldType(FieldType.BONUS)) {
                result += Evaluator.BONUS_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.CHOICE)) {
                result += Evaluator.CHOICE_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.INVERSION)) {
                if (nextPlayer != null) {
                    double score = (double) maximizingPlayer.getPositions().size() / nextPlayer.getPositions().size();

                    if (score > 1) {
                        result += Evaluator.INVERSION_FIELD_PENALTY;
                    } else {
                        result += Evaluator.INVERSION_FIELD_BONUS;
                    }
                }
            }

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;

                TranspositionKey TTKey = new TranspositionKey(board.getZobristHash(), depthLimit);
                transpositionTable.put(TTKey, new TranspositionEntry(result, depthLimit,
                        NodeType.EXACT, bestMove));
            }

            alpha = Math.max(alpha, result);

            if (beta <= alpha) {
                killerMoveDepth.put(depthLimit, move);
                break;
            }

            timer.checkTimeEx("BestReplySearch.run(): TimeLimitExceeded iterating over valid moves");
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.buildStatistics(depthLimit);

        return bestMove;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta, int m) throws TimeLimitExceeded {
        timer.checkTimeEx("BestReplySearch.buildRecursive(): TimeLimitExceeded during start of recursion at depth " + depth);
        if (currentPlayer != null && (currentPlayer.isDisqualified())) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                currentPlayer = nextPlayer;
            }
        }

        TranspositionKey TTKey = new TranspositionKey(board.getZobristHash(), depth);
        TranspositionEntry ttEntry = transpositionTable.get(TTKey);

        if (ttEntry != null && ttEntry.depth >= depth) {
            ttHitCount++;

            switch (ttEntry.type) {
                case EXACT:
                    return ttEntry.value;
                case LOWER_BOUND:
                    alpha = Math.max(alpha, ttEntry.value);
                    break;
                case UPPER_BOUND:
                    beta = Math.min(beta, ttEntry.value);
                    break;
            }

            if (alpha >= beta) {
                statistics.recordNode(true);
                return ttEntry.value;
            }
        }

        if (depth <= 0 || currentPlayer == null) {
            statistics.recordNode(true);
            return Evaluator.evaluateBoard(maximizingPlayer.getId(), moveHandler);
        }
        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        List<BoardField> validMoves;

        if (isMaximizingPlayer) {
            validMoves = moveHandler.getMoves(currentPlayer);
            // Need time check because if moveHandler detects time limit exceeded it returns
            // and this throws the error.
            timer.checkTimeEx(
                    "BestReplySearch.buildRecursive(): TimeLimitExceeded after getting valid moves at depth " + depth);
        } else if (m == 1) { // P(s) != maximizer and next player != maximizer -> expand valid moves with phi
            // move
            /*
             * Player playerFollowingMaximizer =
             * board.getNextNotDisqualified(currentPlayer);
             *
             * if (playerFollowingMaximizer != null && playerFollowingMaximizer.getId() ==
             * maximizingPlayer.getId()) {
             * return buildRecursive(depth, playerFollowingMaximizer, alpha, beta, 0);
             * }
             */

            validMoves = moveHandler.getMoves(currentPlayer);
            timer.checkTimeEx(
                    "BestReplySearch.buildRecursive(): TimeLimitExceeded after getting valid moves at depth " + depth);

            if (validMoves.isEmpty()) {
                Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
                return (nextPlayer != null) ? buildRecursive(depth, nextPlayer, alpha, beta, m)
                        : Evaluator.evaluateBoard(maximizingPlayer.getId(), moveHandler);
            }

            BoardField phiMove = new BoardField(validMoves.get(0));
            phiMove.setPhiMove(true);

            validMoves.add(0, phiMove);
        } else { // P(s) != maximizer and m >= 2 -> only phiMove allowed
            BoardField phiMove = new BoardField(0, 0);
            timer.checkTimeEx(
                    "BestReplySearch.buildRecursive(): TimeLimitExceeded after getting phi move at depth " + depth);

            phiMove.setPhiMove(true);

            validMoves = new ArrayList<>();
            validMoves.add(phiMove);
        }

        /* No moves? -> next player */
        if (validMoves.isEmpty()) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                return buildRecursive(depth, nextPlayer, alpha, beta, m);
            } else {
                return Evaluator.evaluateBoard(maximizingPlayer.getId(), moveHandler);
            }
        }

        sortMoves(validMoves, depth, isMaximizingPlayer);
        timer.checkTimeEx("BestReplySearch.buildRecursive(): TimeLimitExceeded after sorting moves at depth " + depth);

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        BoardField bestMoveAtNode = null;
        NodeType nodeType = NodeType.UPPER_BOUND;

        for (BoardField move : validMoves) {
            int flippedStones = moveHandler.move(move, currentPlayer);
            timer.checkTimeEx("BestReplySearch.buildRecursive(): TimeLimitExceeded after executing move at depth " + depth);

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);

            if (isMaximizingPlayer) {
                m = 1;
            } else {
                if (move.isPhiMove())
                    m = 1;
                else
                    m = m + 1;
            }

            int result = buildRecursive(depth - 1, nextPlayer, alpha, beta, m);
            int sign = isMaximizingPlayer ? 1 : -1;

            result += sign * flippedStones * Evaluator.FLIPPED_STONE_BONUS;

            if (move.isFieldType(FieldType.BONUS)) {
                result += sign * Evaluator.BONUS_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.CHOICE)) {
                result += sign * Evaluator.CHOICE_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.INVERSION)) {
                if (nextPlayer != null) {
                    double score = (double) maximizingPlayer.getPositions().size() / nextPlayer.getPositions().size();

                    if (score > 1) {
                        result += sign * Evaluator.INVERSION_FIELD_PENALTY;
                    } else {
                        result += sign * Evaluator.INVERSION_FIELD_BONUS;
                    }
                }
            }

            moveHandler.undoMove();

            if (isMaximizingPlayer) {
                if (result > extremEval) {
                    extremEval = result;
                    bestMoveAtNode = move;
                    nodeType = NodeType.EXACT;
                }

                alpha = Math.max(alpha, extremEval);

            } else {
                if (result < extremEval) {
                    extremEval = result;
                    bestMoveAtNode = move;
                    nodeType = NodeType.EXACT;
                }

                beta = Math.min(beta, extremEval);
            }

            // Alpha-Beta Pruning
            if (settings.isPruningEnabled() && beta <= alpha) {
                killerMoveDepth.put(depth, move);
                nodeType = isMaximizingPlayer ? NodeType.LOWER_BOUND : NodeType.UPPER_BOUND;
                break;
            }
        }

        transpositionTable.put(TTKey, new TranspositionEntry(extremEval, depth, nodeType, bestMoveAtNode));

        if (bestMoveAtNode != null && nodeType == NodeType.EXACT) {
            killerMoveDepth.put(depth, bestMoveAtNode);
        }

        return extremEval;
    }

    public void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        if (moves == null || moves.isEmpty()) {
            return;
        }

        // Hole besten Zug aus TT falls verfügbar
        TranspositionKey TTKey = new TranspositionKey(board.getZobristHash(), depth);
        TranspositionEntry ttEntry = transpositionTable.get(TTKey);
        BoardField ttBestMove = (ttEntry != null) ? ttEntry.bestMove : null;

        moves.sort((a, b) -> {
            // Check TT Best Move first
            if (ttBestMove != null) {
                if (a.equals(ttBestMove) && !b.equals(ttBestMove))
                    return -1;
                if (!a.equals(ttBestMove) && b.equals(ttBestMove))
                    return 1;
                if (a.equals(ttBestMove) && b.equals(ttBestMove))
                    return 0;
            }

            // Both are not TT best moves, check killers
            if (settings.isKillerHeuristikEnabled() && killerMoveDepth != null) {
                boolean aIsKiller = killerMoveDepth.containsValue(a);
                boolean bIsKiller = killerMoveDepth.containsValue(b);

                if (aIsKiller && !bIsKiller)
                    return -1;
                if (!aIsKiller && bIsKiller)
                    return 1;
                if (aIsKiller && bIsKiller) {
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
