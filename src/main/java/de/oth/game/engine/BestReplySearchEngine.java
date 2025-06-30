package de.oth.game.engine;

import de.oth.board.*;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
import de.oth.board.types.FieldType;
import de.oth.game.*;
import de.oth.game.community.CommunityAnalyzer;
import de.oth.move.CachedMoveHandler;
import de.oth.move.MoveHandler;

import java.util.*;
import java.util.logging.Logger;

public class BestReplySearchEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final CachedMoveHandler moveHandler;
    private final Board board;

    private final AlgorithmSettings settings;

    private int depthLimit = 0;
    private long timeLimit = 0, startTime = 0;
    private double buffer = 0;

    private final Player maximizingPlayer;

    private final TreeStatistics statistics;

    private final Map<Integer, BoardField> killerMoveDepth;

    private static final int MAX_KILLER_MOVES_PER_DEPTH = 2; // TODO: unused
    private final Map<String, TranspositionEntry> transpositionTable;

    private final int BONUS_FIELD_BONUS = 50;
    private final int INVERSION_FIELD_BONUS = 200, INVERSION_FIELD_PENALTY = -200;
    private final int CHOICE_FIELD_BONUS = 250;

    public BestReplySearchEngine(CachedMoveHandler moveHandler, AlgorithmSettings settings,
            CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();
        this.killerMoveDepth = new HashMap<>();
        this.transpositionTable = new HashMap<>();

        this.settings = settings;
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

    private void checkTime(int depth) throws TimeLimitExceeded {
        if (System.currentTimeMillis() - startTime >= timeLimit - buffer) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depth, depth);
        }
    }

    public BoardField run(int depthLimit, double buffer) throws TimeLimitExceeded, ValidMovesEmptyException {
        this.buffer = buffer;

        statistics.reset();
        statistics.setStartTime(startTime);

        killerMoveDepth.clear();

        List<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer, startTime, timeLimit);
        checkTime(depthLimit); // Need time check because if moveHandler detects time limit exceeded it returns
                               // and this throws the error.

        if (validMoves.isEmpty()) {
            throw new ValidMovesEmptyException("[BestReplySearch] ValidMoves is empty! (dept=" + depthLimit + ")",
                    depthLimit);
        }

        BoardField bestMove = validMoves.get(0);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            checkTime(depthLimit);

            moveHandler.move(move, maximizingPlayer);

            Player nextPlayer = board.getNextNotDisqualified(maximizingPlayer);
            int result = buildRecursive(depthLimit - 1, nextPlayer, alpha, beta, 0);

            if (move.isFieldType(FieldType.BONUS)) {
                result += BONUS_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.CHOICE)) {
                result += CHOICE_FIELD_BONUS;
            } else if (move.isFieldType(FieldType.INVERSION)) {
                double score = (double) maximizingPlayer.getPositions().size() / nextPlayer.getPositions().size();

                if (score > 1) {
                    result += INVERSION_FIELD_PENALTY;
                } else {
                    result += INVERSION_FIELD_BONUS;
                }
            }

            if (move.isFieldType(FieldType.BONUS)) {
                result += BONUS_FIELD_BONUS;
            }

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;

                String key = board.getZobristHash() + "_" + depthLimit;
                transpositionTable.put(key, new TranspositionEntry(result, depthLimit,
                        NodeType.EXACT, bestMove));
            }

            alpha = Math.max(alpha, result);

            if (beta <= alpha) {
                killerMoveDepth.put(depthLimit, move);
                break;
            }

            checkTime(depthLimit);
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.buildStatistics(depthLimit);

        return bestMove;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta, int m) throws TimeLimitExceeded {
        checkTime(depth);

        if (currentPlayer != null && (currentPlayer.isDisqualified())) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                currentPlayer = nextPlayer;
            }
        }

        long boardHash = board.getZobristHash();
        String key = boardHash + "_" + depth;
        TranspositionEntry ttEntry = transpositionTable.get(key);

        if (ttEntry != null && ttEntry.depth >= depth) {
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
            return Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
        }
        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        List<BoardField> validMoves;

        if (isMaximizingPlayer) {
            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);
            checkTime(depth); // check time is needed because if moveHandler detected time limit exceeded it
                              // returns and this throws the error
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

            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);
            checkTime(depth);

            if (validMoves.isEmpty()) {
                Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
                return (nextPlayer != null) ? buildRecursive(depth, nextPlayer, alpha, beta, m)
                        : Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }

            BoardField phiMove = new BoardField(validMoves.get(0));
            phiMove.setPhiMove(true);

            validMoves.add(0, phiMove);
        } else { // P(s) != maximizer and m >= 2 -> only phiMove allowed
            BoardField phiMove = new BoardField(0, 0);
            checkTime(depth);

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
                return Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }
        }

        sortMoves(validMoves, depth, isMaximizingPlayer);
        checkTime(depth);

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        BoardField bestMoveAtNode = null;
        NodeType nodeType = NodeType.UPPER_BOUND;

        for (BoardField move : validMoves) {
            moveHandler.move(move, currentPlayer);
            checkTime(depth);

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

        transpositionTable.put(key, new TranspositionEntry(extremEval, depth, nodeType, bestMoveAtNode));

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
        String key = board.getZobristHash() + "_" + depth;
        TranspositionEntry ttEntry = transpositionTable.get(key);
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

    private int calculateMoveValue(BoardField move) {
        int value = 0;

        // Basis-Score aus gefangenen Steinen
        value += move.getCapturedStonesCount() * 50;

        // Dynamischer Score
        value += move.getDynamicScore();

        // Statischer Score (Positionswert)
        value += move.getStaticScore() * 2;

        // Bonus für zentrale Positionen
        int centerDistance = Math.abs(move.getRow() - board.getHeight() / 2) +
                Math.abs(move.getColumn() - board.getWidth() / 2);
        value += Math.max(0, 10 - centerDistance);

        // Bonus für sichere Positionen (wenig bedrohende Züge)
        if (move.getThreateningMovesCount() > 0) {
            value -= move.getThreateningMovesCount() * 15;
        }

        return value;
    }

    /**
     * Ermittelt die Spezialzüge für den aktuellen Spieler.
     * Spezialzüge können entweder ein Pass-Zug oder der für den Maximizer
     * schlechteste reguläre Zug sein.
     * Falls keine Spezialzüge gefunden werden, wird ein zufälliger regulärer Zug
     * ausgewählt.
     *
     * @param currentPlayer Der Spieler, für den die Spezialzüge ermittelt werden.
     * @return Eine Liste von Spezialzügen für den aktuellen Spieler.
     */
    public List<BoardField> getSpecialMoves(Player currentPlayer) throws TimeLimitExceeded {
        List<BoardField> specialMoves = new ArrayList<>();

        List<BoardField> regularMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);
        if (!regularMoves.isEmpty()) {
            BoardField worstMoveForMin = null;
            int bestScoreForMax = Integer.MIN_VALUE;

            // Iteriere über alle regulären Züge, um den für den Maximizer schlechtesten Zug
            // zu finden.
            for (BoardField move : regularMoves) {
                moveHandler.move(move, currentPlayer);
                int scoreForMax = Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
                moveHandler.undoMove();

                // Aktualisiere den schlechtesten Zug, falls die Bewertung besser ist.
                if (scoreForMax > bestScoreForMax) {
                    bestScoreForMax = scoreForMax;
                    worstMoveForMin = move;
                }
            }

            // Füge den schlechtesten Zug für den Maximizer zur Liste der Spezialzüge hinzu.
            if (worstMoveForMin != null) {
                specialMoves.add(worstMoveForMin);
            }
        }

        if (specialMoves.isEmpty() && !regularMoves.isEmpty()) {
            Random random = new Random();
            specialMoves.add(regularMoves.get(random.nextInt(regularMoves.size())));
        }

        return specialMoves;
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

                    Set<BoardField> visited = new HashSet<>();
                    while (neighbour != null) {
                        if (!visited.add(neighbour))
                            break; // already visited, prevent infinite loop

                        if (neighbour.isEnemyOf(player.getId())) {
                            hasEnemy = true;
                        } else if (hasEnemy && neighbour.isFieldState(FieldState.FREE)) {
                            return false;
                        } else {
                            break;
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

    public boolean isGameOver() throws TimeLimitExceeded {
        int activePlayers = 0;
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !moveHandler.getMoves(player, startTime, timeLimit).isEmpty()) {
                activePlayers++;
                if (activePlayers > 1)
                    return false; // Mindestens 2 aktive Spieler
            }
        }
        return true;
    }

    public TreeStatistics getStatistics() {
        return statistics;
    }

    public double getBuffer() {
        return buffer;
    }

}
