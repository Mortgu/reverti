package de.oth.move;

import java.util.*;
import java.util.logging.Logger;

import de.oth.board.Board;
import de.oth.board.BoardEvaluator;
import de.oth.board.BoardField;
import de.oth.board.BoardManager;
import de.oth.board.Player;
import de.oth.board.triggers.utils.DirectionPair;
import de.oth.board.types.FieldProcessor;
import de.oth.board.types.FieldState;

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

    public boolean isGameOver() {
        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            Player player = entry.getValue();
            if (entry.getKey() == 9) continue;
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

                    if (boardManager.hasTransition(position.getRow(), position.getColumn(),
                            directionPair.getOutDir())) {
                        direction = directionPair.getInDir();
                    }
                    boolean hasEnemy = false;

                    while (neighbour != null) {
                        if (neighbour.isEnemyOf(player.getId())) {
                            hasEnemy = true; // angrenzender ist Gegner
                        } else if (hasEnemy && neighbour.getFieldProcessor().isFieldState(FieldState.FREE)) {
                            return false; // valid move gefunden
                        } else {
                            break; // kein Zug in die Richtung
                        }

                        if (boardManager.hasTransition(neighbour.getRow(), neighbour.getColumn(), direction)) {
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

    public BoardField minimax(int depth, Player player, long startTime2, long timeLimit) throws TimeLimitExceeded {
        checkTime(startTime2, timeLimit);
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

            if (bestMove == null) {
                bestMove = move;
            }

            alpha = Math.max(alpha, result);
        }

        return bestMove;
    }

    private int minimaxRecursivePruning(int depth, Player currentPlayer, Board board, int alpha, int beta,
                                        boolean isMaximizing, long startTime, long timeLimit) {
        totalNodes++;

        if (depth <= 0) {
            leafNodes++;
            return boardEvaluator.getScore(boardManager.getPlayerPlayingAs());
        }

        if (currentPlayer.isDisqualified()) {
            return minimaxRecursivePruning(depth, board.getNextNotDisqualified(currentPlayer), board, alpha, beta, isMaximizing, startTime, timeLimit);
        }

        HashSet<BoardField> validMoves = moveHandler.getMoves(currentPlayer);

        if (validMoves.isEmpty()) {
            currentPlayer = board.getNextNotDisqualified(currentPlayer);
        }

        List<BoardField> sortedMoves = new ArrayList<>(validMoves);

        if (isMoveSortingEnabled) {
            if (isMaximizing) {
                sortedMoves.sort(Comparator.comparingInt(k -> -(k.getStaticScore() + k.getDynamicScore())));
            } else {
                sortedMoves.sort(Comparator.comparingInt(k -> (k.getStaticScore() + k.getDynamicScore())));
            }
        }

        interiorNodes++;

        int extremeEval = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (BoardField move : sortedMoves) {
            if (System.currentTimeMillis() - startTime > (timeLimit - 250)) {
                return extremeEval;
            }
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
        if (depth == 0) {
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
                bestMove = minimax(depth, player, startTime, timeLimit);
                logger.info("bestMove for depth " + depth + " is " + bestMove);
                logger.info(bestMove + ", " + bestMove.getStaticScore() + ", " + depth + ", " + player.getId());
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
        if (System.currentTimeMillis() - startTime > (timeLimit - 350)) {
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

    public void throwingBomb() {
        if (board.getBombStrength() <= 0) {
            throwSingleFieldBomb();
            return;
        }

        BoardField bestBombSpot = findBestBombPositionDetailed();

        bombIt(board.getBombStrength(), bestBombSpot);
        board.print();
    }

    public BoardField findBestBombPosition() {
        BoardField bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        // Check every position on the board
        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                // Skip walls - can't throw bombs there
                if (position == null || position.isFieldProcessor(FieldProcessor.WALL)) {
                    continue;
                }

                // Calculate score for bombing this position
                double score = calculateBombScore(position);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                }
            }
        }

        return bestPosition;
    }

    private double calculateBombScore(BoardField bombPosition) {
        // Get all fields affected by the bomb
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), bombPosition, affectedFields);

        int enemiesDestroyed = 0;
        int ownStonesDestroyed = 0;

        // Count what gets destroyed
        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            int playerId = playerEntry.getKey();
            Player player = playerEntry.getValue();

            // Skip neutral player (ID 9)
            if (playerId == 9) {
                continue;
            }

            // Count how many of this player's stones would be destroyed
            int stonesHit = (int) affectedFields.stream()
                    .distinct()
                    .filter(field -> player.getPositions().contains(field))
                    .count();

            if (playerId == boardManager.getPlayerPlayingAs()) {
                // This is our player - we want to minimize our losses
                ownStonesDestroyed = stonesHit;
            } else {
                // This is an enemy - we want to maximize their losses
                enemiesDestroyed += stonesHit;
            }
        }

        // Score formula: prioritize enemy destruction, penalize own losses
        // Adjust weights as needed for your strategy
        double enemyWeight = 10.0; // High value for destroying enemies
        double ownLossWeight = -5.0; // Penalty for destroying own stones

        return (enemiesDestroyed * enemyWeight) + (ownStonesDestroyed * ownLossWeight);
    }

    // Alternative version with more detailed scoring
    public BoardField findBestBombPositionDetailed() {
        BoardField bestPosition = null;
        BombResult bestResult = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                if (position == null || position.isFieldProcessor(FieldProcessor.WALL)) {
                    continue;
                }

                BombResult result = simulateBomb(position);
                double score = calculateDetailedScore(result);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                    bestResult = result;
                }
            }
        }

        // Optional: Print details of the best choice
        if (bestResult != null) {
            System.out.println("Best bomb position: " + bestPosition);
            System.out.println("Enemies destroyed: " + bestResult.enemiesDestroyed);
            System.out.println("Own stones lost: " + bestResult.ownStonesDestroyed);
            System.out.println("Score: " + bestScore);
        }

        return bestPosition;
    }

    private BombResult simulateBomb(BoardField position) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), position, affectedFields);

        BombResult result = new BombResult();

        for (Map.Entry<Integer, Player> playerEntry : board.getPlayers().entrySet()) {
            int playerId = playerEntry.getKey();
            Player player = playerEntry.getValue();

            if (playerId == 9)
                continue; // Skip neutral

            int stonesHit = (int) affectedFields.stream()
                    .distinct()
                    .filter(field -> player.getPositions().contains(field))
                    .count();

            if (playerId == boardManager.getPlayerPlayingAs()) {
                result.ownStonesDestroyed = stonesHit;
            } else {
                result.enemiesDestroyed += stonesHit;
                result.enemyPlayersHit += (stonesHit > 0) ? 1 : 0;
            }
        }

        return result;
    }

    private double calculateDetailedScore(BombResult result) {
        // Advanced scoring that considers multiple factors
        double score = 0;

        // Base points for each enemy stone destroyed
        score += result.enemiesDestroyed * 10;

        // Bonus for hitting multiple players (disrupts multiple opponents)
        score += result.enemyPlayersHit * 5;

        // Penalty for destroying own stones
        score -= result.ownStonesDestroyed * 5;

        // Big penalty if we destroy too many of our own stones
        if (result.ownStonesDestroyed > 2) {
            score -= result.ownStonesDestroyed * 3; // Additional penalty
        }

        return score;
    }

    // Helper class to store bomb simulation results
    private static class BombResult {
        int enemiesDestroyed = 0;
        int ownStonesDestroyed = 0;
        int enemyPlayersHit = 0;
    }

    // Optimized version that early-exits for obviously bad positions
    public BoardField findBestBombPositionOptimized() {
        BoardField bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int row = 0; row < board.getHeight(); row++) {
            for (int column = 0; column < board.getWidth(); column++) {
                BoardField position = board.get(row, column);

                if (position == null || position.isFieldProcessor(FieldProcessor.WALL)) {
                    continue;
                }

                // Quick check: if no enemies nearby, skip detailed calculation
                if (!hasEnemiesInRange(position)) {
                    continue;
                }

                double score = calculateBombScore(position);

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = position;
                }
            }
        }

        return bestPosition;
    }

    private boolean hasEnemiesInRange(BoardField position) {
        List<BoardField> affectedFields = new ArrayList<>();
        calculateSurroundingFieldCoordinates(board.getBombStrength(), position, affectedFields);

        // Quick check: do any affected fields contain enemies?
        for (BoardField field : affectedFields) {
            if (field.isEnemyOf(boardManager.getPlayerPlayingAs())) {
                return true;
            }
        }

        return false;
    }

    public void bombPattern(int strength, BoardField center) {
        center.setCharacter('-');
        bombIt(strength, center);
    }

    public void bombIt(int strengthRemaining, BoardField field) {
        // boardManager.getBoard().print();
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (boardManager.hasTransition(field.getRow(), field.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            neighbour.setCharacter('-');

            bombIt(strengthRemaining - 1, neighbour);
        }
    }

    public BoardField throwSingleFieldBomb() {
        BoardField position = null;
        List<Player> sortedPlayers = new ArrayList<>();

        for (Map.Entry<Integer, Player> entry : board.getPlayers().entrySet()) {
            // Skip Expansionstones
            if (entry.getKey() == 9) continue;
            sortedPlayers.add(entry.getValue());
        }

        sortedPlayers = sortedPlayers.stream().filter(k -> k.getId() != boardManager.getPlayerPlayingAs())
                .sorted(Comparator.comparingInt(positions -> -positions.getPositions().size())).toList();

        if (sortedPlayers.isEmpty())
            position = board.getNextNotDisqualified(boardManager.getPlayerPlayingAs()).getPositions().iterator().next();

        else position = sortedPlayers.get(0).getPositions().iterator().next();

        board.getPlayer(Character.getNumericValue(position.getCharacter())).removePosition(position);

        return position;
    }

    public void calculateSurroundingFieldCoordinates(int strengthRemaining, BoardField field, List<BoardField> list) {
        if (strengthRemaining <= 0) {
            return;
        }

        for (Map.Entry<DirectionPair, BoardField> entry : field.getNeighbours().entrySet()) {
            DirectionPair directionPair = entry.getKey();
            int direction = directionPair.getOutDir();
            BoardField neighbour = field.getNeighbour(direction);

            if (boardManager.hasTransition(field.getRow(), field.getColumn(), directionPair.getOutDir())) {
                direction = directionPair.getInDir();
            }

            if (!list.contains(neighbour) && !neighbour.isFieldProcessor(FieldProcessor.WALL)) {
                list.add(neighbour);
            }

            calculateSurroundingFieldCoordinates(strengthRemaining - 1, neighbour, list);
        }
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
