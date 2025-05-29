package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.ImprovedBoardEvaluator;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.game.IntelligenceEngine;
import de.oth.game.TimeLimitExceeded;
import de.oth.game.TreeStatistics;
import de.oth.move.MoveHandler;

import java.util.*;
import java.util.logging.Logger;

public class BestReplySearchEngine extends IntelligenceEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final MoveHandler moveHandler;
    private final Board board;
    private final ImprovedBoardEvaluator evaluator;

    private boolean pruningEnabled = true;
    private boolean moveSortingEnabled = true;
    private boolean killerHeuristikEnabled = true;

    private int depthLimit = 0;
    private long timeLimit = 0, startTime = 0;
    private double buffer = 0;

    private final Player maximizingPlayer;

    private final TreeStatistics statistics;
    Map<Integer, List<BoardField>> killerMoves;

    private static final int MAX_KILLER_MOVES_PER_DEPTH = 2;
    private final Map<String, Integer> transpositionTable;

    public BestReplySearchEngine(MoveHandler moveHandler, ImprovedBoardEvaluator evaluator) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.evaluator = evaluator;
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();

        this.killerMoves = new HashMap<>();
        this.transpositionTable = new HashMap<>();
    }

    public BestReplySearchEngine setPruningEnabled(boolean pruningEnabled) {
        this.pruningEnabled = pruningEnabled;
        return this;
    }

    public BestReplySearchEngine setMoveSortingEnabled(boolean moveSortingEnabled) {
        this.moveSortingEnabled = moveSortingEnabled;
        return this;
    }

    public BestReplySearchEngine setKillerHeuristikEnabled(boolean killerHeuristikEnabled) {
        this.killerHeuristikEnabled = killerHeuristikEnabled;
        return this;
    }

    public BestReplySearchEngine setDepthLimit(int depthLimit) {
        this.depthLimit = depthLimit;
        return this;
    }

    public BestReplySearchEngine setTimeLimit(long timeLimit, long startTime) {
        this.timeLimit = timeLimit;
        this.startTime = startTime;
        statistics.setStartTime(startTime);
        return this;
    }


    @Override
    public BoardField run(int depthLimit, double buffer) throws TimeLimitExceeded {
        statistics.reset();
        this.buffer = buffer;

        // Clear killer moves for new search
        killerMoves.clear();

        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depthLimit, depthLimit);
        }

        HashSet<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer);
        if (validMoves.isEmpty()) {
            throw new TimeLimitExceeded("!!!!validMoves empty in minimax at depth " + depthLimit, depthLimit);
        }

        BoardField bestMove = validMoves.iterator().next();

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, maximizingPlayer);

            int result = buildRecursive(depthLimit - 1,
                    board.getNextNotDisqualified(maximizingPlayer), alpha, beta, 0);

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

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta, int m) throws TimeLimitExceeded {
        // Zeitlimit-Überprüfung
        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depthLimit, depthLimit);
        }

        if (currentPlayer != null && (currentPlayer.isDisqualified() || moveHandler.getMoves(currentPlayer).isEmpty())) {
            currentPlayer = board.getNextNotDisqualified(currentPlayer);
        }

        long boardHash = board.getZobristHash();
        String key = boardHash + "_" + depth;
        if (transpositionTable.containsKey(key)) {
            return transpositionTable.get(key);
        }

        if (depth <= 0 || currentPlayer == null) {
            statistics.recordNode(true);
            return evaluator.getScore(maximizingPlayer.getId());
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        List<BoardField> validMoves;

        if (isMaximizingPlayer) {
            validMoves = new ArrayList<>(moveHandler.getMoves(currentPlayer));
            m = 0;
        } else {
            if (m == 0) {
                validMoves = new ArrayList<>(moveHandler.getMoves(currentPlayer));
            } else {
                // Nur Spezialzug (𝜙) erlaubt
                validMoves = new ArrayList<>();
                validMoves.add(BoardField.getPassField());
            }
        }

        if (validMoves.isEmpty()) {
            /// TODO: Führt bei tieferen depths zu einem StackOverFlow
            return buildRecursive(depth, board.getNextNotDisqualified(currentPlayer), alpha, beta, m);
        }

        if (moveSortingEnabled || killerHeuristikEnabled) {
            sortMoves(validMoves, depth, isMaximizingPlayer);
        }

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : validMoves) {
            boolean isPass = move.isPass();

            if (!isPass) {
                moveHandler.move(move, currentPlayer);
            }

            int nextM = m;
            if (!isMaximizingPlayer && !isPass) {
                nextM++;
            }

            int result = buildRecursive(depth - 1, board.getNextNotDisqualified(currentPlayer), alpha, beta, nextM);

            if (!isPass) {
                moveHandler.undoMove();
            }

            if (isMaximizingPlayer) {
                extremEval = Math.max(extremEval, result);
                alpha = Math.max(alpha, extremEval);
            } else {
                extremEval = Math.min(extremEval, result);
                beta = Math.min(beta, extremEval);
            }

            if (pruningEnabled && beta <= alpha) {
                if (killerHeuristikEnabled) {
                    storeKillerMove(move, depth);
                }
                break;
            }
        }

        transpositionTable.put(key, extremEval);
        return extremEval;
    }

    private void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        List<BoardField> killersAtDepth = killerMoves.get(depth);

        moves.sort((a, b) -> {
            if (killerHeuristikEnabled && killersAtDepth != null) {
                boolean aIsKiller = killersAtDepth.contains(a);
                boolean bIsKiller = killersAtDepth.contains(b);

                if (aIsKiller && !bIsKiller) return -1;
                if (!aIsKiller && bIsKiller) return 1;

                if (aIsKiller && bIsKiller) {
                    return Integer.compare(killersAtDepth.indexOf(a), killersAtDepth.indexOf(b));
                }
            }

            if (moveSortingEnabled) {
                int scoreA = a.getStaticScore() + a.getDynamicScore();
                int scoreB = b.getStaticScore() + b.getDynamicScore();

                return isMaximizingPlayer ? Integer.compare(scoreB, scoreA) : Integer.compare(scoreA, scoreB);
            }

            return 0;
        });
    }

    private void storeKillerMove(BoardField move, int depth) {
        List<BoardField> killersAtDepth = killerMoves.computeIfAbsent(depth, k -> new ArrayList<>());

        if (killersAtDepth.contains(move))
            return;

        killersAtDepth.add(0, move);

        if (killersAtDepth.size() > MAX_KILLER_MOVES_PER_DEPTH) {
            killersAtDepth.remove(killersAtDepth.size() - 1);
        }

        logger.fine("Stored killer move at depth " + depth + ": " + move + " (total killers at depth: " + killersAtDepth.size() + ")");
    }

    public boolean isGameOverBroken() {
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

    public boolean isGameOver() {
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !moveHandler.getMoves(player).isEmpty()) {
                return false;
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
