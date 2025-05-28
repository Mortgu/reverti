package de.oth.game.ai;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.move.MoveHandler;
import de.oth.move.TimeLimitExceeded;

import java.util.HashSet;

public class MinimaxEngine {

    private final MoveHandler moveHandler;
    private final Board board;
    private final BoardEvaluator evaluator;

    private boolean pruningEnabled = true;
    private boolean moveSortingEnabled = true;
    private int depthLimit = 0;
    private long timeLimit = 0, startTime = 0;

    private final Player maximizingPlayer;

    public MinimaxEngine(MoveHandler moveHandler, BoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.evaluator = evaluator;
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();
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
        return this;
    }

    public BoardField build(int depth) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime > timeLimit) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depth, depth);
        }

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;

        for (BoardField move : moveHandler.getMoves(maximizingPlayer)) {
            moveHandler.move(move, maximizingPlayer);

            int result = buildRecursive(depth - 1,
                    board.getNextNotDisqualified(maximizingPlayer), alpha, beta);

            moveHandler.undoMove();
        }

        return null;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta) {
        if (depth <= 0) {
            return evaluator.getScore(maximizingPlayer.getId());
        }

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        if (currentPlayer.isDisqualified()) {
            currentPlayer = board.getNextNotDisqualified(currentPlayer);
        }

        System.out.println(currentPlayer);

        return 0;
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
}
