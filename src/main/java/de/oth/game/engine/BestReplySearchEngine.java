package de.oth.game.engine;

import de.oth.board.Board;
import de.oth.board.BoardField;
import de.oth.board.ImprovedBoardEvaluator;
import de.oth.board.Player;
import de.oth.game.*;
import de.oth.move.MoveHandler;

import java.util.*;
import java.util.logging.Logger;

public class BestReplySearchEngine {

    private final Logger logger = Logger.getLogger("Bob");

    private final MoveHandler moveHandler;
    private final Board board;
    private final ImprovedBoardEvaluator evaluator;
    private final AlgorithmSettings settings;

    private int depthLimit = 0;
    private long timeLimit = 0, startTime = 0;
    private double buffer = 0;

    private final Player maximizingPlayer;
    private final TreeStatistics statistics;

    // Killer-Heuristik
    Map<Integer, List<BoardField>> killerMoves;
    private static final int MAX_KILLER_MOVES_PER_DEPTH = 2;
    private final Map<String, TranspositionEntry> transpositionTable;

    public BestReplySearchEngine(MoveHandler moveHandler, ImprovedBoardEvaluator evaluator, AlgorithmSettings settings) {
        this.moveHandler = moveHandler;
        this.board = moveHandler.getBoard();
        this.evaluator = evaluator;
        this.maximizingPlayer = moveHandler.getBoard().getPlayerPlayingAs();
        this.statistics = new TreeStatistics();
        this.killerMoves = new HashMap<>();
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

    public BoardField run(int depthLimit, double buffer) throws TimeLimitExceeded {
        statistics.reset();
        this.buffer = buffer;
        killerMoves.clear();

        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depthLimit, depthLimit);
        }

        List<BoardField> validMoves = moveHandler.getMoves(maximizingPlayer);
        if (validMoves.isEmpty()) {
            throw new TimeLimitExceeded("No valid moves available", depthLimit);
        }

        board.print();
        logger.info("validMoves: " + validMoves);

        BoardField bestMove = validMoves.iterator().next();
        sortMoves(validMoves, depthLimit, true);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, maximizingPlayer);

            // BRS+ startet mit m=0 (Anzahl regulärer Züge zwischen MAX-Zügen)
            int result = brsPlus(depthLimit - 1, board.getNextNotDisqualified(maximizingPlayer),
                    alpha, beta, 0);

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;
                logger.info("bestMove -> " + bestMove);
            }

            alpha = Math.max(alpha, result);
            if (beta <= alpha) {
                storeKillerMove(move, depthLimit);
                break;
            }
        }

        statistics.setEndTime(System.currentTimeMillis());
        statistics.printStatistics(depthLimit);

        return bestMove;
    }

    /**
     * BRS+ Algorithmus nach Vorlesungsfolien
     * @param depth Aktuelle Suchtiefe
     * @param currentPlayer Aktueller Spieler am Zug
     * @param alpha Alpha-Wert für Alpha-Beta-Pruning
     * @param beta Beta-Wert für Alpha-Beta-Pruning
     * @param m Anzahl regulärer Züge zwischen zwei MAX-Zügen
     * @return Bewertung des Spielzustands
     */
    private int brsPlus(int depth, Player currentPlayer, int alpha, int beta, int m)
            throws TimeLimitExceeded {

        // Zeitlimit-Überprüfung
        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded", depth);
        }

        // Springe disqualifizierte Spieler
        if (currentPlayer != null && currentPlayer.isDisqualified()) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                currentPlayer = nextPlayer;
            }
        }

        // Transposition Table Lookup
        long boardHash = board.getZobristHash();
        String key = boardHash + "_" + depth + "_" + m;
        TranspositionEntry ttEntry = transpositionTable.get(key);

        if (ttEntry != null && ttEntry.depth >= depth) {
            switch (ttEntry.type) {
                case EXACT: return ttEntry.value;
                case LOWER_BOUND: alpha = Math.max(alpha, ttEntry.value); break;
                case UPPER_BOUND: beta = Math.min(beta, ttEntry.value); break;
            }
            if (alpha >= beta) return ttEntry.value;
        }

        // Blatt-Knoten erreicht
        if (depth <= 0 || currentPlayer == null || isGameOver()) {
            statistics.recordNode(true);
            return evaluator.getScore(maximizingPlayer, board);
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        // BRS+ Logik: Bestimme verfügbare Züge basierend auf m
        List<BoardField> availableMoves;

        if (isMaximizingPlayer) {
            // MAX-Spieler: Alle regulären Züge verfügbar
            availableMoves = moveHandler.getMoves(currentPlayer);
        } else {
            // MIN-Spieler: BRS+ Regel anwenden
            if (m < 2) {
                // Weniger als 2 reguläre Züge zwischen MAX-Zügen -> reguläre Züge erlaubt
                availableMoves = moveHandler.getMoves(currentPlayer);
            } else {
                // Bereits 2 reguläre Züge -> nur noch Spezialzüge (φ)
                availableMoves = getSpecialMoves(currentPlayer);
            }
        }

        if (availableMoves.isEmpty()) {
            // Keine Züge verfügbar -> zum nächsten Spieler
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                return brsPlus(depth, nextPlayer, alpha, beta, m);
            } else { // Spielende
                return evaluator.getScore(maximizingPlayer, board);
            }
        }

        sortMoves(availableMoves, depth, isMaximizingPlayer);

        int extremeValue = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        BoardField bestMoveAtNode = null;
        NodeType nodeType = NodeType.UPPER_BOUND;

        for (BoardField move : availableMoves) {
            moveHandler.move(move, currentPlayer);

            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            int newM;

            if (isMaximizingPlayer) {
                // Nach MAX-Zug: m zurücksetzen
                newM = 0;
            } else {
                // Nach MIN-Zug: m erhöhen falls regulärer Zug
                newM = isRegularMove(move) ? m + 1 : m;
            }

            int result = brsPlus(depth - 1, nextPlayer, alpha, beta, newM);
            moveHandler.undoMove();

            // Minimax-Logik mit Alpha-Beta-Pruning
            if (isMaximizingPlayer) {
                if (result > extremeValue) {
                    extremeValue = result;
                    bestMoveAtNode = move;
                    nodeType = NodeType.EXACT;
                }
                alpha = Math.max(alpha, extremeValue);
            } else {
                if (result < extremeValue) {
                    extremeValue = result;
                    bestMoveAtNode = move;
                    nodeType = NodeType.EXACT;
                }
                beta = Math.min(beta, extremeValue);
            }

            // Alpha-Beta Cutoff
            if (settings.isPruningEnabled() && beta <= alpha) {
                storeKillerMove(move, depth);
                nodeType = isMaximizingPlayer ? NodeType.LOWER_BOUND : NodeType.UPPER_BOUND;
                break;
            }
        }

        // Transposition Table Update
        transpositionTable.put(key, new TranspositionEntry(extremeValue, depth, nodeType, bestMoveAtNode));

        if (bestMoveAtNode != null && nodeType == NodeType.EXACT) {
            storeKillerMove(bestMoveAtNode, depth);
        }

        return extremeValue;
    }

    /**
     * Bestimmt Spezialzüge φ für BRS+
     * Verschiedene Strategien möglich (siehe Vorlesung):
     * - MAX-Attacke (Paranoid-Ordnung)
     * - Gegner-Optimum (bester Zug für aktuellen Spieler)
     * - Zufallszug
     * - Pass (aussetzen)
     */
    private List<BoardField> getSpecialMoves(Player currentPlayer) {
        List<BoardField> specialMoves = new ArrayList<>();

        // Strategy 1: Pass-Zug (φ = ∅) - Most common in BRS+
        if (settings.isPassMovesEnabled()) {
            specialMoves.add(BoardField.getPassField());
            return specialMoves;
        }

        // Strategy 2: MAX-Attack (Paranoid ordering)
        // Choose the move that would be WORST for the current MIN player
        // i.e., the move MAX would want MIN to make
        List<BoardField> regularMoves = moveHandler.getMoves(currentPlayer);
        if (!regularMoves.isEmpty()) {
            // Evaluate each move from MAX player's perspective
            BoardField worstMoveForMin = null;
            int bestScoreForMax = Integer.MIN_VALUE;

            for (BoardField move : regularMoves) {
                moveHandler.move(move, currentPlayer);
                int scoreForMax = evaluator.getScore(maximizingPlayer, board);
                moveHandler.undoMove();

                if (scoreForMax > bestScoreForMax) {
                    bestScoreForMax = scoreForMax;
                    worstMoveForMin = move;
                }
            }

            if (worstMoveForMin != null) {
                specialMoves.add(worstMoveForMin);
            }
        }

        // Strategy 3: Fallback to random if no good special move found
        if (specialMoves.isEmpty() && !regularMoves.isEmpty()) {
            Random random = new Random();
            specialMoves.add(regularMoves.get(random.nextInt(regularMoves.size())));
        }

        return specialMoves;
    }

    /**
     * Prüft ob ein Zug als "regulärer Zug" gilt (nicht φ)
     */
    private boolean isRegularMove(BoardField move) {
        return !move.isPass(); // Pass ist Spezialzug, alles andere regulär
    }

    private void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        List<BoardField> killersAtDepth = killerMoves.get(depth);

        // Use consistent key format - include current m value if available
        String key = board.getZobristHash() + "_" + depth;
        TranspositionEntry ttEntry = transpositionTable.get(key);
        BoardField ttBestMove = (ttEntry != null) ? ttEntry.bestMove : null;

        moves.sort((a, b) -> {
            // 1. Transposition table best move first
            if (ttBestMove != null) {
                if (a.equals(ttBestMove)) return -1;
                if (b.equals(ttBestMove)) return 1;
            }

            // 2. Killer moves second
            if (settings.isKillerHeuristikEnabled() && killersAtDepth != null) {
                boolean aIsKiller = killersAtDepth.contains(a);
                boolean bIsKiller = killersAtDepth.contains(b);
                if (aIsKiller && !bIsKiller) return -1;
                if (!aIsKiller && bIsKiller) return 1;
                if (aIsKiller && bIsKiller) {
                    return Integer.compare(killersAtDepth.indexOf(a), killersAtDepth.indexOf(b));
                }
            }

            // 3. Move evaluation third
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
        value += move.getCapturedStonesCount() * 50;
        value += move.getDynamicScore();
        value += move.getStaticScore() * 2;

        int centerDistance = Math.abs(move.getRow() - board.getHeight()/2) +
                Math.abs(move.getColumn() - board.getWidth()/2);
        value += Math.max(0, 10 - centerDistance);

        if (move.getThreateningMovesCount() > 0) {
            value -= move.getThreateningMovesCount() * 15;
        }
        return value;
    }

    private void storeKillerMove(BoardField move, int depth) {
        if (move == null || move.isPass()) return;

        List<BoardField> killersAtDepth = killerMoves.computeIfAbsent(depth, k -> new ArrayList<>());
        killersAtDepth.remove(move);
        killersAtDepth.add(0, move);

        if (killersAtDepth.size() > MAX_KILLER_MOVES_PER_DEPTH) {
            killersAtDepth.remove(killersAtDepth.size() - 1);
        }
    }

    public boolean isGameOver() {
        int activePlayers = 0;
        for (Player player : board.getPlayers().values()) {
            if (!player.isDisqualified() && !moveHandler.getMoves(player).isEmpty()) {
                activePlayers++;
                if (activePlayers > 1) return false;
            }
        }
        return activePlayers <= 1;
    }

    public TreeStatistics getStatistics() {
        return statistics;
    }

    public double getBuffer() {
        return buffer;
    }
}