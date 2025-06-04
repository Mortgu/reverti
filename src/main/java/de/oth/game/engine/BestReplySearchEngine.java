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

        logger.info(settings.toString());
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

        BoardField bestMove = validMoves.iterator().next();
        sortMoves(validMoves, depthLimit, true);

        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        int currentBestScore = Integer.MIN_VALUE;

        for (BoardField move : validMoves) {
            moveHandler.move(move, maximizingPlayer);

            // BRS+ startet mit m=0 (Anzahl regulärer Züge zwischen MAX-Zügen)
            Player nextPlayer = board.getNextNotDisqualified(maximizingPlayer);
            int result;

            if (settings.isBrsEnabled()) {
                result = brsPlus(depthLimit - 1, nextPlayer, alpha, beta, 0);
            } else {
                result = defaultBuild(depthLimit - 1, nextPlayer, alpha, beta);
            }

            moveHandler.undoMove();

            if (result > currentBestScore) {
                currentBestScore = result;
                bestMove = move;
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

        if (currentPlayer != null && currentPlayer.isDisqualified()) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                currentPlayer = nextPlayer;
            }
        }

        long boardHash = board.getZobristHash();
        String key = boardHash + "_" + depth + "_" + m;
        TranspositionEntry ttEntry = transpositionTable.get(key);

        // Lookup in der Transpositionstabelle -> bereits berechnete Zustände wiederverwenden
        if (ttEntry != null && ttEntry.depth >= depth) {
            switch (ttEntry.type) {
                case EXACT: return ttEntry.value; // Genauer wert kann zurückgegeben werden
                case LOWER_BOUND: alpha = Math.max(alpha, ttEntry.value); break; // Wert stellt eine obere grenze dar
                case UPPER_BOUND: beta = Math.min(beta, ttEntry.value); break; // Wert stellt eine untere grenze dar
            }
            if (alpha >= beta) return ttEntry.value;
        }

        // Blatt-Knoten erreicht -> Situation für den maximizer bewerten und zurückgeben
        if (depth <= 0 || currentPlayer == null || isGameOver()) {
            statistics.recordNode(true);
            return evaluator.getScore(maximizingPlayer, board);
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);

        // BRS+ Logik: Bestimme verfügbare Züge basierend auf m
        List<BoardField> availableMoves;

        if (isMaximizingPlayer) {
            // maximizer -> Alle regulären Züge verfügbar
            availableMoves = moveHandler.getMoves(currentPlayer);
        } else {
            // alle anderen spieler = minimizers
            if (m < 2) {
                // Wenn weniger als 2 reguläre Züge zwischen MAX-Zügen -> reguläre Züge erlaubt
                availableMoves = moveHandler.getMoves(currentPlayer);
            } else {
                // Ansonsten -> nur noch Spezialzüge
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

            // Counter m anpassen.
            if (isMaximizingPlayer) {
                // Nach einem maximizer zug -> m zurücksetzen
                newM = 0;
            } else {
                // Ansonsten -> m erhöhen falls regulärer Zug, ansonten bleibt m gleich
                newM = isRegularMove(move) ? m + 1 : m;
            }

            // rekursive weiter gehen -> mit neuem m
            int result = brsPlus(depth - 1, nextPlayer, alpha, beta, newM);

            // Zug rückgängig machen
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
                if (settings.isKillerHeuristikEnabled()) {
                    storeKillerMove(move, depth);
                }
                nodeType = isMaximizingPlayer ? NodeType.LOWER_BOUND : NodeType.UPPER_BOUND;
                break;
            }
        }

        // Transposition Table Update
        transpositionTable.put(key, new TranspositionEntry(extremeValue, depth, nodeType, bestMoveAtNode));

        if (settings.isKillerHeuristikEnabled()) {
            if (bestMoveAtNode != null && nodeType == NodeType.EXACT) {
                storeKillerMove(bestMoveAtNode, depth);
            }
        }

        return extremeValue;
    }

    private int defaultBuild(int depth, Player currentPlayer, int alpha, int beta) throws TimeLimitExceeded {
        // Zeitlimit-Überprüfung
        if (System.currentTimeMillis() - startTime >= Math.max(0, timeLimit - buffer)) {
            throw new TimeLimitExceeded("Time limit exceeded at depth " + depthLimit, depthLimit);
        }

        if (currentPlayer != null && (currentPlayer.isDisqualified())) {
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                currentPlayer = nextPlayer;
            } else {
                return evaluator.getScore(maximizingPlayer, board);
            }
        }

        if (depth <= 0 || currentPlayer == null || isGameOver()) {
            statistics.recordNode(true);
            return evaluator.getScore(maximizingPlayer, board);
        }

        statistics.recordNode(false);

        boolean isMaximizingPlayer = currentPlayer.equals(maximizingPlayer);
        List<BoardField> validMoves = moveHandler.getMoves(currentPlayer);

        if (validMoves.isEmpty()) {
            // Keine Züge verfügbar -> zum nächsten Spieler
            Player nextPlayer = board.getNextNotDisqualified(currentPlayer);
            if (nextPlayer != null) {
                return defaultBuild(depth, nextPlayer, alpha, beta);
            } else { // Spielende
                return evaluator.getScore(maximizingPlayer, board);
            }
        }

        sortMoves(validMoves, depth, isMaximizingPlayer);

        int extremEval = isMaximizingPlayer ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        BoardField bestMoveAtNode = null;

        for (BoardField move : validMoves) {
            moveHandler.move(move, currentPlayer);

            int result = defaultBuild(depth - 1, board.getNextNotDisqualified(currentPlayer), alpha, beta);

            moveHandler.undoMove();

            if (isMaximizingPlayer) {
                if (result > extremEval) {
                    extremEval = result;
                    bestMoveAtNode = move;
                }

                alpha = Math.max(alpha, extremEval);

            } else {
                if (result < extremEval) {
                    extremEval = result;
                    bestMoveAtNode = move;
                }

                beta = Math.min(beta, extremEval);
            }

            // Alpha-Beta Pruning
            if (settings.isPruningEnabled() && beta <= alpha) {
                if (settings.isKillerHeuristikEnabled()) {
                    storeKillerMove(move, depth);
                }
                break;
            }
        }

        if (settings.isKillerHeuristikEnabled()) {
            if (bestMoveAtNode != null) {
                storeKillerMove(bestMoveAtNode, depth);
            }
        }

        return extremEval;
    }

    /**
     * Ermittelt die Spezialzüge für den aktuellen Spieler.
     * Spezialzüge können entweder ein Pass-Zug oder der für den Maximizer schlechteste reguläre Zug sein.
     * Falls keine Spezialzüge gefunden werden, wird ein zufälliger regulärer Zug ausgewählt.
     *
     * @param currentPlayer Der Spieler, für den die Spezialzüge ermittelt werden.
     * @return Eine Liste von Spezialzügen für den aktuellen Spieler.
     */
    private List<BoardField> getSpecialMoves(Player currentPlayer) {
        List<BoardField> specialMoves = new ArrayList<>();

        // Wenn Pass-Züge aktiviert sind, füge einen Pass-Zug hinzu und gib die Liste zurück.
        if (settings.isPassMovesEnabled()) {
            specialMoves.add(BoardField.getPassField());
            return specialMoves;
        }

        List<BoardField> regularMoves = moveHandler.getMoves(currentPlayer);
        if (!regularMoves.isEmpty()) {
            BoardField worstMoveForMin = null;
            int bestScoreForMax = Integer.MIN_VALUE;

            // Iteriere über alle regulären Züge, um den für den Maximizer schlechtesten Zug zu finden.
            for (BoardField move : regularMoves) {
                moveHandler.move(move, currentPlayer);
                int scoreForMax = evaluator.getScore(maximizingPlayer, board);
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

    private boolean isRegularMove(BoardField move) {
        return !move.isPass();
    }

    private void sortMoves(List<BoardField> moves, int depth, boolean isMaximizingPlayer) {
        List<BoardField> killersAtDepth = killerMoves.get(depth);

        String key = board.getZobristHash() + "_" + depth;
        TranspositionEntry ttEntry = transpositionTable.get(key);
        BoardField ttBestMove = (ttEntry != null) ? ttEntry.bestMove : null;

        moves.sort((a, b) -> {
            if (ttBestMove != null) {
                if (a.equals(ttBestMove)) return -1;
                if (b.equals(ttBestMove)) return 1;
            }

            if (settings.isKillerHeuristikEnabled() && killersAtDepth != null) {
                boolean aIsKiller = killersAtDepth.contains(a);
                boolean bIsKiller = killersAtDepth.contains(b);

                if (aIsKiller && !bIsKiller) return -1;
                if (!aIsKiller && bIsKiller) return 1;

                if (aIsKiller && bIsKiller) {
                    return Integer.compare(killersAtDepth.indexOf(a), killersAtDepth.indexOf(b));
                }
            }

            // Spezialzüge ans Ende sortieren
            /*if (a.isPass() && !b.isPass()) return 1;
            if (!a.isPass() && b.isPass()) return -1;*/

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