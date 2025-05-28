package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.game.IntelligenceEngine;
import de.oth.game.TreeStatistics;
import de.oth.move.MoveHandler;
import de.oth.move.TimeLimitExceeded;

import java.util.*;
import java.util.logging.Logger;

public class MinimaxEngine extends IntelligenceEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final MoveHandler moveHandler;
    private final Board board;
    private final BoardEvaluator evaluator;

    private boolean pruningEnabled = true;
    private boolean moveSortingEnabled = true;

    private int depthLimit = 0;
    private long timeLimit = 0, startTime = 0;
    private double buffer = 0;

    private final Player maximizingPlayer;

    private final TreeStatistics statistics;

    public MinimaxEngine(MoveHandler moveHandler, BoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.evaluator = evaluator;
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();
    }

    public MinimaxEngine setPruningEnabled(boolean pruningEnabled) {
        this.pruningEnabled = pruningEnabled;
        return this;
    }

    public MinimaxEngine setMoveSortingEnabled(boolean moveSortingEnabled) {
        this.moveSortingEnabled = moveSortingEnabled;
        return this;
    }

    public MinimaxEngine setDepthLimit(int depthLimit) {
        this.depthLimit = depthLimit;
        return this;
    }

    public MinimaxEngine setTimeLimit(long timeLimit, long startTime) {
        this.timeLimit = timeLimit;
        this.startTime = startTime;
        statistics.setStartTime(startTime);
        return this;
    }

    @Override
    public BoardField run(int depthLimit, double buffer) throws TimeLimitExceeded {
        statistics.reset();
        this.buffer = buffer;

        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depthLimit, depthLimit);
        }

        logger.info("18");
        HashSet<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer);
        logger.info("19");

        BoardField bestMove = validMoves.iterator().next();

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, maximizingPlayer);

            int result = buildRecursive(depthLimit - 1,
                    board.getNextNotDisqualified(maximizingPlayer), alpha, beta);

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;
            }

            alpha = Math.max(alpha, result);
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.printStatistics(depthLimit);

        return bestMove;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta) throws TimeLimitExceeded {
        // Zeitlimit-Überprüfung
        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded during search", depth);
        }

        // isGameOver()
        if (depth <= 0 || currentPlayer == null || isGameOver()) {
            statistics.recordNode(true);
            return evaluator.getScore(maximizingPlayer.getId());
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        if (currentPlayer.isDisqualified()) {
            return buildRecursive(depth, board.getNextNotDisqualified(currentPlayer), alpha, beta);
        }

        List<BoardField> validMoves = new ArrayList<>(moveHandler.getMoves(currentPlayer));
        logger.info("26");

        if (validMoves.isEmpty()) {
            return buildRecursive(depth, board.getNextNotDisqualified(currentPlayer), alpha, beta);
        }
        logger.info("27");

        if (moveSortingEnabled) {
            validMoves.sort((a, b) -> {
                int scoreA = a.getStaticScore() + a.getDynamicScore();
                int scoreB = b.getStaticScore() + b.getDynamicScore();
                return isMaximizingPlayer ? Integer.compare(scoreB, scoreA) : Integer.compare(scoreA, scoreB);
            });
        }

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        logger.info("28");

        for (BoardField move : validMoves) {
            moveHandler.move(move, currentPlayer);
            logger.info("29");

            int result = buildRecursive(depth - 1, board.getNextNotDisqualified(currentPlayer), alpha, beta);

            moveHandler.undoMove();

            if (isMaximizingPlayer) {
                extremEval = Math.max(extremEval, result);
                alpha = Math.max(alpha, extremEval);
            } else {
                extremEval = Math.min(extremEval, result);
                beta = Math.min(beta, extremEval);
            }

            if (pruningEnabled && beta <= alpha) {
                break;
            }
        }
        logger.info("30");

        return extremEval;
    }

    public boolean isGameOver() {
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            Player player = entry.getValue();
            if (entry.getKey() == 9)
                continue;
            // Annahme: Wenn Override Stone vorhanden gibt es eigentlich immer einen Zug
            if (player.getOverrideStoneCount() > 0) {
                return false;
            }
        }

        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            Player player = playerEntry.getValue();
            HashSet<BoardField> positions = player.getPositions();

            for (BoardField position : positions) {
                for (Map.Entry<DirectionPair, BoardField> entry : position.getNeighbours().entrySet()) {
                    DirectionPair directionPair = entry.getKey();
                    int direction = directionPair.getOutDir();
                    BoardField neighbour = position.getNeighbour(direction);

                    if (board.hasTransition(position, directionPair.getOutDir())) {
                        direction = directionPair.getInDir();
                    }
                    boolean hasEnemy = false;

                    while (neighbour != null) {
                        if (neighbour.isEnemyOf(player.getId())) {
                            hasEnemy = true; // angrenzender ist Gegner
                        } else if (hasEnemy && neighbour.isFieldState(FieldState.FREE)) {
                            return false; // valid move gefunden
                        } else {
                            break; // kein Zug in die Richtung
                        }

                        if (board.hasTransition(neighbour, direction)) {
                            DirectionPair dirPair = neighbour.getDirectionPair(direction,
                                    neighbour.getNeighbour(direction));
                            neighbour = neighbour.getNeighbour(direction);
                            if (dirPair != null) {
                                direction = dirPair.getInDir();
                            }
                        } else {
                            neighbour = neighbour.getNeighbour(direction);
                        }
                    }
                }
            }
        }

        return true;
    }

    public TreeStatistics getStatistics() {
        return statistics;
    }

    public boolean isMoveSortingEnabled() {
        return moveSortingEnabled;
    }

    public boolean isPruningEnabled() {
        return pruningEnabled;
    }

    public int getDepthLimit() {
        return depthLimit;
    }

    public long getTimeLimit() {
        return timeLimit;
    }

    public double getBuffer() {
        return buffer;
    }

    public void setBuffer(double buffer) {
        this.buffer = buffer;
    }
}
