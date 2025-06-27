package de.oth.game.engine;

import de.oth.board.*;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldState;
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

    private final Map<Integer, List<BoardField>> killerMoves;

    private Map<Integer, List<BoardField>> phiMovesByDepth;
    private final List<BoardField> phiMoves;

    private static final int MAX_KILLER_MOVES_PER_DEPTH = 2;
    private final Map<String, TranspositionEntry> transpositionTable;

    private final CommunityAnalyzer communityAnalyzer;

    public BestReplySearchEngine(CachedMoveHandler moveHandler, AlgorithmSettings settings,
            CommunityAnalyzer communityAnalyzer) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();

        this.statistics = new TreeStatistics();
        this.communityAnalyzer = communityAnalyzer;

        this.killerMoves = new HashMap<>();
        this.phiMoves = new ArrayList<>();
        this.phiMovesByDepth = new HashMap<>();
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
        statistics.reset();
        this.buffer = buffer;

        for (BoardField phiMove : phiMoves)
            phiMove.setPhiMove(false);

        // Clear killer moves for new search
        killerMoves.clear();
        phiMoves.clear();
        phiMovesByDepth.clear();

        List<BoardField> validMoves = communityAnalyzer.enumerateMovesForPlayer(maximizingPlayer.getId(), startTime, timeLimit);

        checkTime(depthLimit);

        if (validMoves.isEmpty()) {
            validMoves = moveHandler.getMoves(maximizingPlayer, startTime, timeLimit);
        }

        if (validMoves.isEmpty()) {
            throw new ValidMovesEmptyException("!!!!validMoves empty in minimax at depth " + depthLimit, depthLimit);
        }

        BoardField bestMove = validMoves.get(0);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            CommunityAnalyzer copyAnalyzer = new CommunityAnalyzer(communityAnalyzer);
            checkTime(depthLimit);

            moveHandler.move(move, maximizingPlayer);

            copyAnalyzer.expandCommunityWithMove(move, maximizingPlayer.getId());

            int result = buildRecursive(depthLimit - 1,
                    board.getNextNotDisqualified(maximizingPlayer), alpha, beta, 0, copyAnalyzer);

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
                storeKillerMove(move, depthLimit);
                break;
            }

            checkTime(depthLimit);
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.buildStatistics(depthLimit);

        return bestMove;
    }

    private int buildRecursive(int depth, Player currentPlayer, int alpha, int beta, int m, CommunityAnalyzer analyzer)
            throws TimeLimitExceeded {
        // Zeitlimit-Überprüfung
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
                case UPPER_BOUND:
                    beta = Math.min(beta, ttEntry.value);
            }

            if (alpha >= beta) {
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
            validMoves = analyzer.enumerateMovesForPlayer(currentPlayer.getId(), startTime, timeLimit);
        } else {
            if (m < 2) {
                validMoves = analyzer.enumerateMovesForPlayer(currentPlayer.getId(), startTime, timeLimit);

                if (m == 1) {
                    if (!validMoves.isEmpty()) {
                        BoardField phiMove = validMoves.get(0);
                        validMoves.add(0, phiMove);
                        phiMoves.add(0, phiMove);
                        phiMovesByDepth.computeIfAbsent(depth, k -> new ArrayList<>()).add(phiMove);
                        phiMove.setPhiMove(true);
                    } else {
                        Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
                        return (nextPlayer != null)
                                ? buildRecursive(depth, nextPlayer, alpha, beta, m, analyzer)
                                : Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
                    }
                }

            } else {
                validMoves = getSpecialMoves(currentPlayer);
            }
        }

        checkTime(depth);

        if (validMoves.isEmpty()) {
            validMoves = moveHandler.getMoves(currentPlayer, startTime, timeLimit);
        }

        if (validMoves.isEmpty()) {
            // Keine Züge verfügbar -> zum nächsten Spieler
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                return buildRecursive(depth, nextPlayer, alpha, beta, m, analyzer);
            } else { // Spielende
                return Evaluator.getScore(maximizingPlayer.getId(), moveHandler, startTime, timeLimit);
            }
        }

        sortMoves(validMoves, depth, isMaximizingPlayer);
        checkTime(depth);

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        BoardField bestMoveAtNode = null;
        NodeType nodeType = NodeType.UPPER_BOUND;

        for (BoardField move : validMoves) {
            checkTime(depth);
            CommunityAnalyzer copyAnalyzer = new CommunityAnalyzer(analyzer);

            moveHandler.move(move, currentPlayer);

            copyAnalyzer.expandCommunityWithMove(move, currentPlayer.getId());

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            int newM;

            // Counter m anpassen.
            if (isMaximizingPlayer) {
                newM = 1;
            } else {
                List<BoardField> currentPhiMoves = phiMovesByDepth.get(depth);

                if (currentPhiMoves != null && currentPhiMoves.contains(move)) {
                    newM = 1;
                } else {
                    newM = m + 1;
                }
            }

            int result = buildRecursive(depth - 1, nextPlayer, alpha, beta, newM, copyAnalyzer);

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
                storeKillerMove(move, depth);
                nodeType = isMaximizingPlayer ? NodeType.LOWER_BOUND : NodeType.UPPER_BOUND;
                break;
            }
        }

        transpositionTable.put(key, new TranspositionEntry(extremEval, depth, nodeType, bestMoveAtNode));

        if (bestMoveAtNode != null && nodeType == NodeType.EXACT) {
            storeKillerMove(bestMoveAtNode, depth);
        }

        return extremEval;
    }

    public void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        if (moves == null || moves.isEmpty()) {
            return;
        }

        List<BoardField> killersAtDepth = killerMoves.get(depth);
        List<BoardField> currentPhiMoves = phiMovesByDepth.get(depth);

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
            if (settings.isKillerHeuristikEnabled() && killersAtDepth != null) {
                int aKillerIndex = killersAtDepth.indexOf(a);
                int bKillerIndex = killersAtDepth.indexOf(b);

                boolean aIsKiller = aKillerIndex >= 0;
                boolean bIsKiller = bKillerIndex >= 0;

                if (aIsKiller && !bIsKiller)
                    return -1;
                if (!aIsKiller && bIsKiller)
                    return 1;
                if (aIsKiller && bIsKiller) {
                    return Integer.compare(aKillerIndex, bKillerIndex);
                }
            }

            // Neither are killers, check phi moves
            if (currentPhiMoves != null) {
                boolean aInPhiMoves = currentPhiMoves.contains(a);
                boolean bInPhiMoves = currentPhiMoves.contains(b);

                if (aInPhiMoves && !bInPhiMoves)
                    return -1;
                if (!aInPhiMoves && bInPhiMoves)
                    return 1;
                if (aInPhiMoves && bInPhiMoves)
                    return 0; // Both phi moves are equal
            }

            // Finally, compare by move value
            if (settings.isMoveSortingEnabled()) {
                int scoreA = calculateMoveValue(a);
                int scoreB = calculateMoveValue(b);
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

    private void storeKillerMove(BoardField move, int depth) {
        // phiMoves.contains(move)
        if (move == null || phiMovesByDepth.values().stream().anyMatch(k -> k.contains(move)))
            return;

        List<BoardField> currentPhiMoves = phiMovesByDepth.get(depth);
        if (currentPhiMoves != null && currentPhiMoves.contains(move)) {
            return;
        }

        List<BoardField> killersAtDepth = killerMoves.computeIfAbsent(depth, k -> new ArrayList<>());

        // Entferne den Zug falls bereits vorhanden
        killersAtDepth.remove(move);

        // Füge an erster Stelle ein
        killersAtDepth.add(0, move);

        // Begrenze die Anzahl
        if (killersAtDepth.size() > MAX_KILLER_MOVES_PER_DEPTH) {
            killersAtDepth.remove(killersAtDepth.size() - 1);
        }

        // logger.fine("Stored killer move at depth " + depth + ": " + move + " (total
        // killers at depth: " + killersAtDepth.size() + ")");
    }

    private void cleanupOldEntries(int currentDepth) {
        // Entferne phiMoves die älter als die aktuelle Suchtiefe sind
        phiMovesByDepth.entrySet().removeIf(entry -> entry.getKey() > currentDepth);

        // Optional: Auch alte killer moves bereinigen
        killerMoves.entrySet().removeIf(entry -> entry.getKey() > currentDepth);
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
